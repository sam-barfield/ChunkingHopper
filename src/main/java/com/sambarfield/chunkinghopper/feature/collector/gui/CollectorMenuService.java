/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.gui;

import org.bukkit.entity.Player;
import com.sambarfield.chunkinghopper.core.ChunkingHopper;
import com.sambarfield.chunkinghopper.feature.collector.gui.menu.CollectorFilterMenu;
import com.sambarfield.chunkinghopper.feature.collector.gui.menu.CollectorMainMenu;
import com.sambarfield.chunkinghopper.feature.collector.gui.menu.CollectorManageMenu;
import com.sambarfield.chunkinghopper.feature.collector.item.CollectorItem;
import com.sambarfield.chunkinghopper.feature.collector.service.CollectorService;
import com.sambarfield.chunkinghopper.feature.effects.VisualisationService;
import com.sambarfield.chunkinghopper.feature.linking.item.LinkerItem;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;
import com.sambarfield.chunkinghopper.infra.gui.NavigationService;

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