package sambarfield.com.chunkingHopper.infra.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.file.FileConfiguration;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.infra.config.model.CollectorSettings;
import sambarfield.com.chunkingHopper.infra.config.model.ConfigModel;
import sambarfield.com.chunkingHopper.infra.config.model.DatabaseSettings;
import sambarfield.com.chunkingHopper.infra.config.model.MessageSettings;

import java.util.HashMap;
import java.util.Map;

public class ConfigurationService {

    private final ChunkingHopper plugin;
    private volatile ConfigModel config;

    public ConfigurationService(ChunkingHopper plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        // Create the config if it doesn't exist
        plugin.saveDefaultConfig();

        // Add any missing keys to support config changes
        plugin.getConfig().options().copyDefaults(true);
        plugin.saveConfig();

        plugin.reloadConfig();
        FileConfiguration yaml = plugin.getConfig();

        // Map database settings
        ConfigurationSection dbSec = getSection(yaml, "database");
        DatabaseSettings dbSettings = new DatabaseSettings(
                dbSec.getString("host", "localhost"),
                dbSec.getInt("port", 3306),
                dbSec.getString("name", "hopper"),
                dbSec.getString("username", "hopper"),
                dbSec.getString("password", "hopper")
        );

        // Map collector settings
        ConfigurationSection collSec = getSection(yaml, "collector");
        CollectorSettings collectorSettings = new CollectorSettings(
                collSec.getBoolean("allowUpgrades", true),
                collSec.getInt("upgradeCreditCost", 50000),
                collSec.getBoolean("allowCollectorVisualisation", true),
                collSec.getBoolean("allowLinkRetrieval", true),
                collSec.getInt("scannerItemAgeDelayTicks", 20),
                collSec.getInt("scannerIntervalTicks", 20),
                collSec.getInt("maxCollectorsPerChunk", 3),
                collSec.getInt("visualisationTaskTicks", 10),
                collSec.getInt("defaultCollectorsLimit", 12),
                collSec.getInt("maxStorageLinkDistance", 100)
        );

        // Map message settings
        ConfigurationSection msgSec = getSection(yaml, "messages");
        Map<String, String> messageMap = new HashMap<>();

        for (String key : msgSec.getKeys(false)) {
            messageMap.put(key, msgSec.getString(key));
        }

        MessageSettings msgSettings = new MessageSettings(messageMap);

        // Create the full config model
        this.config = new ConfigModel(dbSettings, collectorSettings, msgSettings);

        plugin.getLogger().info("Configuration loaded.");
    }

    public ConfigModel getConfig() {
        return config;
    }

    // Null safe section fetch
    private ConfigurationSection getSection(FileConfiguration config, String path) {
        ConfigurationSection section = config.getConfigurationSection(path);
        return section != null ? section : new MemoryConfiguration();
    }

}
