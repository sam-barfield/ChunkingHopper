package sambarfield.com.chunkingHopper.item;

import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.item.items.CollectorItem;
import sambarfield.com.chunkingHopper.item.items.LinkerItem;

public class ItemManager {
    private final CollectorItem collector;
    private final LinkerItem linker;

    public ItemManager(ChunkingHopper plugin) {
        this.collector = new CollectorItem(plugin);
        this.linker = new LinkerItem(plugin);
    }

    public CollectorItem getCollectorItem() {
        return collector;
    }

    public LinkerItem getLinkerItem() {
        return linker;
    }
}