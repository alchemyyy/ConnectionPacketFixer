package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.access.NbtQuotaAccess;
import net.minecraft.nbt.NbtAccounter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(NbtAccounter.class)
public abstract class NbtAccounterQuotaMixin implements NbtQuotaAccess {
    @Shadow
    @Final
    @Mutable
    private long quota;

    @Unique
    private long connectionPacketFixer$originalQuota = Long.MIN_VALUE;

    @Override
    public void connectionPacketFixer$setQuota(long quota) {
        if (connectionPacketFixer$originalQuota == Long.MIN_VALUE) {
            connectionPacketFixer$originalQuota = this.quota;
        }
        this.quota = quota;
    }

    @Override
    public long connectionPacketFixer$getOriginalQuota() {
        return connectionPacketFixer$originalQuota == Long.MIN_VALUE ? quota : connectionPacketFixer$originalQuota;
    }
}
