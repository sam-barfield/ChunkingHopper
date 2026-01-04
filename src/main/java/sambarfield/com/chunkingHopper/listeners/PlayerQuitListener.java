package sambarfield.com.chunkingHopper.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import sambarfield.com.chunkingHopper.ChunkingHopper;

public class PlayerQuitListener implements Listener {
    private final ChunkingHopper plugin;

    public PlayerQuitListener(ChunkingHopper plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getGuiManager().clearHistory(event.getPlayer());
    }
}
