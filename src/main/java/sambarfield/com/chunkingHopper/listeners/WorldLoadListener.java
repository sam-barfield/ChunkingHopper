package sambarfield.com.chunkingHopper.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;
import sambarfield.com.chunkingHopper.ChunkingHopper;

public class WorldLoadListener implements Listener {
    private final ChunkingHopper plugin;

    public WorldLoadListener(ChunkingHopper plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onWorldLoad(WorldLoadEvent event) {
        plugin.getCollectorDao().loadForWorld(event.getWorld()).forEach(plugin.getCollectorIndex()::register);
    }
}
