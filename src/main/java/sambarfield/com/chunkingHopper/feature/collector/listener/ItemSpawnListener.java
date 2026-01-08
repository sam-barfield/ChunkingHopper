package sambarfield.com.chunkingHopper.feature.collector.listener;

import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.inventory.ItemStack;
import sambarfield.com.chunkingHopper.feature.collector.model.CollectorResult;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorService;
import sambarfield.com.chunkingHopper.infra.hooks.HookManager;

import java.util.Iterator;

public class ItemSpawnListener implements Listener {
    private final CollectorService collectorService;
    private final HookManager hookManager;

    public ItemSpawnListener(CollectorService collectorService, HookManager hookManager) {
        this.collectorService = collectorService;
        this.hookManager = hookManager;
    }

    // TODO is ignore cancelled necessary?
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        Item item = event.getEntity();

        int totalAmount = hookManager.getStackHook().getAmount(item);
        ItemStack toProcess = item.getItemStack().clone();
        toProcess.setAmount(totalAmount);

        CollectorResult result = collectorService.processItemStack(toProcess, item.getLocation());

        // Do nothing if the collector failed
        if (!result.success()) {
            return;
        }

        // Prevent item spawning if fully collected
        if (result.remaining() <= 0) {
            event.setCancelled(true);
        }

        // If it's a partial collection or full, update/remove using a stack hook
        hookManager.getStackHook().update(item, result.remaining());
    }

    // TODO is ignore cancelled necessary?
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMobDeath(EntityDeathEvent event) {
        if (event.getDrops().isEmpty()) {
            return;
        }

        Location deathLoc = event.getEntity().getLocation();
        Iterator<ItemStack> it = event.getDrops().iterator();

        while (it.hasNext()) {
            ItemStack stack = it.next();

            CollectorResult result = collectorService.processItemStack(stack, deathLoc);

            // Do nothing if the collector failed
            if (!result.success()) {
                continue;
            }

            // Remove from ground drops
            if (result.remaining() <= 0) {
                it.remove();
                // Move to the next item
                continue;
            }

            // Partial collection, so update stack size
            stack.setAmount(result.remaining());
        }
    }
}
