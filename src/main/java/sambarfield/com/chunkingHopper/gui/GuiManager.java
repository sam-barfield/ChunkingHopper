package sambarfield.com.chunkingHopper.gui;

import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.gui.screens.CollectorFilterMenu;
import sambarfield.com.chunkingHopper.gui.screens.CollectorMainMenu;
import sambarfield.com.chunkingHopper.gui.screens.CollectorManageMenu;
import sambarfield.com.chunkingHopper.model.Collector;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;
import java.util.UUID;

public class GuiManager {
    private final ChunkingHopper plugin;

    // Track the open action history of a player
    private final Map<UUID, Stack<Runnable>> history = new HashMap<>();

    public GuiManager(ChunkingHopper plugin) {
        this.plugin = plugin;
    }

    // Main menu
    public void openMainMenu(Player viewer, Collector collector) {
        openMainMenu(GuiContext.start(viewer).forCollector(collector));
    }

    public void openMainMenu(GuiContext ctx) {
        navigateTo(ctx.viewer(), () -> new CollectorMainMenu(plugin).open(ctx), false);
    }

    // Manage menu
    public void openManageMenu(Player viewer, Player target) {
        openManageMenu(GuiContext.manage(viewer, target));
    }

    public void openManageMenu(Player viewer) {
        openManageMenu(GuiContext.manage(viewer, null));
    }

    public void openManageMenu(GuiContext ctx) {
        navigateTo(ctx.viewer(), () -> new CollectorManageMenu(plugin).open(ctx), false);
    }

    // Filter menu
    public void openFilterMenu(GuiContext ctx) {
        navigateTo(ctx.viewer(), () -> new CollectorFilterMenu(plugin).open(ctx), false);
    }

    private void navigateTo(Player viewer, Runnable openAction, boolean isBackAction) {
        if (!isBackAction) {
            history.computeIfAbsent(viewer.getUniqueId(), k -> new Stack<>()).push(openAction);
        }
        openAction.run();
    }

    public void goBack(Player viewer) {
        Stack<Runnable> stack = history.get(viewer.getUniqueId());
        if (stack != null && stack.size() > 1) {
            stack.pop(); // Remove the current screen we are on
            Runnable previousScreen = stack.peek();
            navigateTo(viewer, previousScreen, true); // Open previous
        } else {
            viewer.closeInventory();
        }
    }

    public void clearHistory(Player viewer) {
        history.remove(viewer.getUniqueId());
    }
}