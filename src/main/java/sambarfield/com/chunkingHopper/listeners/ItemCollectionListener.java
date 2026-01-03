package sambarfield.com.chunkingHopper.listeners;

import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.inventory.ItemStack;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.integration.IntegrationManager;
import sambarfield.com.chunkingHopper.integration.collector.CollectorProvider;
import sambarfield.com.chunkingHopper.service.collector.CollectionEngine;
import sambarfield.com.chunkingHopper.service.collector.CollectorResult;

import java.util.Iterator;

public class ItemCollectionListener implements Listener {
    private final ChunkingHopper plugin;
    private final CollectionEngine engine;

    public ItemCollectionListener(ChunkingHopper plugin) {
        this.plugin = plugin;
        this.engine = plugin.getCollectionEngine();
    }

    // Handle item spawns from block breaks, player drops and dispensers/droppers.
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        Item item = event.getEntity();

        // Support for RoseStacker Stacked Items
        CollectorProvider provider = IntegrationManager.getCollectorProvider();

        int totalAmount = provider.getAmount(item);
        ItemStack toProcess = item.getItemStack().clone();
        toProcess.setAmount(totalAmount);

        CollectorResult result = engine.processItemStack(toProcess, item.getLocation());

        // Do nothing if the collector failed
        if (!result.success()) {
            return;
        }

        if (result.remaining() <= 0) {
            // Prevent item spawning if fully collected
            event.setCancelled(true);
        }

        // If it's a partial collection, let the provider decide how to handle it
        provider.update(item, result.remaining());
    }

    // Handle mob drops before they become entities.
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMobDeath(EntityDeathEvent event) {
        if (event.getDrops().isEmpty()) return;

        Location deathLoc = event.getEntity().getLocation();
        Iterator<ItemStack> it = event.getDrops().iterator();

        while (it.hasNext()) {
            ItemStack stack = it.next();

            CollectorResult result = engine.processItemStack(stack, deathLoc);

            // Do nothing if the collector failed
            if (!result.success()) {
                return;
            }

            // Remove from ground drops
            if (result.remaining() <= 0) {
                it.remove();
                return;
            }

            // Partial collection, so update stack size
            stack.setAmount(result.remaining());
        }
    }
}
