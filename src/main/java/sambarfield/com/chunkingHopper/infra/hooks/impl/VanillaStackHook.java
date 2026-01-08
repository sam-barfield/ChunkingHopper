package sambarfield.com.chunkingHopper.infra.hooks.impl;

import org.bukkit.entity.Item;
import sambarfield.com.chunkingHopper.api.provider.StackHook;

public class VanillaStackHook implements StackHook {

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