package none.alchemy.connectionpacketfixer.mixin;

import none.alchemy.connectionpacketfixer.ConnectionPacketFixer;
import none.alchemy.connectionpacketfixer.config.FixerConfig;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LevelChunk.class)
public abstract class ChunkSectionPacketDataMixin {
    @Redirect(
        method = "replaceWithPacketData",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;read(Lnet/minecraft/network/FriendlyByteBuf;)V"),
        require = 0
    )
    private void connectionPacketFixer$skipEmptySectionRead(LevelChunkSection section, FriendlyByteBuf data) {
        if (data.readableBytes() > 0) {
            section.read(data);
            return;
        }
        if (FixerConfig.get().debugPrintMessages) {
            ConnectionPacketFixer.LOG.warn("Skipped a chunk section packet read because no bytes remained");
        }
    }
}
