package sambarfield.com.chunkingHopper.utils;

import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.block.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;

public class ChunkUtils {
    /*
        This method will safely fetch the inventory of a container at the given location,
        if the chunk is not loaded, it will safely load it and unload it afterwards.

        Returns null if it could not be loaded or no inventory is found.
     */
    public static Inventory loadContainerInventory(Location location, JavaPlugin plugin) {
        if (location == null || !location.isWorldLoaded()) return null;

        Chunk chunk = location.getChunk();
        boolean chunkUnloaded = !chunk.isLoaded();

        try {
            // Load chunk and tell server this plugin is using it.
            if (chunkUnloaded) {
                chunk.load();
                chunk.addPluginChunkTicket(plugin);
            }

            // Attempt to fetch the inventory
            if (location.getBlock().getState() instanceof Container container) {
                return container.getInventory();
            }

        } finally {
            // Unload the chunk if we loaded it
            if (chunkUnloaded) {
                chunk.removePluginChunkTicket(plugin);
            }
        }

        return null;
    }
}
