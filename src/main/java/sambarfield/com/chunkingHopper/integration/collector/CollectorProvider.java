package sambarfield.com.chunkingHopper.integration.collector;

import org.bukkit.entity.Item;

public interface CollectorProvider {

    // Get the total stack size of this item.
    int getAmount(Item item);

    // Update item with new stack size or remove it.
    void update(Item item, int remaining);
}
