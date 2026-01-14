/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.model;

import org.bukkit.Location;

import java.util.ArrayList;
import java.util.UUID;

public class Collector {
    private final UUID id;
    private final UUID owner;
    private final Location location;
    private final FilterSettings filter;
    private final CollectorStats stats = new CollectorStats();
    private String name = "Collector";
    private Location linkedChest;
    private int level;
    private boolean fullOnLastPickup = false;
    private boolean redstoneSensitive = false;

    public Collector(UUID id, UUID owner, Location location) {
        this.id = id;
        this.owner = owner;
        this.location = location;
        this.level = 1;
        this.filter = new FilterSettings(true, new ArrayList<>());
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwner() {
        return owner;
    }

    public Location getLocation() {
        return location;
    }

    public Location getLinkedChest() {
        return linkedChest;
    }

    public void setLinkedChest(Location linkedChest) {
        this.linkedChest = linkedChest;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public FilterSettings getFilter() {
        return filter;
    }

    public CollectorStats getStats() {
        return stats;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isFullOnLastPickup() {
        return fullOnLastPickup;
    }

    public void setFullOnLastPickup(boolean fullOnLastPickup) {
        this.fullOnLastPickup = fullOnLastPickup;
    }

    public boolean isRedstoneSensitive() {
        return redstoneSensitive;
    }

    public void setRedstoneSensitive(boolean redstoneSensitive) {
        this.redstoneSensitive = redstoneSensitive;
    }
}
