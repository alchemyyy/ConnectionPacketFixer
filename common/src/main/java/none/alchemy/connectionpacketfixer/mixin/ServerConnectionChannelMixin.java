package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.config.FixerConfig;
import none.alchemy.connectionpacketfixer.net.MalformedTrafficGuard;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.ReadTimeoutHandler;
import java.nio.channels.ClosedChannelException;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.server.network.ServerConnectionListener$1", priority = 1001)
public abstract class ServerConnectionChannelMixin {
    @Redirect(
        method = "initChannel(Lio/netty/channel/Channel;)V",
        at = @At(value = "NEW", target = "io/netty/handler/timeout/ReadTimeoutHandler", remap = false),
        require = 0,
        expect = 0
    )
    private ReadTimeoutHandler connectionPacketFixer$readTimeout(int seconds) {
        return new ReadTimeoutHandler(FixerConfig.get().safeDisconnectTimeoutSeconds());
    }

    @Inject(method = "initChannel(Lio/netty/channel/Channel;)V", at = @At("RETURN"), require = 0)
    private void connectionPacketFixer$installMalformedTrafficGuard(Channel channel, CallbackInfo ci) {
        channel.pipeline().addFirst("connectionpacketfixer_malformed_guard", new ChannelInboundHandlerAdapter() {
            @Override
            public void channelActive(ChannelHandlerContext ctx) throws Exception {
                MalformedTrafficGuard.channelActive(ctx);
                if (MalformedTrafficGuard.isBlocked(ctx)) {
                    MalformedTrafficGuard.freeze(ctx);
                    return;
                }
                super.channelActive(ctx);
            }

            @Override
            public void channelInactive(ChannelHandlerContext ctx) throws Exception {
                MalformedTrafficGuard.channelInactive(ctx);
                super.channelInactive(ctx);
            }

            @Override
            public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
                if (MalformedTrafficGuard.isBlocked(ctx)) {
                    return;
                }
                try {
                    super.channelRead(ctx, msg);
                } catch (Exception ex) {
                    MalformedTrafficGuard.recordFailure(ctx);
                    if (!MalformedTrafficGuard.isBlocked(ctx)) {
                        throw ex;
                    }
                }
            }

            @Override
            public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
                if (MalformedTrafficGuard.isBlocked(ctx)) {
                    return;
                }
                if (!(cause instanceof ClosedChannelException)) {
                    MalformedTrafficGuard.recordFailure(ctx);
                }
                ctx.fireExceptionCaught(cause);
            }
        });
    }
}
