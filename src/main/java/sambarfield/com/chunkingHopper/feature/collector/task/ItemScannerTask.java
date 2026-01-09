package sambarfield.com.chunkingHopper.feature.collector.task;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import sambarfield.com.chunkingHopper.feature.collector.model.CollectorResult;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorService;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;
import sambarfield.com.chunkingHopper.infra.hooks.HookManager;

public class ItemScannerTask extends BukkitRunnable {
    private final CollectorService collectorService;
    private final HookManager hookManager;
    private final ConfigurationService configService;

    public ItemScannerTask(CollectorService collectorService, HookManager hookManager,
                           ConfigurationService configService) {
        this.collectorService = collectorService;
        this.hookManager = hookManager;
        this.configService = configService;
    }

    @Override
    public void run() {
        // TODO only loop through worlds we know have collectors
        // Loop through each world and scan for items
        for (World world : Bukkit.getWorlds()) {
            for (Item item : world.getEntitiesByClass(Item.class)) {

                if (!item.isValid() || item.isDead())
                    continue;

                // We need to check the age of the item is longer than a second,
                // otherwise the scanner will fight with the item spawn listener.
                if (item.getTicksLived() < configService.getConfig().collector().scanner().itemAgeDelayTicks())
                    continue;

                int totalAmount = hookManager.getStackHook().getAmount(item);
                ItemStack toProcess = item.getItemStack().clone();
                toProcess.setAmount(totalAmount);

                CollectorResult result = collectorService.processItemStack(toProcess, item.getLocation());

                // Do nothing if the collector failed
                if (!result.success())
                    continue;

                // Let the provider handle what to do with the remaining amount
                hookManager.getStackHook().update(item, result.remaining());
            }
        }
    }
}
