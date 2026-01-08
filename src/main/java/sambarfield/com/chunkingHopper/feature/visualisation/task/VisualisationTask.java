package sambarfield.com.chunkingHopper.feature.visualisation.task;

import org.bukkit.scheduler.BukkitRunnable;
import sambarfield.com.chunkingHopper.feature.visualisation.VisualisationService;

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

