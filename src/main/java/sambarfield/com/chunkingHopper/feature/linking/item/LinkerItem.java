package sambarfield.com.chunkingHopper.feature.linking.item;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;
import sambarfield.com.chunkingHopper.infra.config.model.MessageSettings;

import java.util.UUID;

public class LinkerItem {

    private final NamespacedKey linkerKey;
    private final NamespacedKey uniqueIdKey;
    private final ConfigurationService configService;

    public LinkerItem(ChunkingHopper plugin, ConfigurationService configService) {
        this.configService = configService;
        this.linkerKey = new NamespacedKey(plugin, "is_linker");
        this.uniqueIdKey = new NamespacedKey(plugin, "unique_linker_id");
    }

    public ItemStack create() {
        MessageSettings messages = configService.getConfig().messages();

        ItemStack item = new ItemStack(Material.WOODEN_HOE);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(messages.get("collectorLinkerName"));

        meta.getPersistentDataContainer().set(linkerKey, PersistentDataType.BYTE, (byte) 1);
        meta.getPersistentDataContainer().set(uniqueIdKey, PersistentDataType.STRING, UUID.randomUUID().toString());

        // Make as useless as possible.
        meta.setMaxStackSize(1);
        meta.setUnbreakable(true);

        meta.addEnchant(Enchantment.LURE, 1, true);
        meta.addItemFlags(
                ItemFlag.HIDE_ENCHANTS,
                ItemFlag.HIDE_UNBREAKABLE,
                ItemFlag.HIDE_ATTRIBUTES,
                ItemFlag.HIDE_DESTROYS);

        item.setItemMeta(meta);
        return item;
    }

    public boolean isInstance(ItemStack item) {
        return item != null && item.hasItemMeta() &&
                item.getItemMeta().getPersistentDataContainer().has(linkerKey, PersistentDataType.BYTE);
    }
}
