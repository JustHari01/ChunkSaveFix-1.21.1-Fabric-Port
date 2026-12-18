# Chunk Save Fix (UNOFFICIAL) — Fabric 1.21.1

An unofficial Fabric port of Chunk Save Fix for Minecraft 1.21.1. It adjusts the server's shutdown flush so inaccessible chunk holders and proto-chunks can reach the normal chunk-save routine. Vanilla's checks for existing level chunks and disk writes remain in place.

## Compatibility

- Minecraft Java Edition 1.21.1
- Fabric Loader 0.16.14 or newer
- Java 21 or newer
- Server-side mod. Clients do not need it.

## Behavior and limits

The mixin changes the first two `Stream.filter` predicates in `ServerChunkLoadingManager.save(boolean)`, used by the shutdown flush. It includes inaccessible holders and `ProtoChunk` instances alongside the types vanilla already accepts. The per-chunk save routine retains its checks for existing level chunks, empty chunks and whether data needs saving. Two isolated dedicated-server runs started and stopped with exit status zero. A block placed in a force-loaded chunk survived shutdown and restart. The logs report saves in all three dimensions. The test does not reproduce every condition behind MC-224729 or independently establish that the proto-chunk branch fixes it. Keep world backups.

An additional isolated runtime probe checked the applied mixin's predicate with a proto-chunk, a world chunk, a wrapper proto-chunk and null. The probe passed. It is not included in the distributed JAR.

The separate `qa` project contains this probe. After building the release JAR, run `./gradlew -p qa runServer -x downloadAssets`. It prints `CHUNKSAVE_PROBE_PASS` and exits before opening a world.

## Attribution and license

The original Chunk Saving Fix is by SuperCoder79 and is licensed under MIT: <https://github.com/jaskarth/chunksavingfix-fabric>. The 1.20.1 Chunk Save Fix project is published by Askaban, credits elocindev for coding that port, and lists MIT: <https://www.curseforge.com/minecraft/mc-mods/chunk-save-fix>. This 1.21.1 port retains those credits and the MIT notice in `LICENSE`.

Port source: <https://github.com/JustHari01/ChunkSaveFix-1.21.1-Fabric-Port>

AI tools assisted with adapting the mixin for Minecraft 1.21.1, creating the project icon, and preparing project metadata and documentation.
