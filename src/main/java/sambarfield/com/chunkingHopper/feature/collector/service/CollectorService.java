package sambarfield.com.chunkingHopper.feature.collector.service;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.black_ixx.playerpoints.PlayerPoints;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.core.constant.Permissions;
import sambarfield.com.chunkingHopper.core.model.AccessResult;
import sambarfield.com.chunkingHopper.feature.collector.item.CollectorItem;
import sambarfield.com.chunkingHopper.feature.collector.gui.CollectorMenuContext;
import sambarfield.com.chunkingHopper.feature.collector.model.Collector;
import sambarfield.com.chunkingHopper.feature.collector.model.CollectorResult;
import sambarfield.com.chunkingHopper.feature.collector.persistence.CollectorRepository;
import sambarfield.com.chunkingHopper.feature.collector.task.ItemScannerTask;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;
import sambarfield.com.chunkingHopper.infra.config.model.MessageSettings;
import sambarfield.com.chunkingHopper.infra.hooks.HookManager;

public class CollectorService {

    private final ConfigurationService configService;
    private final CollectorRepository repository;
    private final HookManager hookManager;
    private final CollectorIndex index;
    private final CollectionEngine collectionEngine;
    private final ChunkingHopper plugin;
    private final CollectorItem collectorItem;

    private BukkitTask activeTask;

    public CollectorService(ConfigurationService configService, CollectorRepository repository, HookManager hookManager,
                            CollectorIndex index, CollectionEngine collectionEngine, ChunkingHopper plugin, CollectorItem collectorItem) {
        this.configService = configService;
        this.repository = repository;
        this.hookManager = hookManager;
        this.collectionEngine = collectionEngine;
        this.plugin = plugin;
        this.index = index;
        this.collectorItem = collectorItem;
    }

    public void startTask() {
        stopTask();

        long interval = configService.getConfig().collector().scannerIntervalTicks();
        long startDelayTicks = 100L;

        this.activeTask = new ItemScannerTask(this, hookManager, configService).runTaskTimer(plugin, startDelayTicks, interval);
        plugin.getLogger().info("Started Item Scanner Task [" + interval + " ticks]");
    }

    public void stopTask() {
        if (activeTask != null) {
            activeTask.cancel();
            activeTask = null;
            plugin.getLogger().info("Item Scanner Task stopped.");
        }
    }

    public AccessResult canAccess(Player player, Collector collector) {
        // If the player is an admin - allow access
        if (Permissions.MANAGER_OTHERS.has(player)) {
            return AccessResult.allow();
        }

        // Don't allow if a protection hook denies access
        AccessResult protection = hookManager.getProtectionHook().canAccess(player, collector.getLocation());
        if (!protection.allowed()) {
            return protection;
        }

        // If the player owns the collector - allow access
        if (collector.getOwner().equals(player.getUniqueId())) {
            return AccessResult.allow();
        }

        // SuperiorSkyblock2 - If access is granted by the island owner - allow access
        // If the protection hook is specific (handles object level privileges like access rather than build/destroy),
        // then we can assume permission is granted.
        if (hookManager.getProtectionHook().isSpecificAt(collector.getLocation())) {
            return AccessResult.allow();
        }

        return AccessResult.denied(configService.getConfig().messages().get("no-owner-msg")); //TODO use key
    }

    public CollectorIndex getIndex() {
        return index;
    }

    public void updateCollector(Collector collector) {
        index.updateCollector(collector);
        repository.save(collector); //TODO validate db saves when it should
    }

    public void registerCollector(Collector collector) {
        index.register(collector);
        repository.save(collector);
    }

    public void deleteCollector(Collector collector) {
        index.unregister(collector);
        repository.delete(collector.getId());
    }

    public void loadInitialWorlds() {
        for (World world : Bukkit.getWorlds()) {
            repository.loadForWorld(world).forEach(index::register);
        }
    }

    public void loadWorld(World world) {
        repository.loadForWorld(world).forEach(index::register);
    }

    public CollectorResult processItemStack(ItemStack stack, Location loc) {
        return collectionEngine.processItemStack(stack, loc);
    }

    // TODO use keys
    public boolean handleUpgrade(CollectorMenuContext ctx, boolean isMax, int cost) {
        if (isMax) return false;

        MessageSettings messages = configService.getConfig().messages();

        if (!Bukkit.getPluginManager().isPluginEnabled("PlayerPoints")) {
            ctx.viewer().sendMessage(messages.get("upgradesUnavailablePP"));
            return false;
        }

        if (!configService.getConfig().collector().allowUpgrades()) {
            ctx.viewer().sendMessage(messages.get("upgradesUnavailableConfig"));
            return false;
        }

        boolean success = PlayerPoints.getInstance().getAPI().take(ctx.viewer().getUniqueId(), cost);
        if (!success) {
            ctx.viewer().sendMessage(messages.get("upgradeNotEnoughCredits"));
            return false;
        }

        // Upgrade in memory and in the world
        ctx.collector().setLevel(2);
        collectorItem.updateStateWithLevel(ctx.collector(), 2);
        updateCollector(ctx.collector());

        ctx.viewer().sendMessage(messages.get("upgradeSuccess", Placeholder.unparsed("range", "3x3 Chunks")));
        return true;
    }

    public void addToFilter(Collector collector, ItemStack item) {
        collector.getFilter().getItems().add(item);
        updateCollector(collector);
    }

    public void removeFromFilter(Collector collector, ItemStack item) {
        collector.getFilter().getItems().remove(item);
        updateCollector(collector);
    }
}