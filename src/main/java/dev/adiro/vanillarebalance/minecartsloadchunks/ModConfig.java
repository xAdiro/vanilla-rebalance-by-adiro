package dev.adiro.vanillarebalance.minecartsloadchunks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class ModConfig {
    public boolean loadChunks; // Whether the mod in entirety is active. set to false in order to disable mod.
    public boolean spamConsole;
    public boolean alwaysLoad; // If true, minecarts always load the chunks they're in, no matter the speed.
    // ^^ Remember that chest_minecarts spawn naturally and will cause chunk loading. Consider disabling chest_minecarts or not activating "always loading" at all.
    public boolean smartLoad; // If true, minecarts consider their movement to load only needed chunks.

    public int cartLoadDuration; //How long in seconds each chunk should remain loaded after a moving cart loads it.

    public String noChunkLoadingTagName; //What tag to use on minecart to stop it from loading chunks

    //True/false for each type of minecart
    public boolean loadMinecarts;
    public boolean loadFurnaceMinecarts;
    public boolean loadChestMinecarts;
    public boolean loadHopperMinecarts;
    public boolean loadTntMinecarts;
    public boolean loadCommandBlockMinecarts;
    // File location for the configuration file
    private static final String CONFIG_PATH = "config/minecartsloadchunks.json";

    /**
     * Constructor that sets default values.
     */
    public ModConfig() {
        // Set default values for the configuration options.
        this.loadChunks = true;
        this.spamConsole = false;
        this.alwaysLoad = false;
        this.smartLoad = false;          // experimental
        this.cartLoadDuration = 5;      // default: 5 seconds
        this.noChunkLoadingTagName = "no_chunk_load";

        this.loadMinecarts = true;
        this.loadFurnaceMinecarts = true;
        this.loadChestMinecarts = true;
        this.loadHopperMinecarts = true;
        this.loadTntMinecarts = false;
        this.loadCommandBlockMinecarts = false;
    }

    /**
     * Loads the configuration from a JSON file.
     * If the file does not exist, a default configuration is created and saved.
     *
     * @return the loaded or newly created configuration.
     */
    public static ModConfig loadConfig() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        File configFile = new File(CONFIG_PATH);

        if (!configFile.getParentFile().exists()) {
            configFile.getParentFile().mkdirs();
        }

        if (!configFile.exists()) {
            ModConfig defaultConfig = new ModConfig();
            defaultConfig.saveConfig();
            return defaultConfig;
        }

        // Otherwise, try to load the configuration from the file.
        try (FileReader reader = new FileReader(configFile)) {
            ModConfig config = gson.fromJson(reader, ModConfig.class);
            if (config == null) {
                // If the file was empty or invalid, create a default config.
                config = new ModConfig();
                config.saveConfig();
            }
            return config;
        } catch (IOException e) {
            e.printStackTrace();
            // If an error occurs, return a default configuration.
            ModConfig defaultConfig = new ModConfig();
            defaultConfig.saveConfig();
            return defaultConfig;
        }
    }

    /**
     * Saves the current configuration to a JSON file.
     */
    public void saveConfig() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        File configFile = new File(CONFIG_PATH);

        if (!configFile.getParentFile().exists()) {
            configFile.getParentFile().mkdirs();
        }

        try (FileWriter writer = new FileWriter(configFile)) {
            gson.toJson(this, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public EntityType<?>[] getMinecartTypes() {
        List<EntityType<?>> minecartTypes = new ArrayList<>();

        if (loadMinecarts) minecartTypes.add(EntityTypes.MINECART);
        if (loadChestMinecarts) minecartTypes.add(EntityTypes.CHEST_MINECART);
        if (loadFurnaceMinecarts) minecartTypes.add(EntityTypes.FURNACE_MINECART);
        if (loadHopperMinecarts) minecartTypes.add(EntityTypes.HOPPER_MINECART);
        if (loadTntMinecarts) minecartTypes.add(EntityTypes.TNT_MINECART);
        if (loadCommandBlockMinecarts) minecartTypes.add(EntityTypes.COMMAND_BLOCK_MINECART);

        return minecartTypes.toArray(new EntityType<?>[0]);
    }
}
