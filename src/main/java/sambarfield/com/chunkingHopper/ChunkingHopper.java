package sambarfield.com.chunkingHopper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import sambarfield.com.chunkingHopper.command.MainCommand;
import sambarfield.com.chunkingHopper.config.ConfigManager;
import sambarfield.com.chunkingHopper.data.DatabaseManager;
import sambarfield.com.chunkingHopper.data.dao.CollectorDao;
import sambarfield.com.chunkingHopper.gui.GuiManager;
import sambarfield.com.chunkingHopper.item.ItemManager;
import sambarfield.com.chunkingHopper.listeners.BlockHandlerListener;
import sambarfield.com.chunkingHopper.listeners.InteractionListener;
import sambarfield.com.chunkingHopper.listeners.ItemCollectionListener;
import sambarfield.com.chunkingHopper.service.LinkerService;
import sambarfield.com.chunkingHopper.service.VisualisationService;
import sambarfield.com.chunkingHopper.service.collector.CollectionEngine;
import sambarfield.com.chunkingHopper.service.collector.CollectorIndex;
import sambarfield.com.chunkingHopper.tasks.TaskManager;

/*
 * TODO:
 *  - Permission functionality works check
 *  - filter hoppers
 *  - skyblock integration for boundary checking and allowing island members to acccess collector
 *  - change linker stick to a hoe
 *  - configurable block range for linking chests to collectors
 *  - check worldguard compatibility, trying to place or break a collector and trying to link in a protected area should not be possible
 *  - items thrown into a collectors chunk are not picked up by item scanner
 *  - add max collectors per player config option and check
 *  - imrpove particle effect of boundaryvisual
 *  - write a feature list in readme
 *  - integration with shop plugin to see how much money the linked chest is making if its a sell chest
 *  - carry out performance profiling
 *  - support updating existing config and db if config values or db changes on update
 *
 */
public final class ChunkingHopper extends JavaPlugin {
    private DatabaseManager dbManager;
    private ConfigManager configManager;
    private CollectorDao collectorDao;
    private CollectorIndex collectorIndex;
    private CollectionEngine collectionEngine;
    private LinkerService linkerService;
    private VisualisationService visualizationService;
    private ItemManager itemManager;
    private GuiManager guiManager;
    private TaskManager taskManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.dbManager = new DatabaseManager(this);
        this.collectorDao = new CollectorDao(this);
        this.collectorIndex = new CollectorIndex();
        this.collectionEngine = new CollectionEngine(this);
        this.linkerService = new LinkerService(this);
        this.visualizationService = new VisualisationService(this);
        this.itemManager = new ItemManager(this);
        this.guiManager = new GuiManager(this);
        this.taskManager = new TaskManager(this);

        if (this.dbManager.connect()) {
            this.dbManager.setupDatabase();
        } else {
            // Disable plugin if db connection fails
            Bukkit.getPluginManager().disablePlugin(this);
            this.getLogger().warning("Could not connect to database. Check connection credentials in config.yml.");
            return;
        }

        // Load collectors from database
        collectorDao.loadAll().forEach(collectorIndex::register);
        this.getLogger().info("Loaded " + collectorIndex.getByIdIndexSize() + " collectors.");

        // Register events
        registerListeners();

        // Register commands
        MainCommand.registerCommands(this);

        // Start item scanner
        taskManager.startAll();

        getLogger().info("Chunking Hopper enabled.");
    }

    @Override
    public void onDisable() {
        if (this.taskManager != null) {
            taskManager.stopAll();
        }

        if (this.dbManager != null) {
            this.dbManager.close();
        }

        getLogger().info("Chunking Hopper disabled.");
    }

    public void reloadPlugin() {
        this.taskManager.stopAll();
        this.dbManager.close();
        this.visualizationService.clearAll();

        this.configManager.reload();
        this.dbManager.connect();
        taskManager.startAll();

        getLogger().info("ChunkingHopper reloaded!");
    }

    private void registerListeners() {
        var pm = getServer().getPluginManager();
        pm.registerEvents(new BlockHandlerListener(this), this);
        pm.registerEvents(new InteractionListener(this), this);
        pm.registerEvents(new ItemCollectionListener(this), this);
    }

    // Get message helper
    public Component getMessage(String key) {
        return configManager.getMessages().getComponent(key);
    }

    public Component getMessage(String key, TagResolver... placeholders) {
        return configManager.getMessages().getComponent(key, placeholders);
    }

    public CollectorDao getCollectorDao() {
        return collectorDao;
    }

    public CollectorIndex getCollectorIndex() {
        return collectorIndex;
    }

    public ItemManager getItemManager() {
        return itemManager;
    }

    public GuiManager getGuiManager() {
        return guiManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public DatabaseManager getDbManager() {
        return dbManager;
    }

    public VisualisationService getVisualizationService() {
        return visualizationService;
    }

    public LinkerService getLinkService() {
        return linkerService;
    }

    public CollectionEngine getCollectionEngine() {
        return collectionEngine;
    }
}
