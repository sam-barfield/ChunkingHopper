package sambarfield.com.chunkingHopper.feature.collector.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorService;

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
