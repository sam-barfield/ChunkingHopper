package sambarfield.com.chunkingHopper.model;

import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class FilterSettings {
    private final List<ItemStack> items;
    private boolean whitelist;

    public FilterSettings(boolean whitelist, List<ItemStack> items) {
        this.whitelist = whitelist;
        this.items = items != null ? items : new ArrayList<>();
    }

    public boolean isWhitelist() {
        return whitelist;
    }

    public void setWhitelist(boolean whitelist) {
        this.whitelist = whitelist;
    }

    public List<ItemStack> getItems() {
        return items;
    }

    public boolean allows(ItemStack stack) {
        // If empty, either allow everything (whitelist) or deny everything (blacklist)
        if (items.isEmpty()) return whitelist;

        boolean match = items.stream().anyMatch(i -> i.isSimilar(stack));
        return whitelist == match;
    }
}
