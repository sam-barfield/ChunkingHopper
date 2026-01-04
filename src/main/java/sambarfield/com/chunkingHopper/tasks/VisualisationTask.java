package sambarfield.com.chunkingHopper.tasks;

import org.bukkit.scheduler.BukkitRunnable;
import sambarfield.com.chunkingHopper.service.VisualisationService;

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
