package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.config.FixerConfig;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = ServerLoginPacketListenerImpl.class, priority = 1001)
public abstract class ServerLoginPacketListenerTimeoutMixin {
    @ModifyConstant(method = "tick", constant = @Constant(intValue = 600, ordinal = 0), require = 0, expect = 0)
    private int connectionPacketFixer$loginTimeout(int original) {
        return FixerConfig.get().safeLoginTimeoutTicks();
    }
}
