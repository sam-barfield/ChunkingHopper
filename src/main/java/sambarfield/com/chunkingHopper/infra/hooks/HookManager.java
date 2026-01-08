package sambarfield.com.chunkingHopper.infra.hooks;

import org.bukkit.plugin.PluginManager;
import sambarfield.com.chunkingHopper.api.provider.ProtectionHook;
import sambarfield.com.chunkingHopper.api.provider.StackHook;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.infra.hooks.impl.*;

// Manages integration hooks
public class HookManager {
    private final CompositeProtectionHook compositeProtectionHook;
    private final StackHook stackHook;

    public HookManager(ChunkingHopper plugin) {
        PluginManager pm = plugin.getServer().getPluginManager();
        plugin.getLogger().info("Initializing hooks...");

        this.compositeProtectionHook = new CompositeProtectionHook();

        if (pm.isPluginEnabled("SuperiorSkyblock2")) {
            plugin.getLogger().info("- Hooked: SuperiorSkyblock2");
            compositeProtectionHook.addHook(new SuperiorSkyblockProtection());
        }

        if (compositeProtectionHook.isEmpty()) {
            plugin.getLogger().info("- No protection plugins found, using Vanilla.");
            compositeProtectionHook.addHook(new VanillaProtection());
        }

        compositeProtectionHook.initialize(plugin);

        if (pm.isPluginEnabled("RoseStacker")) {
            plugin.getLogger().info(" - Hooked: RoseStacker");
            this.stackHook = new RoseStackerHook();
        } else {
            plugin.getLogger().info(" - Using Vanilla Item Stacking");
            this.stackHook = new VanillaStackHook();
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