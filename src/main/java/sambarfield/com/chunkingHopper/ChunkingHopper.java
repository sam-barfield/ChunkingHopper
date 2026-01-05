package sambarfield.com.chunkingHopper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;
import sambarfield.com.chunkingHopper.command.MainCommand;
import sambarfield.com.chunkingHopper.config.ConfigManager;
import sambarfield.com.chunkingHopper.data.DatabaseManager;
import sambarfield.com.chunkingHopper.data.dao.CollectorDao;
import sambarfield.com.chunkingHopper.gui.GuiManager;
import sambarfield.com.chunkingHopper.integration.hooks.SuperiorSkyblockHook;
import sambarfield.com.chunkingHopper.item.ItemManager;
import sambarfield.com.chunkingHopper.listeners.BlockHandlerListener;
import sambarfield.com.chunkingHopper.listeners.InteractionListener;
import sambarfield.com.chunkingHopper.listeners.ItemCollectionListener;
import sambarfield.com.chunkingHopper.listeners.WorldLoadListener;
import sambarfield.com.chunkingHopper.service.LinkerService;
import sambarfield.com.chunkingHopper.service.VisualisationService;
import sambarfield.com.chunkingHopper.service.collector.CollectionEngine;
import sambarfield.com.chunkingHopper.service.collector.CollectorIndex;
import sambarfield.com.chunkingHopper.tasks.TaskManager;

/*
 * TODO:
 *  - 15. filter hoppers
 *  - 9. preventing linking in worldguard areas, add custom flag to worldguard
 *  - 14. items thrown into a collectors chunk are not picked up by item scanner
 *  - 12. write a feature list in readme
 *  - 10. integration with shop plugin to see how much money the linked chest is making if its a sell chest
 *  - 11. support updating existing config and db if config values or db changes on update
 *  - 13. flesh out permissions yml
 *  - Store last known owner name in db with collector and ensure it is kept up to date with onJoin event, then replace usage in collector gui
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
    private SuperiorSkyblockHook superiorSkyblockHook;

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
        this.superiorSkyblockHook = new SuperiorSkyblockHook(this);

        if (this.dbManager.connect()) {
            this.dbManager.setupDatabase();
        } else {
            // Disable plugin if db connection fails
            Bukkit.getPluginManager().disablePlugin(this);
            this.getLogger().warning("Could not connect to database. Check connection credentials in config.yml.");
            return;
        }

        /*
            Load collectors from db

            Note: Worlds loaded by plugins are unlikely to be available yet, so
            there's a separate world load listener that'll also load collectors from
            the db.
         */
        for (World world : Bukkit.getWorlds()) {
            collectorDao.loadForWorld(world).forEach(collectorIndex::register);
        }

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
        pm.registerEvents(new WorldLoadListener(this), this);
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

    public SuperiorSkyblockHook getSuperiorSkyblockHook() {
        return superiorSkyblockHook;
    }
}
