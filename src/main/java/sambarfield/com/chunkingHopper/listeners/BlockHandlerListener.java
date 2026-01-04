package sambarfield.com.chunkingHopper.listeners;

import org.bukkit.block.TileState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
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
        int collectors = plugin.getCollectorIndex().getCollectorsInChunk(ChunkKey.from(event.getBlockPlaced().getChunk())).size();
        if (collectors >= plugin.getConfigManager().getCollector().getMaxCollectorsPerChunk()) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(plugin.getMessage("maxCollectorsPerChunk"));
            return;
        }

        int playerCollectors = plugin.getCollectorIndex().getByPlayer(event.getPlayer().getUniqueId()).size();
        int defaultLimit = plugin.getConfigManager().getCollector().getDefaultCollectorsLimit();
        int permissableLimit = Permissions.MAX_COLLECTORS.getLimit(event.getPlayer(), defaultLimit);

        if (playerCollectors >= permissableLimit) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(plugin.getMessage("maxCollectorsPerPlayer"));
            return;
        }

        UUID id = UUID.randomUUID();
        Collector collector = new Collector(id, event.getPlayer().getUniqueId(), event.getBlockPlaced().getLocation());

        int level = plugin.getItemManager().getCollectorItem().getLevel(itemUsed);
        collector.setLevel(level);

        // Save to db and register with our index
        plugin.getCollectorDao().save(collector);
        plugin.getCollectorIndex().register(collector);

        // Can use Block PDC for instant lookup
        if (event.getBlock().getState() instanceof TileState state) {
            plugin.getItemManager().getCollectorItem().updateStateWithUuid(state, collector);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (!(event.getBlock().getState() instanceof TileState state)) return;

        UUID id = plugin.getItemManager().getCollectorItem().getCollectorUuidFromState(state);
        if (id == null) return;

        Collector collector = plugin.getCollectorIndex().getById(id);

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
        plugin.getCollectorIndex().unregister(collector);
        plugin.getCollectorDao().delete(id);

        // Drop a collector not vanilla hopper
        event.setDropItems(false);
        event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), plugin.getItemManager().getCollectorItem().create(currentLevel));
    }
}
