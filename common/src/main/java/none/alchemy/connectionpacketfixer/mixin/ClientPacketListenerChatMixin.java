package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.ConnectionPacketFixer;
import none.alchemy.connectionpacketfixer.config.FixerConfig;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerChatMixin {
    @Inject(
        method = "handlePlayerChat",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/Connection;disconnect(Lnet/minecraft/network/chat/Component;)V"),
        cancellable = true,
        require = 0
    )
    private void connectionPacketFixer$ignoreChatVerificationDisconnect(ClientboundPlayerChatPacket packet, CallbackInfo ci) {
        if (FixerConfig.get().debugPrintMessages) {
            ConnectionPacketFixer.LOG.warn("Signed chat verification failed for message: {}", packet.body().content());
        }
        if (FixerConfig.get().disableChatVerificationDisconnect) {
            ci.cancel();
        }
    }
}
