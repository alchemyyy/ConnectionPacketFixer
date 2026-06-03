package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.ConnectionPacketFixer;
import none.alchemy.connectionpacketfixer.config.FixerConfig;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.network.protocol.login.custom.CustomQueryAnswerPayload;
import net.minecraft.network.protocol.login.custom.DiscardedQueryAnswerPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerboundCustomQueryAnswerPacket.class)
public final class ServerboundLoginQueryResponseLimitMixin {
    @Inject(
        method = "readUnknownPayload",
        at = @At(value = "INVOKE", target = "Ljava/lang/IllegalArgumentException;<init>(Ljava/lang/String;)V"),
        cancellable = true,
        require = 0
    )
    private static void connectionPacketFixer$acceptLargeUnknownPayload(
        FriendlyByteBuf data,
        CallbackInfoReturnable<CustomQueryAnswerPayload> cir
    ) {
        if (FixerConfig.get().debugPrintMessages) {
            ConnectionPacketFixer.LOG.warn("Discarding oversized unknown serverbound login query response ({} bytes)", data.readableBytes());
        }
        if (FixerConfig.get().disableLoginLimits) {
            cir.setReturnValue(DiscardedQueryAnswerPayload.INSTANCE);
        }
    }
}
