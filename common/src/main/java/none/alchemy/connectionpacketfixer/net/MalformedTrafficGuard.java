package none.alchemy.connectionpacketfixer.net;

import none.alchemy.connectionpacketfixer.ConnectionPacketFixer;
import none.alchemy.connectionpacketfixer.config.FixerConfig;
import io.netty.channel.Channel;
import io.netty.channel.ChannelConfig;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.util.AttributeKey;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public final class MalformedTrafficGuard {
    private static final AttributeKey<Boolean> FROZEN = AttributeKey.valueOf("connectionpacketfixer:frozen");
    private static final Set<String> BLOCKED = ConcurrentHashMap.newKeySet();
    private static final Set<String> AUTHENTICATED = ConcurrentHashMap.newKeySet();
    private static final ConcurrentMap<String, Integer> ERROR_COUNTS = new ConcurrentHashMap<>();
    private static final AtomicInteger ACTIVE_CHANNELS = new AtomicInteger();
    private static final AtomicInteger WINDOW_ERRORS = new AtomicInteger();
    private static final AtomicLong LAST_RATE_UPDATE = new AtomicLong(System.currentTimeMillis());
    private static final AtomicReference<Double> MOVING_ERROR_RATE = new AtomicReference<>(0.0);

    private MalformedTrafficGuard() {
    }

    public static void channelActive(ChannelHandlerContext ctx) {
        ACTIVE_CHANNELS.incrementAndGet();
        BLOCKED.remove(ctx.channel().toString());
    }

    public static void channelInactive(ChannelHandlerContext ctx) {
        ACTIVE_CHANNELS.decrementAndGet();
    }

    public static boolean isBlocked(ChannelHandlerContext ctx) {
        return FixerConfig.get().enableMalformedTrafficDetection && BLOCKED.contains(identifier(ctx.channel()));
    }

    public static void recordFailure(ChannelHandlerContext ctx) {
        if (!FixerConfig.get().enableMalformedTrafficDetection) {
            return;
        }
        String identifier = identifier(ctx.channel());
        if (AUTHENTICATED.contains(identifier) || BLOCKED.contains(identifier)) {
            return;
        }

        updateErrorRate();
        int count = ERROR_COUNTS.merge(identifier, 1, Integer::sum);
        if (count >= threshold()) {
            ERROR_COUNTS.remove(identifier);
            BLOCKED.add(identifier);
            ConnectionPacketFixer.LOG.warn("Blocking repeated malformed pre-login traffic from {}", identifier);
            closeOrFreeze(ctx);
        }
    }

    public static void markAuthenticated(Channel channel) {
        String identifier = identifier(channel);
        AUTHENTICATED.add(identifier);
        ERROR_COUNTS.remove(identifier);
    }

    public static void freeze(ChannelHandlerContext ctx) {
        if (ctx.channel().attr(FROZEN).get() != null) {
            return;
        }
        ctx.channel().attr(FROZEN).set(Boolean.TRUE);
        setAutoRead(ctx.channel(), false);
        setBufferSize(ctx.channel(), ChannelOption.SO_RCVBUF, 16 * 1024);
        setBufferSize(ctx.channel(), ChannelOption.SO_SNDBUF, 16 * 1024);
        ctx.executor().schedule(() -> {
            if (ctx.channel().isOpen()) {
                ctx.close();
            }
        }, freezeTimeoutSeconds(), TimeUnit.SECONDS);
    }

    private static void closeOrFreeze(ChannelHandlerContext ctx) {
        setAutoRead(ctx.channel(), false);
        try {
            ctx.pipeline().remove(ReadTimeoutHandler.class);
        } catch (NoSuchElementException | IllegalArgumentException ignored) {
        }

        String remoteAddress = remoteIp(ctx.channel());
        if (remoteAddress != null && FixerConfig.get().proxyWhitelist.contains(remoteAddress)) {
            freeze(ctx);
        } else {
            ctx.close();
        }
    }

    private static void updateErrorRate() {
        WINDOW_ERRORS.incrementAndGet();
        long now = System.currentTimeMillis();
        long previous = LAST_RATE_UPDATE.get();
        long elapsed = now - previous;
        if (elapsed <= 1000L || !LAST_RATE_UPDATE.compareAndSet(previous, now)) {
            return;
        }
        int errors = WINDOW_ERRORS.getAndSet(0);
        double rate = errors * 1000.0 / elapsed;
        MOVING_ERROR_RATE.updateAndGet(oldRate -> oldRate * 0.9 + rate * 0.1);
    }

    private static int threshold() {
        double rate = MOVING_ERROR_RATE.get();
        int calculated = (int) Math.ceil(25.0 / (1.0 + rate / 2.0));
        return Math.max(3, Math.min(25, calculated));
    }

    private static int freezeTimeoutSeconds() {
        int channels = ACTIVE_CHANNELS.get();
        if (channels < 2000) {
            return 30;
        }
        if (channels < 3000) {
            return 15;
        }
        if (channels < 5000) {
            return 7;
        }
        return 3;
    }

    private static String identifier(Channel channel) {
        String remoteIp = remoteIp(channel);
        if (remoteIp == null) {
            return "local:" + channel.remoteAddress();
        }
        if (FixerConfig.get().proxyWhitelist.contains(remoteIp)) {
            return channel.toString();
        }
        return remoteIp;
    }

    private static String remoteIp(Channel channel) {
        SocketAddress address = channel.remoteAddress();
        if (!(address instanceof InetSocketAddress inet)) {
            return null;
        }
        return inet.getAddress() == null ? inet.getHostString() : inet.getAddress().getHostAddress();
    }

    private static void setAutoRead(Channel channel, boolean autoRead) {
        try {
            channel.config().setAutoRead(autoRead);
        } catch (RuntimeException ignored) {
        }
    }

    private static <T> void setBufferSize(Channel channel, ChannelOption<T> option, T value) {
        ChannelConfig config = channel.config();
        try {
            config.setOption(option, value);
        } catch (RuntimeException ignored) {
        }
    }
}
