package sambarfield.com.chunkingHopper.feature.visualisation;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.feature.visualisation.task.VisualisationTask;
import sambarfield.com.chunkingHopper.feature.visualisation.type.Visualisation;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class VisualisationService {

    private final ChunkingHopper plugin;
    private final Map<UUID, Map<String, Visualisation>> playerVisuals = new ConcurrentHashMap<>();
    private final ConfigurationService configService;
    private BukkitTask activeTask;

    public VisualisationService(ChunkingHopper plugin, ConfigurationService configService) {
        this.plugin = plugin;
        this.configService = configService;
    }

    public void startTask() {
        stopTask();

        // TODO rename config value to visualisationIntervalTicks
        long interval = configService.getConfig().collector().visualisationTaskTicks();
        long startDelayTicks = 100L;

        this.activeTask = new VisualisationTask(this).runTaskTimer(plugin, startDelayTicks, interval);
        plugin.getLogger().info("Started Visualisation Task [" + interval + " ticks]");
    }

    public void stopTask() {
        if (activeTask != null) {
            activeTask.cancel();
            activeTask = null;
            plugin.getLogger().info("Visualisation Task stopped.");
        }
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
                player.sendMessage(configService.getConfig().messages().get("visualiseDisabled"));  // TODO use key
            } else {
                // Same type but different source = switch visual
                activeTypes.put(type, visual);
                player.sendMessage(configService.getConfig().messages().get("visualiseSwitched"));  // TODO use key
            }
        } else {
            // New type = add visual
            activeTypes.put(type, visual);
            player.sendMessage(configService.getConfig().messages().get("visualiseEnabled")); // TODO use key
        }
    }

    public void tick() {
        if (playerVisuals.isEmpty())
            return;

        playerVisuals.forEach((uuid, visuals) -> {
            Player player = plugin.getServer().getPlayer(uuid);
            if (player == null || !player.isOnline()) {
                playerVisuals.remove(uuid);
                return;
            }

            // Render all active visuals for the player
            visuals.values().forEach(v -> v.render(player));
        });
    }

    public void clearAll() {
        playerVisuals.clear();
    }

    // TODO is there a more appropriate place for this code to live
    public void playPickupEffect(Location location) {
        World world = location.getWorld();

        location = location.toCenterLocation().add(0, 0.6, 0);

        if (world != null) {
            world.spawnParticle(Particle.HAPPY_VILLAGER, location, 3, 0.2, 0.1, 0.2, 0.02);
            world.playSound(location, Sound.ENTITY_ITEM_PICKUP, 0.3f, 1.5f);
        }
    }

}
