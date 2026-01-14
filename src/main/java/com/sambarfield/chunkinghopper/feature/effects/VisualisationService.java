/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.effects;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import com.sambarfield.chunkinghopper.core.ChunkingHopper;
import com.sambarfield.chunkinghopper.feature.effects.task.VisualisationTask;
import com.sambarfield.chunkinghopper.feature.effects.type.Visualisation;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;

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

        long interval = configService.getConfig().visualisation().intervalTicks();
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
                player.sendMessage(configService.getMessages().visualisation().toggleDisabled());
            } else {
                // Same type but different source = switch visual
                activeTypes.put(type, visual);
                player.sendMessage(configService.getMessages().visualisation().toggleSwitched());
            }
        } else {
            // New type = add visual
            activeTypes.put(type, visual);
            player.sendMessage(configService.getMessages().visualisation().toggleEnabled());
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

}
