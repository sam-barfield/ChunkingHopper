package sambarfield.com.chunkingHopper.api.provider;

import org.bukkit.entity.Item;

public interface StackHook {

    int getAmount(Item item);

    void update(Item item, int amount);
}
