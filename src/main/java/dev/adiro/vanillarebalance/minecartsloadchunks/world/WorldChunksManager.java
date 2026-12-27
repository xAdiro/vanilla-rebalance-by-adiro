package dev.adiro.vanillarebalance.minecartsloadchunks.world;

import dev.adiro.vanillarebalance.minecartsloadchunks.MinecartsLoadChunks;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.ChunkPos;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class WorldChunksManager {
    private static final Map<ServerLevel, ConcurrentHashMap<ChunkPos, ChunkData>> WORLD_DATA = new HashMap<>();

    /**
     * Returns the persistent file for a given level.
     * @param level target level
     * @return the level's persistent file
     */
    public static Optional<File> getPersistentFileForWorld(ServerLevel level) {
        MinecraftServer server = level.getServer();

        // Get the level's save directory using WorldSavePath.ROOT.
        Path worldRoot = server.getWorldPath(LevelResource.ROOT);
        String worldId = level.dimension().identifier().getPath();

        File worldFolder = new File(worldRoot.toFile(), worldId);
        if (!worldFolder.exists()) {
            if (!worldFolder.mkdirs()) return Optional.empty();
        }
        return Optional.of(new File(worldFolder, "minecartsloadchunks_forced_chunks.json"));
    }

    /**
     * Loads persistent forced-chunk data for a given level.
     * @param level target level
     * @return loaded chunks
     */
    public static int loadPersistentChunksForWorld(ServerLevel level) {
        int loadedCount = 0;
        if (WORLD_DATA.containsKey(level)) return loadedCount; // already loaded

        MinecraftServer server = level.getServer();
        long currentTick = server.getTickCount();

        Optional<File> optionalFile = getPersistentFileForWorld(level);
        if (optionalFile.isEmpty() || !optionalFile.get().exists()) {
            System.out.printf("Loaded %d forceloaded chunks for level %s.%n", loadedCount, level.dimension().identifier());
            WORLD_DATA.put(level, new ConcurrentHashMap<>());
            return loadedCount;
        }

        File persistentFile = optionalFile.get();
        Gson gson = new Gson();
        try (FileReader reader = new FileReader(persistentFile)) {
            ChunkData[] chunksToLoad = gson.fromJson(reader, ChunkData[].class);
            if (chunksToLoad == null) return loadedCount;

            ConcurrentHashMap<ChunkPos, ChunkData> worldData = WORLD_DATA.getOrDefault(level, new ConcurrentHashMap<>());
            for (ChunkData chunkData : chunksToLoad) {
                // [!] When the player closes the level, the ticks are reset.
                // In simple terms, this is needed because:
                //
                // Suppose there's a chunk that should expire in tick 500
                // the level is in the tick 300 and the player leaves the level.
                // When he rejoins, the tick's back to 1.
                //
                // So, instead of keeping the chunk to expire at tick 500,
                // we get the expiry tick (500), minus the saved tick (300)
                // that is what remained for the chunk to be unloaded
                // so we get the currentTick + what remained, and there we go
                chunkData.expiryTick = currentTick + chunkData.expiryTick - chunkData.savedTick;

                boolean isChunkForced = chunkData.expiryTick > currentTick;
                level.setChunkForced(chunkData.pos.x(), chunkData.pos.z(), isChunkForced);

                if (isChunkForced) {
                    worldData.put(chunkData.pos, chunkData);
                    loadedCount++;
                    System.out.printf("Restored forced chunk at (%d, %d) in level %s%n", chunkData.pos.x(), chunkData.pos.z(), chunkData.worldId);
                }
            }
            WORLD_DATA.put(level, worldData);

            System.out.printf("Loaded %d forceloaded chunks for level %s.%n", loadedCount, level.dimension().identifier());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return loadedCount;
    }

    /**
     * Saves persistent forced-chunk data for a given level.
     * @param world target level
     * @return loaded chunks
     */
    public static int savePersistentChunksForWorld(ServerLevel world) {
        long currentTick = world.getServer().getTickCount();

        Optional<File> optionalFile = getPersistentFileForWorld(world);
        if (optionalFile.isEmpty()) {
            System.out.println("[!] [MinecartsLoadChunks] Could not save level, since the file could not be created.");
            return 0;
        }

        ConcurrentHashMap<ChunkPos, ChunkData> worldData = WORLD_DATA.getOrDefault(world, new ConcurrentHashMap<>());
        Collection<ChunkData> forcedChunks = worldData.values();

        for (ChunkData data : forcedChunks) {
            data.savedTick = currentTick;
        }

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(optionalFile.get())) {
            gson.toJson(forcedChunks, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (MinecartsLoadChunks.getConfig().spamConsole) {
            System.out.printf("Saved %d forceloaded chunks for level %s.%n", forcedChunks.size(), world.dimension().identifier());
        }
        return forcedChunks.size();
    }

    /**
     * Sets a chunk to be forcefully loaded
     * @param level target level
     * @param pos chunk position
     */
    public static void forceLoadChunk(ServerLevel level, ChunkPos pos) {
        if (!WORLD_DATA.containsKey(level)) return; // level not loaded yet

        ConcurrentHashMap<ChunkPos, ChunkData> worldData = WORLD_DATA.get(level);
        long currentTick = level.getServer().getTickCount();

        long expiryTick = currentTick + (long) MinecartsLoadChunks.getConfig().cartLoadDuration * 20;
        var chunkData = new ChunkData(level.dimension().toString(), pos, expiryTick, currentTick);
        if (worldData.put(chunkData.pos, chunkData) == null) {
            level.setChunkForced(pos.x(), pos.z(), true);
        }
    }

    /**
     * Unsets chunks to be forcefully loaded if the time has expired.
     * @param level target level
     */
    public static void freeChunks(ServerLevel level) {
        if (!WORLD_DATA.containsKey(level)) return;
        ConcurrentHashMap<ChunkPos, ChunkData> worldData = WORLD_DATA.get(level);
        long currentTick = level.getServer().getTickCount();

        Iterator<ChunkData> iterator = worldData.values().iterator();
        while (iterator.hasNext()) {
            ChunkData data = iterator.next();
            if (currentTick > data.expiryTick) {
                level.setChunkForced(data.pos.x(), data.pos.z(), false);
                iterator.remove();
            }
        }
    }
}
