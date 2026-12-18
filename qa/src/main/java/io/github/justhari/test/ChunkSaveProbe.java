package io.github.justhari.test;

import net.fabricmc.api.ModInitializer;
import net.minecraft.server.world.ServerChunkLoadingManager;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WrapperProtoChunk;
import sun.misc.Unsafe;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.function.Predicate;

public final class ChunkSaveProbe implements ModInitializer {
    @Override
    @SuppressWarnings("unchecked")
    public void onInitialize() {
        try {
            Field field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            Unsafe unsafe = (Unsafe) field.get(null);
            Object manager = unsafe.allocateInstance(ServerChunkLoadingManager.class);
            Method handler = Arrays.stream(ServerChunkLoadingManager.class.getDeclaredMethods())
                    .filter(m -> m.getName().contains("chunksavefix$includeProtoChunks"))
                    .filter(m -> Arrays.equals(m.getParameterTypes(), new Class<?>[]{Predicate.class})
                            && m.getReturnType() == Predicate.class)
                    .findFirst().orElseThrow();
            handler.setAccessible(true);
            Predicate<Chunk> vanilla = c -> c instanceof WorldChunk || c instanceof WrapperProtoChunk;
            Predicate<Chunk> modified = (Predicate<Chunk>) handler.invoke(manager, vanilla);
            Chunk proto = (Chunk) unsafe.allocateInstance(ProtoChunk.class);
            Chunk world = (Chunk) unsafe.allocateInstance(WorldChunk.class);
            Chunk wrapper = (Chunk) unsafe.allocateInstance(WrapperProtoChunk.class);
            if (vanilla.test(proto) || !modified.test(proto) || !modified.test(world)
                    || !modified.test(wrapper) || modified.test(null)) {
                throw new AssertionError("Unexpected shutdown predicate result");
            }
            System.out.println("CHUNKSAVE_PROBE_PASS proto=true world=true wrapper=true null=false");
        } catch (Throwable e) {
            e.printStackTrace();
            System.exit(2);
        }
        System.exit(0);
    }
}
