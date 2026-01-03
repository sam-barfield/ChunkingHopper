package sambarfield.com.chunkingHopper.item.items;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import sambarfield.com.chunkingHopper.ChunkingHopper;

import java.util.UUID;

public class LinkerItem {
    private final ChunkingHopper plugin;
    private final NamespacedKey linkerKey;
    private final NamespacedKey uniqueIdKey;

    public LinkerItem(ChunkingHopper plugin) {
        this.plugin = plugin;
        this.linkerKey = new NamespacedKey(plugin, "is_linker");
        this.uniqueIdKey = new NamespacedKey(plugin, "unique_linker_id");
    }

    public ItemStack create() {
        ItemStack item = new ItemStack(Material.STICK);
        ItemMeta meta = item.getItemMeta();

        Component linkerName = MiniMessage.miniMessage().deserialize(plugin.getConfigManager().getCollector().getCollectorLinkerName());
        meta.displayName(linkerName);

        meta.getPersistentDataContainer().set(linkerKey, PersistentDataType.BYTE, (byte) 1);
        meta.getPersistentDataContainer().set(uniqueIdKey, PersistentDataType.STRING, UUID.randomUUID().toString());

        // Make as useless as possible.
        meta.setMaxStackSize(1);
        meta.addEnchant(Enchantment.LURE, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        item.setItemMeta(meta);
        return item;
    }

    public boolean isInstance(ItemStack item) {
        return item != null && item.hasItemMeta() &&
                item.getItemMeta().getPersistentDataContainer().has(linkerKey, PersistentDataType.BYTE);
    }
}
