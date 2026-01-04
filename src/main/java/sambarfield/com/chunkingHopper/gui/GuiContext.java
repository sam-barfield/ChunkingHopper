package sambarfield.com.chunkingHopper.gui;

import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.model.Collector;

/**
 * @param viewer    The person looking at the GUI
 * @param target    The target player (for example, the owner of collectors)
 * @param collector The specific collector
 */
public record GuiContext(Player viewer, Player target, Collector collector, boolean manageMode) {

    // Safe to say the target will be the viewer if not specified
    public GuiContext {
        if (target == null) {
            target = viewer;
        }
    }

    // Start a session where the viewer is looking at their own stuff
    public static GuiContext start(Player viewer) {
        return new GuiContext(viewer, viewer, null, false);
    }

    // Start a manage session with a target player
    public static GuiContext manage(Player viewer, Player target) {
        return new GuiContext(viewer, target, null, true);
    }

    // A new session with a specific collector
    public GuiContext forCollector(Collector collector) {
        return new GuiContext(viewer, target, collector, manageMode);
    }
}
