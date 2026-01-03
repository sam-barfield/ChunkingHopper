package sambarfield.com.chunkingHopper.gui;

import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.model.Collector;

public abstract class BaseGui {
    protected final ChunkingHopper plugin;

    public BaseGui(ChunkingHopper plugin) {
        this.plugin = plugin;
    }

    public abstract void open(Player player, Collector collector);
}
