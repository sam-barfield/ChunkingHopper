package sambarfield.com.chunkingHopper.integration.collector;

import org.bukkit.entity.Item;

public class VanillaCollectorProvider implements CollectorProvider {
    @Override
    public int getAmount(Item item) {
        return item.getItemStack().getAmount();
    }

    @Override
    public void update(Item item, int remaining) {
        if (remaining <= 0) {
            item.remove();
        } else {
            item.getItemStack().setAmount(remaining);
        }
    }
}
