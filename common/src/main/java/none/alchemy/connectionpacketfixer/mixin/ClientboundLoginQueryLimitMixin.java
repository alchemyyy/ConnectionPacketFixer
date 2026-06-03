package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.ConnectionPacketFixer;
import none.alchemy.connectionpacketfixer.config.FixerConfig;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import net.minecraft.network.protocol.login.custom.DiscardedQueryPayload;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientboundCustomQueryPacket.class)
public final class ClientboundLoginQueryLimitMixin {
    @Inject(
        method = "readUnknownPayload",
        at = @At(value = "INVOKE", target = "Ljava/lang/IllegalArgumentException;<init>(Ljava/lang/String;)V"),
        cancellable = true,
        require = 0
    )
    private static void connectionPacketFixer$acceptLargeUnknownPayload(
        ResourceLocation id,
        FriendlyByteBuf data,
        CallbackInfoReturnable<DiscardedQueryPayload> cir
    ) {
        if (FixerConfig.get().debugPrintMessages) {
            ConnectionPacketFixer.LOG.warn("Discarding oversized unknown clientbound login query payload {} ({} bytes)", id, data.readableBytes());
        }
        if (FixerConfig.get().disableLoginLimits) {
            cir.setReturnValue(new DiscardedQueryPayload(id));
        }
    }
}
