package sambarfield.com.chunkingHopper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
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
import sambarfield.com.chunkingHopper.service.collector.SpatialIndex;
import sambarfield.com.chunkingHopper.tasks.ItemScannerTask;

/*
 * TODO:
 *  - soft fail if db connection fails and just stay disabled, cuz need to gen config for first time potentially.
 *  - Permission functionality works check
 *  - helper to update pdc state like PDCHelper.updateState
 *  - naming collectors
 *  - filter hoppers
 *  - skyblock integration for boundary checking and allowing island members to acccess collector
 *  - upgrade cost lore still present on max level
 *  - linked storage lore lists target coords twice
 *  - add a back button to item filter
 *  - white/black conrete for the filter toggle button, and colour of bottom row glass is white/black too
 *  - change linker stick to a hoe
 *  - configurable block range for linking chests to collectors
 *  - check worldguard compatibility, trying to place or break a collector and trying to link in a protected area should not be possible
 *  - items thrown into a collectors chunk are not picked up by item scanner
 *  - collection effect plays on both collectors in chunk even if only one of them picked up an item.
 *  - upgrades disabled > manage menu > open collector menu > layout is not symmetrical (but buttons listed are correct)
 */
public final class ChunkingHopper extends JavaPlugin {
    private DatabaseManager dbManager;
    private ConfigManager configManager;
    private CollectorDao collectorDao;
    private SpatialIndex spatialIndex;
    private CollectionEngine collectionEngine;
    private LinkerService linkerService;
    private VisualisationService visualizationService;
    private ItemManager itemManager;
    private GuiManager guiManager;
    private ItemScannerTask scannerTask;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.dbManager = new DatabaseManager(this);
        this.collectorDao = new CollectorDao(this);
        this.spatialIndex = new SpatialIndex();
        this.collectionEngine = new CollectionEngine(this, spatialIndex);
        this.linkerService = new LinkerService();
        this.visualizationService = new VisualisationService(this);
        this.itemManager = new ItemManager(this);
        this.guiManager = new GuiManager(this);

        // Load collectors from database
        collectorDao.loadAll().forEach(spatialIndex::register);
        this.getLogger().info("Loaded " + spatialIndex.getByIdIndexSize() + " collectors.");

        // Register events
        getServer().getPluginManager().registerEvents(new BlockHandlerListener(this), this);
        getServer().getPluginManager().registerEvents(new InteractionListener(this), this);
        getServer().getPluginManager().registerEvents(new ItemCollectionListener(this), this);

        // Register commands
        MainCommand.registerCommands(this);

        // Start item scanner
        startScanner();

        getLogger().info("Chunking Hopper enabled.");
    }

    @Override
    public void onDisable() {
        if (this.scannerTask != null) {
            this.scannerTask.cancel();
        }

        if (this.visualizationService != null) {
            this.visualizationService.shutdown();
        }

        if (this.dbManager != null) {
            this.dbManager.close();
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            // Close any open GUIs
            if (player.getOpenInventory().getTopInventory().getHolder() instanceof GuiManager) {
                player.closeInventory();
            }
        }

        getLogger().info("Chunking Hopper disabled.");
    }

    public void startScanner() {
        stopScanner(); // Just in case

        this.scannerTask = new ItemScannerTask(this, collectionEngine);
        this.scannerTask.runTaskTimer(this, 100L, this.getConfigManager().getCollector().getScannerIntervalTicks());
    }

    public void stopScanner() {
        if (this.scannerTask != null) {
            this.scannerTask.cancel();
            this.scannerTask = null;
        }
    }

    public void reloadPlugin() {
        stopScanner();
        this.dbManager.close();
        this.configManager.reload();
        this.dbManager.setupDatabase();
        startScanner();
        getLogger().info("ChunkingHopper reloaded!");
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

    public SpatialIndex getSpatialIndex() {
        return spatialIndex;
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
