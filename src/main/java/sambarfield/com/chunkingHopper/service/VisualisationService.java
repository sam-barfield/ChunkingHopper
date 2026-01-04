package sambarfield.com.chunkingHopper.service;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.model.Collector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

//TODO Currently this is used purely for collector boundaries. A generic service that renders registered visualisations would be better.
public class VisualisationService {
    private final ChunkingHopper plugin;
    private final Map<UUID, Collector> activeVisualizations = new HashMap<>();

    public VisualisationService(ChunkingHopper plugin) {
        this.plugin = plugin;
        startVisualizerTask();
    }

    public void toggle(Player player, Collector collector) {
        Collector activeCollector = activeVisualizations.get(player.getUniqueId());

        // If no active visualisation, add a new one
        if (activeCollector == null) {
            activeVisualizations.put(player.getUniqueId(), collector);
            player.sendMessage(plugin.getMessage("visualiseRangeEnabled"));
            return;
        }

        if (activeCollector.equals(collector)) {
            // Disable visualisation
            activeVisualizations.remove(player.getUniqueId());
            player.sendMessage(plugin.getMessage("visualiseRangeDisabled"));
        } else {
            // If a player already has an active visual but is toggling on a
            // different collector, replace it with the new one.
            activeVisualizations.put(player.getUniqueId(), collector);
            player.sendMessage(plugin.getMessage("visualiseRangeSwitched"));
        }
    }

    private void startVisualizerTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                activeVisualizations.forEach((uuid, collector) -> {
                    Player player = Bukkit.getPlayer(uuid);
                    if (player == null || !player.isOnline()) return;

                    spawnBorderParticles(player, collector);
                });
            }
        }.runTaskTimer(plugin, 0L, 10L); // Run every 10 ticks (0.5 s)
    }

    private void spawnBorderParticles(Player player, Collector collector) {
        Location loc = collector.getLocation();
        int radius = (collector.getLevel() == 2) ? 1 : 0;

        // Calculate the corners of the range (1x1 or 3x3 chunks)
        int minX = (loc.getChunk().getX() - radius) * 16;
        int maxX = (loc.getChunk().getX() + radius) * 16 + 16;
        int minZ = (loc.getChunk().getZ() - radius) * 16;
        int maxZ = (loc.getChunk().getZ() + radius) * 16 + 16;

        double playerY = player.getLocation().getY();
        // Show particles at around the player height plus a bit extra
        for (int i = 0; i < 4; i++) {
            spawnRect(player, minX, maxX, minZ, maxZ, playerY + i);
        }
    }

    private void spawnRect(Player player, int minX, int maxX, int minZ, int maxZ, double y) {
        Particle.DustOptions options = new Particle.DustOptions(Color.GREEN, 2.0f);

        // Draw the four lines of the rectangle
        for (double x = minX; x <= maxX; x += 1.0) {
            player.spawnParticle(Particle.DUST, x, y, minZ, 1, options);
            player.spawnParticle(Particle.DUST, x, y, maxZ, 1, options);
        }
        for (double z = minZ; z <= maxZ; z += 1.0) {
            player.spawnParticle(Particle.DUST, minX, y, z, 1, options);
            player.spawnParticle(Particle.DUST, maxX, y, z, 1, options);
        }
    }

    public void shutdown() {
        activeVisualizations.clear();
    }

}
