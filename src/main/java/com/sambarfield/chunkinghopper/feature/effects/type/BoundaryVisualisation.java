/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.effects.type;

import com.destroystokyo.paper.ParticleBuilder;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import com.sambarfield.chunkinghopper.feature.collector.model.Collector;

public class BoundaryVisualisation implements Visualisation {

    private final Collector collector;

    public BoundaryVisualisation(Collector collector) {
        this.collector = collector;
    }

    @Override
    public Object getSource() {
        return collector;
    }

    @Override
    public String getType() {
        return "collector_boundary";
    }

    @Override
    public void render(Player player) {
        Location loc = collector.getLocation();
        int radius = (collector.getLevel() >= 2) ? 1 : 0;

        int minX = (loc.getChunk().getX() - radius) * 16;
        int maxX = (loc.getChunk().getX() + radius) * 16 + 16;
        int minZ = (loc.getChunk().getZ() - radius) * 16;
        int maxZ = (loc.getChunk().getZ() + radius) * 16 + 16;

        double playerY = player.getLocation().getY();

        for (int i = 0; i < 3; i++) { // Render 3 layers of height
            drawRect(player, minX, maxX, minZ, maxZ, playerY + i);
        }
    }

    private void drawRect(Player player, int minX, int maxX, int minZ, int maxZ, double y) {
        ParticleBuilder particleBuilder = Particle.END_ROD.builder()
                .receivers(player)
                .count(1)
                .extra(0);

        for (double x = minX; x <= maxX; x += 1.0) {
            particleBuilder.location(player.getWorld(), x, y, minZ).spawn();
            particleBuilder.location(player.getWorld(), x, y, maxZ).spawn();
        }
        for (double z = minZ; z <= maxZ; z += 1.0) {
            particleBuilder.location(player.getWorld(), minX, y, z).spawn();
            particleBuilder.location(player.getWorld(), maxX, y, z).spawn();
        }
    }
}
