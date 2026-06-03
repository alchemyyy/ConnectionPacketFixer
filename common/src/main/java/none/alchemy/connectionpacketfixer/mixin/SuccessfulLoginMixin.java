package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.access.ConnectionAccess;
import none.alchemy.connectionpacketfixer.net.MalformedTrafficGuard;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.Connection;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLoginPacketListenerImpl.class)
public abstract class SuccessfulLoginMixin {
    @Shadow
    @Final
    private Connection connection;

    @Inject(method = "finishLoginAndWaitForClient", at = @At("TAIL"), require = 0)
    private void connectionPacketFixer$markAuthenticated(GameProfile profile, CallbackInfo ci) {
        MalformedTrafficGuard.markAuthenticated(((ConnectionAccess) connection).connectionPacketFixer$getChannel());
    }
}
