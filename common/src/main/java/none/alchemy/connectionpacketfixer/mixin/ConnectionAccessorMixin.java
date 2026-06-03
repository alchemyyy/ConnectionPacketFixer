package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.access.ConnectionAccess;
import io.netty.channel.Channel;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Connection.class)
public interface ConnectionAccessorMixin extends ConnectionAccess {
    @Override
    @Accessor("channel")
    Channel connectionPacketFixer$getChannel();
}
