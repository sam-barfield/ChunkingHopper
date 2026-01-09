package sambarfield.com.chunkingHopper.feature.linking.service;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.core.model.Result;
import sambarfield.com.chunkingHopper.feature.collector.item.CollectorItem;
import sambarfield.com.chunkingHopper.feature.collector.model.Collector;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorService;
import sambarfield.com.chunkingHopper.feature.linking.item.LinkerItem;
import sambarfield.com.chunkingHopper.feature.linking.listener.LinkingListener;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;
import sambarfield.com.chunkingHopper.infra.hooks.HookManager;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class LinkerService {

    private final HookManager hookManager;
    private final ConfigurationService configService;
    private final Map<UUID, Collector> linkingSessions = new ConcurrentHashMap<>();

    public LinkerService(HookManager hookManager, ConfigurationService configService, CollectorItem collectorItem,
                         CollectorService collectorService, LinkerItem linkerItem, ChunkingHopper plugin) {
        this.hookManager = hookManager;
        this.configService = configService;

        // Register linking interaction listener
        plugin.getServer().getPluginManager().registerEvents(
                new LinkingListener(
                    collectorService, this, configService, collectorItem, linkerItem),
                    plugin
        );
    }

    public void startLinking(Player player, Collector collector) {
        linkingSessions.put(player.getUniqueId(), collector);
        player.sendMessage(configService.getMessages().linking().connecting().collectorSelected());
    }

    public Collector getLinkingSession(Player player) {
        return linkingSessions.get(player.getUniqueId());
    }

    public boolean validateLink(Player player, Location storageLoc) {
        Collector collector = getLinkingSession(player);
        if (collector == null)
            return false;

        Location collectorLoc = collector.getLocation();

        // Check if both locations are in the same region
        Result regionResult = hookManager.getProtectionHook().isSameRegion(collectorLoc, storageLoc);
        if (!regionResult.allowed()) {
            player.sendMessage(regionResult.reason());
            return false;
        }

        // Also check if the player has access to the storage location
        Result result = hookManager.getProtectionHook().canAccess(player, storageLoc);
        if (!result.allowed()) {
            player.sendMessage(result.reason());
            return false;
        }

        // Check distance from collector
        int distance = (int) collectorLoc.distance(storageLoc);
        int maxDist = configService.getConfig().linking().limits().maxStorageLinkDistance();
        if (distance > maxDist) {
            player.sendMessage(configService.parse(configService.getMessages().linking().connecting().invalidDistance(),
                    Placeholder.unparsed("distance", String.valueOf(distance)),
                    Placeholder.unparsed("max_distance", String.valueOf(maxDist))));
            return false;
        }

        return true;
    }

    public void endLinking(Player player) {
        linkingSessions.remove(player.getUniqueId());
    }

    public boolean isAllowedContainer(Block block) {
        Material t = block.getType();
        return t == Material.CHEST ||
                t == Material.TRAPPED_CHEST ||
                t == Material.BARREL ||
                t == Material.DISPENSER ||
                t == Material.DROPPER ||
                Tag.SHULKER_BOXES.isTagged(t);
    }

}
