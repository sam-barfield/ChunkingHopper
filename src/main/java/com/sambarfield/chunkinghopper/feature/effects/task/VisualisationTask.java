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

