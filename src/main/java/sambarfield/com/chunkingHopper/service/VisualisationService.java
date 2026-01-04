package sambarfield.com.chunkingHopper.service;

import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.visualisation.Visualisation;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class VisualisationService {
    private final ChunkingHopper plugin;
    private final Map<UUID, Map<String, Visualisation>> playerVisuals = new ConcurrentHashMap<>();

    public VisualisationService(ChunkingHopper plugin) {
        this.plugin = plugin;
    }

    public void toggle(Player player, Visualisation visual) {
        UUID uuid = player.getUniqueId();
        String type = visual.getType();

        playerVisuals.computeIfAbsent(uuid, k -> new HashMap<>());
        Map<String, Visualisation> activeTypes = playerVisuals.get(uuid);

        Visualisation current = activeTypes.get(type);

        if (current != null) {
            if (current.getSource().equals(visual.getSource())) {
                // Same type and same source = disable visual
                activeTypes.remove(type);
                player.sendMessage(plugin.getMessage("visualiseDisabled"));
            } else {
                // Same type but different source = switch visual
                activeTypes.put(type, visual);
                player.sendMessage(plugin.getMessage("visualiseSwitched"));
            }
        } else {
            // New type = add visual
            activeTypes.put(type, visual);
            player.sendMessage(plugin.getMessage("visualiseEnabled"));
        }
    }

    public void tick() {
        if (playerVisuals.isEmpty()) return;

        playerVisuals.forEach((uuid, visuals) -> {
            Player player = plugin.getServer().getPlayer(uuid);
            if (player == null || !player.isOnline()) {
                playerVisuals.remove(uuid);
                return;
            }

            // Render all active categories for this player (range, links, etc.)
            visuals.values().forEach(v -> v.render(player));
        });
    }

    public void clearAll() {
        playerVisuals.clear();
    }

}
