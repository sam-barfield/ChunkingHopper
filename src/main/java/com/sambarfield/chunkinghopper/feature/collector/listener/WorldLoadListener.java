/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;
import com.sambarfield.chunkinghopper.feature.collector.service.CollectorService;

public class WorldLoadListener implements Listener {
    private final CollectorService collectorService;

    public WorldLoadListener(CollectorService collectorService) {
        this.collectorService = collectorService;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onLoad(WorldLoadEvent event) {
        collectorService.loadWorld(event.getWorld());
    }
}
