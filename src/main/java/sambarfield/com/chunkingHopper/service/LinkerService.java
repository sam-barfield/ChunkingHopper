package sambarfield.com.chunkingHopper.service;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.island.Island;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.model.Collector;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class LinkerService {
    private final ChunkingHopper plugin;
    private final Map<UUID, Collector> linkingSessions = new ConcurrentHashMap<>();

    public LinkerService(ChunkingHopper plugin) {
        this.plugin = plugin;
    }

    public void startLinking(Player player, Collector collector) {
        linkingSessions.put(player.getUniqueId(), collector);
    }

    public Collector getLinkingSession(Player player) {
        return linkingSessions.get(player.getUniqueId());
    }

    public boolean validateLink(Player player, Location storageLoc) {
        Collector collector = getLinkingSession(player);
        if (collector == null) return false;

        Location collectorLoc = collector.getLocation();

        // If SuperiorSkyblock2 is present, deny cross island links and invalid permission
        if (plugin.getSuperiorSkyblockHook().isEnabled()) {
            Island storageIsland = SuperiorSkyblockAPI.getIslandAt(storageLoc);

            // Since a link is only validated when clicking on the storage medium, we need to check
            // permission of the island the storage is on
            if (storageIsland != null && !plugin.getSuperiorSkyblockHook().hasAccess(player, storageLoc)) {
                player.sendMessage(plugin.getMessage("invalidIslandPrivilege"));
                return false;
            }

            Island collectorIsland = SuperiorSkyblockAPI.getIslandAt(collectorLoc);

            if (collectorIsland != null && storageIsland != null && !collectorIsland.equals(storageIsland)) {
                player.sendMessage(plugin.getMessage("linkInvalidIsland"));
                return false;
            }
        }

        // Check the same world
        if (!collectorLoc.getWorld().equals(storageLoc.getWorld())) {
            player.sendMessage(plugin.getMessage("linkInvalidWorld"));
            return false;
        }

        // Check distance from collector
        int distance = (int) collectorLoc.distance(storageLoc);
        if (distance > plugin.getConfigManager().getCollector().getMaxStorageLinkDistance()) {
            player.sendMessage(plugin.getMessage("linkInvalidDistance",
                    Placeholder.unparsed("distance", String.valueOf(distance)),
                    Placeholder.unparsed("max_distance", String.valueOf(plugin.getConfigManager().getCollector().getMaxStorageLinkDistance()))
            ));
            return false;
        }

        return true;
    }

    public void endLinking(Player player) {
        linkingSessions.remove(player.getUniqueId());
    }
}
