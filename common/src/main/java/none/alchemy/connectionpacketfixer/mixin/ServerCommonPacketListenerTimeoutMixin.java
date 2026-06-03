package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.access.ConnectionAccess;
import none.alchemy.connectionpacketfixer.config.FixerConfig;
import io.netty.channel.Channel;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerCommonPacketListenerImpl.class, priority = 1001)
public abstract class ServerCommonPacketListenerTimeoutMixin {
    @Shadow
    private boolean keepAlivePending;

    @Shadow
    @Final
    public Connection connection;

    @Shadow
    @Final
    private MinecraftServer server;

    @ModifyConstant(method = "keepConnectionAlive", constant = @Constant(longValue = 15000L, ordinal = 0), require = 0, expect = 0)
    private long connectionPacketFixer$keepAliveTimeout(long original) {
        return keepAlivePending ? FixerConfig.get().keepAlivePendingMillis() : original;
    }

    @Inject(method = "disconnect(Lnet/minecraft/network/DisconnectionDetails;)V", at = @At("RETURN"), require = 0)
    private void connectionPacketFixer$finishOpenChannelDisconnect(DisconnectionDetails details, CallbackInfo ci) {
        Channel channel = ((ConnectionAccess) connection).connectionPacketFixer$getChannel();
        channel.eventLoop().execute(() -> {
            if (channel.isOpen()) {
                connection.disconnect(details.reason());
                server.execute(connection::handleDisconnection);
            }
        });
    }
}
