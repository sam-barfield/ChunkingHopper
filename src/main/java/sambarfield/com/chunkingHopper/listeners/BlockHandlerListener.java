package sambarfield.com.chunkingHopper.listeners;

import org.bukkit.block.TileState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.config.constants.Permissions;
import sambarfield.com.chunkingHopper.model.ChunkKey;
import sambarfield.com.chunkingHopper.model.Collector;

import java.util.UUID;

public class BlockHandlerListener implements Listener {
    private final ChunkingHopper plugin;

    public BlockHandlerListener(ChunkingHopper plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        ItemStack itemUsed = event.getItemInHand();
        if (!plugin.getItemManager().getCollectorItem().isInstance(event.getItemInHand())) return;

        // Check the number of collectors in that chunk
        int collectors = plugin.getSpatialIndex().getCollectorsInChunk(ChunkKey.from(event.getBlockPlaced().getChunk())).size();
        if (collectors >= plugin.getConfigManager().getCollector().getMaxCollectorsPerChunk()) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(plugin.getMessage("maxCollectorsPerChunk"));
            return;
        }

        UUID id = UUID.randomUUID();
        Collector collector = new Collector(id, event.getPlayer().getUniqueId(), event.getBlockPlaced().getLocation());

        int level = plugin.getItemManager().getCollectorItem().getLevel(itemUsed);
        collector.setLevel(level);

        // Save to db and register with our index
        plugin.getCollectorDao().save(collector);
        plugin.getSpatialIndex().register(collector);

        // Can use Block PDC for instant lookup
        if (event.getBlock().getState() instanceof TileState state) {
            state.getPersistentDataContainer().set(plugin.getItemManager().getCollectorItem().getCollectorUuidKey(),
                    PersistentDataType.STRING, id.toString());
            state.update();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (!(event.getBlock().getState() instanceof TileState state)) return;

        String idStr = state.getPersistentDataContainer().get(plugin.getItemManager().getCollectorItem().getCollectorUuidKey(),
                PersistentDataType.STRING);
        if (idStr == null) return;

        UUID id = UUID.fromString(idStr);
        Collector collector = plugin.getSpatialIndex().getById(id);

        if (collector == null) {
            plugin.getLogger().warning("Collector block broken at " + event.getBlock().getLocation() + " but no data was found in the database!");
            return;
        }

        // Verify ownership
        if (!collector.getOwner().equals(event.getPlayer().getUniqueId()) && !Permissions.MANAGE.has(event.getPlayer())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(plugin.getMessage("invalidOwner"));
            return;
        }

        int currentLevel = collector.getLevel();

        // Remove from index and db
        plugin.getSpatialIndex().unregister(collector);
        plugin.getCollectorDao().delete(id);

        // Drop a collector not vanilla hopper
        event.setDropItems(false);
        event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), plugin.getItemManager().getCollectorItem().create(currentLevel));
    }
}
