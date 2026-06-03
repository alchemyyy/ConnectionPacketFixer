package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.ConnectionPacketFixer;
import none.alchemy.connectionpacketfixer.config.FixerConfig;
import none.alchemy.connectionpacketfixer.net.MalformedTrafficGuard;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;
import java.nio.channels.ClosedChannelException;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketListener;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public abstract class ConnectionErrorLimitMixin {
    @Shadow
    private volatile PacketListener packetListener;

    @Shadow
    private DisconnectionDetails disconnectionDetails;

    @Unique
    private int connectionPacketFixer$errorCount;

    @Unique
    private Packet<?> connectionPacketFixer$lastPacket;

    @Shadow
    public abstract void disconnect(Component reason);

    @Inject(method = "exceptionCaught", at = @At("HEAD"), require = 0)
    private void connectionPacketFixer$countNetworkErrors(ChannelHandlerContext ctx, Throwable cause, CallbackInfo ci) {
        if (!(cause instanceof ClosedChannelException)) {
            MalformedTrafficGuard.recordFailure(ctx);
        }

        connectionPacketFixer$errorCount++;
        if (FixerConfig.get().debugPrintMessages && disconnectionDetails == null && !(cause instanceof ClosedChannelException)) {
            ConnectionPacketFixer.LOG.warn("Network error in {} for {}", ctx.name(), connectionPacketFixer$listenerName(), cause);
            if (connectionPacketFixer$lastPacket != null) {
                ConnectionPacketFixer.LOG.warn("Last packet queued before error: {}", connectionPacketFixer$lastPacket.type());
            }
        }

        if (connectionPacketFixer$errorCount < 20) {
            return;
        }

        connectionPacketFixer$errorCount = Integer.MIN_VALUE / 2;
        disconnect(Component.literal("Too many network errors"));
        ctx.channel().disconnect().addListener(disconnectFuture ->
            ctx.channel().deregister().addListener(deregisterFuture ->
                ctx.channel().close().addListener(closeFuture -> {
                    for (String name : new ArrayList<>(ctx.channel().pipeline().names())) {
                        try {
                            ctx.channel().pipeline().remove(name);
                        } catch (RuntimeException ignored) {
                        }
                    }
                })
            )
        );
    }

    @Redirect(
        method = "disconnect(Lnet/minecraft/network/DisconnectionDetails;)V",
        at = @At(value = "INVOKE", target = "Lio/netty/channel/ChannelFuture;awaitUninterruptibly()Lio/netty/channel/ChannelFuture;", remap = false),
        require = 0
    )
    private ChannelFuture connectionPacketFixer$boundedDisconnectWait(ChannelFuture future) {
        try {
            future.await(10L, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            ConnectionPacketFixer.LOG.warn("Interrupted while waiting for network disconnect cleanup");
        }
        return future;
    }

    @Inject(method = "doSendPacket", at = @At("HEAD"), require = 0)
    private void connectionPacketFixer$rememberPacket(Packet<?> packet, PacketSendListener listener, boolean flush, CallbackInfo ci) {
        connectionPacketFixer$lastPacket = packet;
    }

    @Inject(method = "doSendPacket", at = @At("RETURN"), require = 0)
    private void connectionPacketFixer$clearPacket(Packet<?> packet, PacketSendListener listener, boolean flush, CallbackInfo ci) {
        connectionPacketFixer$lastPacket = null;
    }

    @Unique
    private String connectionPacketFixer$listenerName() {
        PacketListener listener = packetListener;
        if (listener instanceof ServerGamePacketListenerImpl serverListener) {
            return serverListener.getPlayer().getName().getString();
        }
        return String.valueOf(listener);
    }
}
