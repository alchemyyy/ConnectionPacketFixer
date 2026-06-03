package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.config.FixerConfig;
import io.netty.handler.timeout.ReadTimeoutHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.network.Connection$1")
public abstract class ConnectionChannelInitializerMixin {
    @Redirect(
        method = "initChannel(Lio/netty/channel/Channel;)V",
        at = @At(value = "NEW", target = "io/netty/handler/timeout/ReadTimeoutHandler", remap = false),
        require = 0,
        expect = 0
    )
    private ReadTimeoutHandler connectionPacketFixer$readTimeout(int seconds) {
        return new ReadTimeoutHandler(FixerConfig.get().safeDisconnectTimeoutSeconds());
    }
}
