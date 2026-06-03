package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.config.FixerConfig;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import java.util.List;
import net.minecraft.network.CompressionDecoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CompressionDecoder.class, priority = 99)
public abstract class CompressionDecoderLimitMixin {
    @Shadow
    private boolean validateDecompressed;

    @Unique
    private boolean connectionPacketFixer$restoreValidation;

    @Inject(method = "decode", at = @At("HEAD"), require = 0)
    private void connectionPacketFixer$relaxDecompressedCheck(ChannelHandlerContext ctx, ByteBuf input, List<Object> output, CallbackInfo ci) {
        if (FixerConfig.get().disablePacketLimits) {
            connectionPacketFixer$restoreValidation = validateDecompressed;
            validateDecompressed = false;
        }
    }

    @Inject(method = "decode", at = @At("RETURN"), require = 0)
    private void connectionPacketFixer$restoreDecompressedCheck(ChannelHandlerContext ctx, ByteBuf input, List<Object> output, CallbackInfo ci) {
        if (FixerConfig.get().disablePacketLimits) {
            validateDecompressed = connectionPacketFixer$restoreValidation;
        }
    }
}
