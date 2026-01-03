package sambarfield.com.chunkingHopper.service;

import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.model.Collector;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class LinkerService {
    private final Map<UUID, Collector> linkingSessions = new ConcurrentHashMap<>();

    public void startLinking(Player player, Collector collector) {
        linkingSessions.put(player.getUniqueId(), collector);
    }

    public Collector getLinkingSession(Player player) {
        return linkingSessions.get(player.getUniqueId());
    }

    public void endLinking(Player player) {
        linkingSessions.remove(player.getUniqueId());
    }
}
