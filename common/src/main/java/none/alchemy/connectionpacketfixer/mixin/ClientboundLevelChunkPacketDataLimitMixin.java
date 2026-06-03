package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.config.FixerConfig;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ClientboundLevelChunkPacketData.class)
public final class ClientboundLevelChunkPacketDataLimitMixin {
    @ModifyConstant(
        method = "<init>(Lnet/minecraft/network/RegistryFriendlyByteBuf;II)V",
        constant = @Constant(intValue = 0x200000),
        require = 0
    )
    private int connectionPacketFixer$chunkPacketLimit(int original) {
        return FixerConfig.get().disablePacketLimits ? Integer.MAX_VALUE : original;
    }
}
