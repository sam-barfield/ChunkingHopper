/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.infra.hooks;

import com.sambarfield.chunkinghopper.infra.hooks.impl.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.plugin.PluginManager;
import com.sambarfield.chunkinghopper.api.provider.EconomyHook;
import com.sambarfield.chunkinghopper.api.provider.ProtectionHook;
import com.sambarfield.chunkinghopper.api.provider.StackHook;
import com.sambarfield.chunkinghopper.core.ChunkingHopper;
import com.sambarfield.chunkinghopper.infra.hooks.impl.*;

// Manages integration hooks
public class HookManager implements Listener {
    private final ChunkingHopper plugin;
    private final CompositeProtectionHook compositeProtectionHook;
    private volatile StackHook stackHook;
    private volatile EconomyHook economyHook;

    public HookManager(ChunkingHopper plugin) {
        this.plugin = plugin;
        this.compositeProtectionHook = new CompositeProtectionHook();

        // Set default hooks
        VanillaProtection vanilla = new VanillaProtection();
        vanilla.initialize(plugin);
        this.compositeProtectionHook.addHook(vanilla);

        this.stackHook = new VanillaStackHook();

        // Check what plugins are enabled at this time
        PluginManager pm = plugin.getServer().getPluginManager();
        checkAndRegisterAll(pm);

        // Register a listener to register any plugins enabled after ChunkingHopper
        pm.registerEvents(this, plugin);
    }

    // Some hooks need to run code before their respective plugins are enabled,
    // like updating a register
    public static void handleOnLoadHooks() {
        WorldGuardProtection.registerFlag();
    }

    @EventHandler(ignoreCancelled = true)
    public void onPluginEnable(PluginEnableEvent event) {
        String pluginName = event.getPlugin().getName();
        registerHookByName(pluginName);
    }

    private void checkAndRegisterAll(PluginManager pm) {
        plugin.getLogger().info("Initializing hooks...");

        if (pm.isPluginEnabled("SuperiorSkyblock2")) registerHookByName("SuperiorSkyblock2");
        if (pm.isPluginEnabled("RoseStacker")) registerHookByName("RoseStacker");
        if (pm.isPluginEnabled("PlayerPoints")) registerHookByName("PlayerPoints");
        if (pm.isPluginEnabled("WorldGuard")) registerHookByName("WorldGuard");
    }

    private void registerHookByName(String name) {
        switch (name) {
            case "SuperiorSkyblock2" -> {
                if (compositeProtectionHook.getHooks().stream().noneMatch(hook -> hook instanceof SuperiorSkyblockProtection)) {
                    SuperiorSkyblockProtection ss2 = new SuperiorSkyblockProtection();
                    ss2.initialize(plugin);
                    compositeProtectionHook.addHook(ss2);
                    plugin.getLogger().info("Hooked: SuperiorSkyblock2");
                }
            }
            case "RoseStacker" -> {
                if (!(stackHook instanceof RoseStackerHook)) {
                    this.stackHook = new RoseStackerHook();
                    plugin.getLogger().info("Hooked: RoseStacker");
                }
            }
            case "PlayerPoints" -> {
                if (!(economyHook instanceof PlayerPointsHook)) {
                    this.economyHook = new PlayerPointsHook();
                    plugin.getLogger().info("Hooked: PlayerPoints");
                }
            }
            case "WorldGuard" -> {
                if (compositeProtectionHook.getHooks().stream().noneMatch(hook -> hook instanceof WorldGuardProtection)) {
                    WorldGuardProtection wg = new WorldGuardProtection();
                    compositeProtectionHook.addHook(wg);
                    plugin.getLogger().info("Hooked: WorldGuard");
                }
            }
        }
    }

    /**
     * Register a custom protection hook.
     * Plugins can use this to add their own access control logic.
     *
     * @param hook The ProtectionHook implementation to register
     */
    public void registerProtectionHook(ProtectionHook hook) {
        compositeProtectionHook.addHook(hook);
    }

    public ProtectionHook getProtectionHook() {
        return compositeProtectionHook;
    }

    public StackHook getStackHook() {
        return stackHook;
    }

    public EconomyHook getEconomyHook() {
        return economyHook;
    }
}