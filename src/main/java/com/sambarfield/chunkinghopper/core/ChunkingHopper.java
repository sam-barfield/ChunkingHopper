/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.core;

import org.bukkit.plugin.java.JavaPlugin;

// Main plugin class
public class ChunkingHopper extends JavaPlugin {

    private Bootstrap bootstrap;

    @Override
    public void onEnable() {
        this.bootstrap = new Bootstrap(this);
        this.bootstrap.initialize();
    }

    @Override
    public void onDisable() {
        if (this.bootstrap != null) {
            this.bootstrap.shutdown();
        }
    }

    @Override
    public void onLoad() {
        Bootstrap.handleOnLoad();
    }
}