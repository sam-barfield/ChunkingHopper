package sambarfield.com.chunkingHopper.feature.linking.service;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.core.model.AccessResult;
import sambarfield.com.chunkingHopper.feature.collector.model.Collector;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;
import sambarfield.com.chunkingHopper.infra.config.model.MessageSettings;
import sambarfield.com.chunkingHopper.infra.hooks.HookManager;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class LinkerService {

    private final HookManager hookManager;
    private final ConfigurationService configService;
    private final Map<UUID, Collector> linkingSessions = new ConcurrentHashMap<>();

    public LinkerService(HookManager hookManager, ConfigurationService configService) {
        this.hookManager = hookManager;
        this.configService = configService;
    }

    public void startLinking(Player player, Collector collector) {
        linkingSessions.put(player.getUniqueId(), collector);
        player.sendMessage(configService.getConfig().messages().get("linkerToCollector")); //TODO use key
    }

    public Collector getLinkingSession(Player player) {
        return linkingSessions.get(player.getUniqueId());
    }

    public boolean validateLink(Player player, Location storageLoc) {
        MessageSettings messages = configService.getConfig().messages();

        Collector collector = getLinkingSession(player);
        if (collector == null)
            return false;

        Location collectorLoc = collector.getLocation();

        // Check if both locations are in the same region/island
        if (!hookManager.getProtectionHook().isSameRegion(collectorLoc, storageLoc)) {
            player.sendMessage(messages.get("linkInvalidIsland")); // TODO use key (also change message to more generic like cannot link between regions
            return false;
        }

        // Also check if the player has access to the storage location
        AccessResult accessResult = hookManager.getProtectionHook().canAccess(player, storageLoc);
        if (!accessResult.allowed()) {
            player.sendMessage(accessResult.reason());
            return false;
        }

        // Check the same world
        if (!collectorLoc.getWorld().equals(storageLoc.getWorld())) {
            player.sendMessage(messages.get("linkInvalidWorld")); //TODO use key
            return false;
        }

        // Check distance from collector
        int distance = (int) collectorLoc.distance(storageLoc);
        int maxDist = configService.getConfig().collector().maxStorageLinkDistance();
        if (distance > maxDist) {
            player.sendMessage(messages.get("linkInvalidDistance", //TODO use key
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
