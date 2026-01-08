package sambarfield.com.chunkingHopper.infra.hooks;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.plugin.PluginManager;
import sambarfield.com.chunkingHopper.api.provider.ProtectionHook;
import sambarfield.com.chunkingHopper.api.provider.StackHook;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.infra.hooks.impl.*;

// Manages integration hooks
public class HookManager implements Listener {
    private final ChunkingHopper plugin;
    private final CompositeProtectionHook compositeProtectionHook;
    private volatile StackHook stackHook;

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

    @EventHandler
    public void onPluginEnable(PluginEnableEvent event) {
        String pluginName = event.getPlugin().getName();
        registerHookByName(pluginName);
    }

    private void checkAndRegisterAll(PluginManager pm) {
        plugin.getLogger().info("Initializing hooks...");

        if (pm.isPluginEnabled("SuperiorSkyblock2")) registerHookByName("SuperiorSkyblock2");
        if (pm.isPluginEnabled("RoseStacker")) registerHookByName("RoseStacker");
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
        }
    }

//  TODO  /**
//     * Register a custom protection hook to be checked by the composite protection
//     * system.
//     * External plugins can use this to add their own access control logic.
//     *
//     * @param hook The ProtectionHook implementation to register
//     */
//    public void registerProtectionHook(ProtectionHook hook) {
//        compositeProtectionHook.addHook(hook);
//    }
//    /**
//     * Replace the current stack hook with a custom implementation.
//     * External plugins can use this to provide their own item stacking logic.
//     *
//     * @param hook The StackHook implementation to use
//     */
//    public void setStackHook(StackHook hook) {
//        this.stackHook = hook;
//    }

    public ProtectionHook getProtectionHook() {
        return compositeProtectionHook;
    }

    public StackHook getStackHook() {
        return stackHook;
    }
}