# Chunk Save Fix (UNOFFICIAL) — Fabric 1.21.1

An unofficial Fabric port of Chunk Save Fix for Minecraft 1.21.1. It adjusts the server's shutdown flush so chunks rejected by vanilla's `isAccessible` predicate still reach the existing chunk-type and save checks. The normal chunk-save method remains responsible for writing data to disk.

## Compatibility

- Minecraft Java Edition 1.21.1
- Fabric Loader 0.16.14 or newer
- Java 21 or newer
- Server-side mod. Clients do not need it.

## Behavior and limits

The mixin changes only the first `Stream.filter` in `ServerChunkLoadingManager.save(boolean)`, used by the shutdown flush. It does not bypass vanilla's eligible-chunk type filter or the actual chunk-save routine. In an isolated dedicated-server run, Minecraft reached the startup `Done` marker and the shutdown log reported all chunks saved in all three dimensions. The Gradle `runServer` task then reported exit status 130 after those shutdown messages, so this is log-level startup and save evidence, not a zero-exit Gradle task result. The smoke check does not reproduce every condition behind MC-224729.

## Attribution and license

The original Chunk Saving Fix is by SuperCoder79 and is licensed under MIT: <https://github.com/jaskarth/chunksavingfix-fabric>. The 1.20.1 Chunk Save Fix project is published by Askaban, credits elocindev for coding that port, and lists MIT: <https://www.curseforge.com/minecraft/mc-mods/chunk-save-fix>. This 1.21.1 port retains those credits and the MIT notice in `LICENSE`.

Port source: <https://github.com/JustHari01/ChunkSaveFix-1.21.1-Fabric-Port>

AI tools assisted with adapting the mixin for Minecraft 1.21.1, creating the project icon, and preparing project metadata and documentation.
