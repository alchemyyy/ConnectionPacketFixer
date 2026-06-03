package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.config.FixerConfig;
import net.minecraft.network.CompressionEncoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(CompressionEncoder.class)
public final class CompressionEncoderLimitMixin {
    @ModifyConstant(
        method = "encode(Lio/netty/channel/ChannelHandlerContext;Lio/netty/buffer/ByteBuf;Lio/netty/buffer/ByteBuf;)V",
        constant = @Constant(intValue = 0x800000),
        require = 0
    )
    private int connectionPacketFixer$packetSizeLimit(int original) {
        return FixerConfig.get().disablePacketLimits ? Integer.MAX_VALUE : original;
    }
}
