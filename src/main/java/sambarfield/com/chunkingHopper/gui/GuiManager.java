package sambarfield.com.chunkingHopper.gui;

import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.gui.screens.CollectorFilterMenu;
import sambarfield.com.chunkingHopper.gui.screens.CollectorMainMenu;
import sambarfield.com.chunkingHopper.gui.screens.CollectorManageMenu;
import sambarfield.com.chunkingHopper.model.Collector;

public class GuiManager {
    private final ChunkingHopper plugin;

    public GuiManager(ChunkingHopper plugin) {
        this.plugin = plugin;
    }

    public void openCollectorMenu(Player player, Collector collector, boolean isManage) {
        new CollectorMainMenu(plugin).open(player, collector, isManage);
    }

    public void openCollectorFilterMenu(Player player, Collector collector, boolean isManage) {
        new CollectorFilterMenu(plugin).open(player, collector, isManage);
    }

    public void openCollectorManagerMenu(Player player) {
        new CollectorManageMenu(plugin).open(player);
    }
}