/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.util;

import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.block.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;

public class ChunkUtils {

    /*
        This method will safely fetch the inventory of a container at the given location,
        if the chunk is not loaded, it will safely load it and unload it afterwards.

        Returns null if it could not be loaded or no inventory is found.
     */
    public static Inventory loadContainerInventory(Location location, JavaPlugin plugin) {
        if (location == null || !location.isWorldLoaded()) return null;

        Chunk chunk = location.getChunk();
        boolean chunkUnloaded = !chunk.isLoaded();

        try {
            // Load chunk and tell server this plugin is using it.
            if (chunkUnloaded) {
                chunk.load();
                chunk.addPluginChunkTicket(plugin);
            }

            // Attempt to fetch the inventory
            if (location.getBlock().getState() instanceof Container container) {
                return container.getInventory();
            }

        } finally {
            // Unload the chunk if we loaded it
            if (chunkUnloaded) {
                chunk.removePluginChunkTicket(plugin);
            }
        }

        return null;
    }

    /*
        Will attempt to load the chunk, and automatically unload it when finished
     */
    public static class ChunkTicket implements AutoCloseable {
        private final Chunk chunk;
        private final JavaPlugin plugin;
        private final boolean loaded;
        private boolean manuallyLoaded = false;

        public ChunkTicket(Location location, JavaPlugin plugin) {
            this.chunk = location.getChunk();
            this.plugin = plugin;

            if (!chunk.isLoaded()) {
                loaded = chunk.load();

                if (loaded) {
                    chunk.addPluginChunkTicket(plugin);
                    manuallyLoaded = true;
                }
            } else {
                loaded = true;
                manuallyLoaded = false;
            }
        }

        public boolean isLoaded() {
            return loaded;
        }

        public Chunk getChunk() {
            return chunk;
        }

        @Override
        public void close() {
            if (manuallyLoaded) {
                chunk.removePluginChunkTicket(plugin);
            }
        }
    }
}
