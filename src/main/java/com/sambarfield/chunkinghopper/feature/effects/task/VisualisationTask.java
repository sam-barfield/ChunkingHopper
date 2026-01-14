/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.effects.task;

import org.bukkit.scheduler.BukkitRunnable;
import com.sambarfield.chunkinghopper.feature.effects.VisualisationService;

public class VisualisationTask extends BukkitRunnable {
    private final VisualisationService visualisationService;

    public VisualisationTask(VisualisationService visualisationService) {
        this.visualisationService = visualisationService;
    }

    @Override
    public void run() {
        visualisationService.tick();
    }
}

