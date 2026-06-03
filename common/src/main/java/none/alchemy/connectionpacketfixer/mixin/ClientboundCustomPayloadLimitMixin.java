package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.config.FixerConfig;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = ClientboundCustomPayloadPacket.class, priority = 1)
public final class ClientboundCustomPayloadLimitMixin {
    @ModifyConstant(method = "lambda$static$0", constant = @Constant(intValue = 0x100000), require = 0)
    private static int connectionPacketFixer$firstPayloadLimit(int original) {
        return FixerConfig.get().disableLoginLimits ? Integer.MAX_VALUE : original;
    }

    @ModifyConstant(method = "lambda$static$2", constant = @Constant(intValue = 0x100000), require = 0)
    private static int connectionPacketFixer$secondPayloadLimit(int original) {
        return FixerConfig.get().disableLoginLimits ? Integer.MAX_VALUE : original;
    }
}
