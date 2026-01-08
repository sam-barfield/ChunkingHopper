package sambarfield.com.chunkingHopper.feature.collector.gui;

import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.feature.collector.gui.menu.CollectorFilterMenu;
import sambarfield.com.chunkingHopper.feature.collector.gui.menu.CollectorMainMenu;
import sambarfield.com.chunkingHopper.feature.collector.gui.menu.CollectorManageMenu;
import sambarfield.com.chunkingHopper.feature.collector.item.CollectorItem;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorService;
import sambarfield.com.chunkingHopper.feature.linking.item.LinkerItem;
import sambarfield.com.chunkingHopper.feature.visualisation.VisualisationService;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;
import sambarfield.com.chunkingHopper.infra.gui.NavigationService;

public class CollectorMenuService {
    private final NavigationService nav;
    private final ConfigurationService config;
    private final CollectorService collectorService;
    private final VisualisationService visualService;
    private final CollectorItem collectorItemFactory;
    private final LinkerItem linkerItemFactory;
    private final ChunkingHopper plugin;

    public CollectorMenuService(NavigationService nav, ConfigurationService config,
                                CollectorService collectorService, VisualisationService visualService,
                                CollectorItem collectorItemFactory, LinkerItem linkerItemFactory, ChunkingHopper plugin) {
        this.nav = nav;
        this.config = config;
        this.collectorService = collectorService;
        this.visualService = visualService;
        this.collectorItemFactory = collectorItemFactory;
        this.linkerItemFactory = linkerItemFactory;
        this.plugin = plugin;
    }

    public void openMainMenu(CollectorMenuContext ctx) {
        nav.navigateTo(ctx.viewer(), () -> new CollectorMainMenu(config, collectorService, visualService, this, linkerItemFactory, plugin).open(ctx), false);
    }

    public void openFilterMenu(CollectorMenuContext ctx) {
        nav.navigateTo(ctx.viewer(), () -> new CollectorFilterMenu(config, collectorService, this, collectorItemFactory, linkerItemFactory).open(ctx), false);
    }

    public void openManageMenu(CollectorMenuContext ctx) {
        nav.navigateTo(ctx.viewer(), () -> new CollectorManageMenu(config, collectorService, this).open(ctx), false);
    }

    public void back(Player player) {
        nav.goBack(player);
    }
}