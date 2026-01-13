package sambarfield.com.chunkingHopper.core;

import dev.triumphteam.gui.guis.BaseGui;
import dev.triumphteam.gui.guis.GuiListener;
import dev.triumphteam.gui.guis.InteractionModifierListener;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.PluginManager;
import sambarfield.com.chunkingHopper.feature.admin.command.MainCommand;
import sambarfield.com.chunkingHopper.feature.collector.gui.CollectorMenuService;
import sambarfield.com.chunkingHopper.feature.collector.item.CollectorItem;
import sambarfield.com.chunkingHopper.feature.collector.listener.InteractionListener;
import sambarfield.com.chunkingHopper.feature.collector.persistence.CollectorRepository;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectionEngine;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorIndex;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorService;
import sambarfield.com.chunkingHopper.feature.effects.VisualisationService;
import sambarfield.com.chunkingHopper.feature.linking.item.LinkerItem;
import sambarfield.com.chunkingHopper.feature.linking.service.LinkerService;
import sambarfield.com.chunkingHopper.feature.trust.TrustService;
import sambarfield.com.chunkingHopper.feature.trust.persistence.TrustRepository;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;
import sambarfield.com.chunkingHopper.infra.database.DatabaseConnection;
import sambarfield.com.chunkingHopper.infra.gui.NavigationService;
import sambarfield.com.chunkingHopper.infra.hooks.HookManager;

// Handles startup and dependency injection
public class Bootstrap {

    private final ChunkingHopper plugin;
    private boolean isFirstLoad = true;

    private ConfigurationService configService;
    private DatabaseConnection database;
    private CollectorItem collectorItemFactory;
    private LinkerItem linkerItemFactory;
    private VisualisationService visualisationService;
    private CollectorService collectorService;
    private CollectorMenuService collectorMenuService;
    private TrustService trustService;

    public Bootstrap(ChunkingHopper plugin) {
        this.plugin = plugin;
    }

    public static void handleOnLoad() {
        HookManager.handleOnLoadHooks();
    }

    public void initialize() {
        // Infra
        this.configService = new ConfigurationService(plugin);
        database = new DatabaseConnection(plugin, configService, plugin.getLogger());

        // Attempt database connection
        if (!database.connect()) {
            plugin.getLogger().severe("Disabling due to database connection failure.");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }

        startSystems();

        plugin.getLogger().info("Chunking Hopper initialized.");

    }

    private void startSystems() {
        HookManager hookManager = new HookManager(plugin);
        this.collectorItemFactory = new CollectorItem(plugin, configService);
        this.linkerItemFactory = new LinkerItem(plugin, configService);


        // Persistence
        CollectorRepository collectorRepository = new CollectorRepository(database, plugin.getLogger());
        collectorRepository.initTables();
        collectorRepository.runMigrations();

        TrustRepository trustRepository = new TrustRepository(database, plugin.getLogger());
        trustRepository.initTables();

        // Service
        visualisationService = new VisualisationService(plugin, configService);
        trustService = new TrustService(trustRepository);
        CollectorIndex collectorIndex = new CollectorIndex();
        CollectionEngine collectionEngine = new CollectionEngine(collectorIndex, collectorItemFactory, linkerItemFactory);
        collectorService = new CollectorService(configService, collectorRepository, hookManager, collectorIndex, collectionEngine, plugin, collectorItemFactory, trustService);
        LinkerService linkerService = new LinkerService(hookManager, configService, collectorItemFactory, collectorService, linkerItemFactory, plugin);

        trustService.loadTrust();
        collectorService.loadInitialWorlds();

        // Presentation
        NavigationService navigationService = new NavigationService();
        collectorMenuService = new CollectorMenuService(navigationService, configService, collectorService, visualisationService, collectorItemFactory, linkerItemFactory, plugin);

        registerListeners();
        registerCommands();

        visualisationService.startTask();
        collectorService.startTask();
    }

    public void shutdown() {
        if (visualisationService != null) visualisationService.stopTask();
        if (collectorService != null) collectorService.stopTask();

        closeAllMenus();

        // Unregister listeners
        HandlerList.unregisterAll(plugin);

        if (database != null) database.close();

        plugin.getLogger().info("ChunkingHopper disabled.");
    }

    public void reload() {
        shutdown();

        if (visualisationService != null) visualisationService.clearAll();
        configService.reload();

        // Attempt database connection
        if (!database.connect()) {
            plugin.getLogger().severe("Disabling due to database connection failure.");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }

        startSystems();

        plugin.getLogger().info("ChunkingHopper reloaded!");
    }

    // To ensure commands are up to date after a reload, we pass in suppliers
    private void registerCommands() {
        if (isFirstLoad) {
            MainCommand.registerCommands(
                    plugin,
                    () -> configService,
                    () -> collectorItemFactory,
                    () -> linkerItemFactory,
                    this::reload,
                    () -> collectorMenuService,
                    () -> trustService,
                    () -> collectorService
            );
            isFirstLoad = false;
        }
    }

    // Register listeners - any that aren't registered by their own service
    private void registerListeners() {
        PluginManager pm = plugin.getServer().getPluginManager();

        pm.registerEvents(new InteractionListener(collectorService, configService, collectorItemFactory, collectorMenuService), plugin);

        // Re-register TriumphGuis listeners
        if (!isFirstLoad) {
            pm.registerEvents(new GuiListener(), plugin);
            pm.registerEvents(new InteractionModifierListener(), plugin);
        }

    }

    // Close all open menus
    private void closeAllMenus() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            // Check if the inventory is TriumphGUI
            if (player.getOpenInventory().getTopInventory().getHolder() instanceof BaseGui) {
                player.closeInventory();
            }
        }
    }
}