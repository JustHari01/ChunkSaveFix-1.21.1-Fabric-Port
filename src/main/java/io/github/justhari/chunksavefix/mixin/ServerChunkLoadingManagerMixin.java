package io.github.justhari.chunksavefix.mixin;

import net.minecraft.server.world.ChunkHolder;
import net.minecraft.server.world.ServerChunkLoadingManager;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

/**
 * Includes inaccessible holders and proto-chunks in the final shutdown flush.
 * The normal per-chunk save routine still checks whether each chunk can be written.
 */
@Mixin(ServerChunkLoadingManager.class)
abstract class ServerChunkLoadingManagerMixin {
    @ModifyArg(
            method = "save(Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/stream/Stream;filter(Ljava/util/function/Predicate;)Ljava/util/stream/Stream;",
                    ordinal = 0
            ),
            index = 0,
            require = 1
    )
    private Predicate<ChunkHolder> chunksavefix$includeInShutdownFlush(Predicate<ChunkHolder> original) {
        return holder -> true;
    }

    @ModifyArg(
            method = "save(Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/stream/Stream;filter(Ljava/util/function/Predicate;)Ljava/util/stream/Stream;",
                    ordinal = 1
            ),
            index = 0,
            require = 1
    )
    private Predicate<Chunk> chunksavefix$includeProtoChunks(Predicate<Chunk> original) {
        return chunk -> original.test(chunk) || chunk instanceof ProtoChunk;
    }
}
