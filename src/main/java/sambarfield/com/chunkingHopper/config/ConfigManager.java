package sambarfield.com.chunkingHopper.config;

import org.bukkit.configuration.file.FileConfiguration;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.config.configs.CollectorConfig;
import sambarfield.com.chunkingHopper.config.configs.DatabaseConfig;
import sambarfield.com.chunkingHopper.config.configs.MessagesConfig;

public class ConfigManager {
    private final ChunkingHopper plugin;
    private DatabaseConfig databaseConfig;
    private CollectorConfig collectorConfig;
    private MessagesConfig messagesConfig;

    public ConfigManager(ChunkingHopper plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        this.databaseConfig = new DatabaseConfig(config.getConfigurationSection("database"));
        this.collectorConfig = new CollectorConfig(config.getConfigurationSection("collector"));
        this.messagesConfig = new MessagesConfig(config.getConfigurationSection("messages"));
        this.plugin.getLogger().info("Config loaded.");
    }

    public DatabaseConfig getDatabase() {
        return databaseConfig;
    }

    public CollectorConfig getCollector() {
        return collectorConfig;
    }

    public MessagesConfig getMessages() {
        return messagesConfig;
    }
}
