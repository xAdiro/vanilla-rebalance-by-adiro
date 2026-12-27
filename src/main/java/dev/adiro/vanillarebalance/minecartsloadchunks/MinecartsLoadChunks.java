package dev.adiro.vanillarebalance.minecartsloadchunks;
import dev.adiro.vanillarebalance.MakeCamelsMilkableModInitializer;
import dev.adiro.vanillarebalance.minecartsloadchunks.world.WorldChunksManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;


/**
 * Credit to https://github.com/cpagentboot/MinecartsLoadChunks
 */
public class MinecartsLoadChunks implements ModInitializer{
    private final Map<ServerLevel, Long> WORLD_LAST_SAVED = new HashMap<>();

    private EntityType<?>[] MINECART_TYPES;

    private static ModConfig CONFIG;
    @Override
    public void onInitialize() {
        CONFIG = ModConfig.loadConfig();
        MINECART_TYPES = getConfig().getMinecartTypes();

        if (getConfig().loadChunks) {
            ServerTickEvents.START_SERVER_TICK.register(this::onServerTick);
        }

        MakeCamelsMilkableModInitializer.LOGGER.info("Minecarts load chunks loading!");
    }

    private void onServerTick(MinecraftServer server) {
        long currentTick = server.getTickCount();

        for (ServerLevel level : server.getAllLevels()) {
            WorldChunksManager.loadPersistentChunksForWorld(level);

            for (EntityType<?> type : MINECART_TYPES) {
                for (AbstractMinecart minecart : level.getEntities((EntityType<AbstractMinecart>) type, e -> true)) {
                    if (!getConfig().alwaysLoad) {
                        boolean isTaggedToNotLoad = minecart.entityTags().contains(getConfig().noChunkLoadingTagName);
                        if(isTaggedToNotLoad){
                            continue;
                        }

                        boolean isMoving = minecart.getDeltaMovement().lengthSqr() > 1e-6;
                        if(!isMoving){
                            continue;
                        }
                    }

                    if (getConfig().smartLoad) {
                        Vec3 pos = minecart.position();
                        Vec3 vel = minecart.getDeltaMovement();
                        double x = pos.x + vel.x;
                        double z = pos.z + vel.z;

                        int chunkX = (int)(x / 16);
                        int chunkZ = (int)(z / 16);
                        if (x < 0) chunkX--;
                        if (z < 0) chunkZ--;
                        ChunkPos nextChunkPos = new ChunkPos(chunkX, chunkZ);

                        WorldChunksManager.forceLoadChunk(level, minecart.chunkPosition());
                        WorldChunksManager.forceLoadChunk(level, nextChunkPos);
                    } else {
                        ChunkPos centerChunk = new ChunkPos(minecart.chunkPosition().x(), minecart.chunkPosition().z());
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dz = -1; dz <= 1; dz++) {
                                ChunkPos cp = new ChunkPos(centerChunk.x() + dx, centerChunk.z() + dz);
                                WorldChunksManager.forceLoadChunk(level, cp);
                            }
                        }
                    }
                }
            }

            WorldChunksManager.freeChunks(level);

            // Save this level's persistent data every 5 seconds (100 ticks).
            long lastSaveTick = WORLD_LAST_SAVED.getOrDefault(level, 0L);
            if (currentTick - lastSaveTick >= 5 * 20) {
                WorldChunksManager.savePersistentChunksForWorld(level);
                WORLD_LAST_SAVED.put(level, currentTick);
            }
        }
    }

    public static ModConfig getConfig() {
        return CONFIG;
    }
}
