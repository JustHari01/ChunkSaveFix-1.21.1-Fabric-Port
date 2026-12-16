package io.github.justhari.chunksavefix.mixin;

import net.minecraft.server.world.ChunkHolder;
import net.minecraft.server.world.ServerChunkLoadingManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

/**
 * Includes holders that vanilla marks inaccessible in the final shutdown-flush pass.
 * Vanilla's chunk-type predicate and the actual per-chunk save routine remain intact.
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
}
