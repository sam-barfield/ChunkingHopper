package sambarfield.com.chunkingHopper.gui;

import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.gui.screens.CollectorFilterMenu;
import sambarfield.com.chunkingHopper.gui.screens.CollectorMainMenu;
import sambarfield.com.chunkingHopper.model.Collector;

public class GuiManager {
    private final ChunkingHopper plugin;
    private final CollectorMainMenu collectorMainMenu;
    private final CollectorFilterMenu collectorFilterMenu;

    public GuiManager(ChunkingHopper plugin) {
        this.plugin = plugin;
        this.collectorMainMenu = new CollectorMainMenu(plugin);
        this.collectorFilterMenu = new CollectorFilterMenu(plugin);
    }

    public void openCollectorMenu(Player player, Collector collector) {
        collectorMainMenu.open(player, collector);
    }

    public void openCollectorFilterMenu(Player player, Collector collector) {
        collectorFilterMenu.open(player, collector);
    }
}