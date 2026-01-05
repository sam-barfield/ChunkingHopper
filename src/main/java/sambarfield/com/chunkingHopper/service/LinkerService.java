package sambarfield.com.chunkingHopper.service;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.model.Collector;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class LinkerService {
    private ChunkingHopper plugin;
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
