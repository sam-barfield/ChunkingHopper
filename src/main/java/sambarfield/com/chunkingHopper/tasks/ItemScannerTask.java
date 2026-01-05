package sambarfield.com.chunkingHopper.tasks;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.integration.IntegrationManager;
import sambarfield.com.chunkingHopper.integration.collector.CollectorProvider;
import sambarfield.com.chunkingHopper.service.collector.CollectionEngine;
import sambarfield.com.chunkingHopper.service.collector.CollectorResult;

public class ItemScannerTask extends BukkitRunnable {
    private final ChunkingHopper plugin;
    private final CollectionEngine engine;

    public ItemScannerTask(ChunkingHopper plugin, CollectionEngine engine) {
        this.plugin = plugin;
        this.engine = engine;
    }

    @Override
    public void run() {
        // Loop through each world and scan for items.
        for (World world : Bukkit.getWorlds()) {
            for (Item item : world.getEntitiesByClass(Item.class)) {

                if (!item.isValid() || item.isDead()) continue;

                // We need to check the age of the item is longer than a second,
                // otherwise the scanner will fight with the item spawn listener.
                if (item.getTicksLived() < plugin.getConfigManager().getCollector().getScannerItemAgeDelayTicks())
                    continue;

                // Support for RoseStacker Stacked Items
                CollectorProvider provider = IntegrationManager.getCollectorProvider();

                int totalAmount = provider.getAmount(item);
                ItemStack toProcess = item.getItemStack().clone();
                toProcess.setAmount(totalAmount);

                CollectorResult result = engine.processItemStack(toProcess, item.getLocation());

                // Do nothing if the collector failed
                if (!result.success()) {
                    continue;
                }

                // Let the provider handle what to do with the remaining amount
                provider.update(item, result.remaining());
            }
        }
    }
}