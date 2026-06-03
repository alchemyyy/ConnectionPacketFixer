package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.access.NbtQuotaAccess;
import none.alchemy.connectionpacketfixer.config.FixerConfig;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FriendlyByteBuf.class)
public final class FriendlyByteBufNbtLimitMixin {
    @Inject(
        method = "readNbt(Lio/netty/buffer/ByteBuf;Lnet/minecraft/nbt/NbtAccounter;)Lnet/minecraft/nbt/Tag;",
        at = @At("HEAD"),
        require = 0
    )
    private static void connectionPacketFixer$relaxNbtQuota(ByteBuf input, NbtAccounter accounter, CallbackInfoReturnable<Tag> cir) {
        if (FixerConfig.get().disablePacketLimits && accounter instanceof NbtQuotaAccess access) {
            access.connectionPacketFixer$setQuota(Long.MAX_VALUE);
        }
    }
}
