package sambarfield.com.chunkingHopper.core;

import org.bukkit.event.HandlerList;
import org.bukkit.plugin.PluginManager;
import sambarfield.com.chunkingHopper.feature.admin.command.MainCommand;
import sambarfield.com.chunkingHopper.feature.collector.item.CollectorItem;
import sambarfield.com.chunkingHopper.feature.collector.listener.BlockListener;
import sambarfield.com.chunkingHopper.feature.collector.listener.InteractionListener;
import sambarfield.com.chunkingHopper.feature.collector.listener.ItemSpawnListener;
import sambarfield.com.chunkingHopper.feature.collector.listener.WorldLoadListener;
import sambarfield.com.chunkingHopper.feature.collector.gui.CollectorMenuService;
import sambarfield.com.chunkingHopper.feature.collector.persistence.CollectorRepository;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectionEngine;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorIndex;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorService;
import sambarfield.com.chunkingHopper.feature.linking.item.LinkerItem;
import sambarfield.com.chunkingHopper.feature.linking.listener.LinkingListener;
import sambarfield.com.chunkingHopper.feature.linking.service.LinkerService;
import sambarfield.com.chunkingHopper.feature.visualisation.VisualisationService;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;
import sambarfield.com.chunkingHopper.infra.database.DatabaseConnection;
import sambarfield.com.chunkingHopper.infra.gui.NavigationService;
import sambarfield.com.chunkingHopper.infra.hooks.HookManager;

// TODO reloaded config messages are not reflected, ask ai if the whole getMessage thing can be shortened
// TODO check if playerpoints is worth extracting out into hooks

// Handles startup and dependency injection
public class Bootstrap {

    private final ChunkingHopper plugin;
    private boolean isFirstLoad = true;

    private ConfigurationService configService;
    private DatabaseConnection database;
    private HookManager hookManager;
    private CollectorItem collectorItemFactory;
    private LinkerItem linkerItemFactory;
    private VisualisationService visualisationService;
    private CollectorService collectorService;
    private LinkerService linkerService;
    private CollectorMenuService collectorMenuService;

    public Bootstrap(ChunkingHopper plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        // Infra
        this.configService = new ConfigurationService(plugin);
        database = new DatabaseConnection(plugin, configService);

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
        this.hookManager = new HookManager(plugin);
        this.collectorItemFactory = new CollectorItem(plugin, configService);
        this.linkerItemFactory = new LinkerItem(plugin, configService);


        // Persistence
        CollectorRepository collectorRepository = new CollectorRepository(database, plugin.getLogger());
        collectorRepository.initTables();

        // Service
        visualisationService = new VisualisationService(plugin, configService);
        CollectorIndex collectorIndex = new CollectorIndex();
        CollectionEngine collectionEngine = new CollectionEngine(collectorIndex, collectorItemFactory, linkerItemFactory, visualisationService);
        collectorService = new CollectorService(configService, collectorRepository, hookManager, collectorIndex, collectionEngine, plugin, collectorItemFactory);
        linkerService = new LinkerService(hookManager, configService);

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
                    () -> collectorService,
                    () -> configService,
                    () -> collectorItemFactory,
                    () -> linkerItemFactory,
                    this::reload,
                    () -> collectorMenuService
            );
            isFirstLoad = false;
        }
    }

    // TODO look into allowing services to self register listeners, but we must they sure they are started again after reload
    private void registerListeners() {
        PluginManager pm = plugin.getServer().getPluginManager();

        pm.registerEvents(new BlockListener(collectorService, configService, collectorItemFactory), plugin);
        pm.registerEvents(new InteractionListener(collectorService, configService, collectorItemFactory, collectorMenuService), plugin);
        pm.registerEvents(new ItemSpawnListener(collectorService, hookManager), plugin);
        pm.registerEvents(new WorldLoadListener(collectorService), plugin);
        pm.registerEvents(new LinkingListener(collectorService, linkerService, configService, collectorItemFactory, linkerItemFactory), plugin);
    }
}