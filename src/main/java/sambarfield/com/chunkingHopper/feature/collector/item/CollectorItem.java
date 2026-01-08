package sambarfield.com.chunkingHopper.feature.collector.item;

import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.Nameable;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.feature.collector.model.Collector;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;
import sambarfield.com.chunkingHopper.infra.config.model.MessageSettings;

import java.util.UUID;

public class CollectorItem {
    private final NamespacedKey collectorKey;
    private final NamespacedKey levelKey;
    private final NamespacedKey collectorIdKey;
    private final ConfigurationService configService;

    public CollectorItem(ChunkingHopper plugin, ConfigurationService configService) {
        this.configService = configService;
        this.collectorKey = new NamespacedKey(plugin, "is_collector");
        this.levelKey = new NamespacedKey(plugin, "collector_level");
        this.collectorIdKey = new NamespacedKey(plugin, "collector_uuid");
    }

    public ItemStack create(Integer level) {
        MessageSettings messages = configService.getConfig().messages();

        ItemStack item = new ItemStack(Material.HOPPER);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(messages.get("collectorItemName", Placeholder.unparsed("level", level.toString()))
                .decoration(TextDecoration.ITALIC, false)); //TODO use keys and pass decoration to config value
        meta.getPersistentDataContainer().set(collectorKey, PersistentDataType.BYTE, (byte) 1);
        meta.getPersistentDataContainer().set(levelKey, PersistentDataType.INTEGER, level);

        item.setItemMeta(meta);
        return item;
    }

    public boolean isInstance(ItemStack item) {
        return item != null && item.hasItemMeta() &&
                item.getItemMeta().getPersistentDataContainer().has(collectorKey, PersistentDataType.BYTE);
    }

    public int getLevel(ItemStack item) {
        if (!isInstance(item)) return 1;
        return item.getItemMeta().getPersistentDataContainer()
                .getOrDefault(levelKey, PersistentDataType.INTEGER, 1);
    }

    public UUID getCollectorUuidFromState(TileState state) {
        String id = state.getPersistentDataContainer().get(collectorIdKey, PersistentDataType.STRING);

        if (id == null) return null;
        return UUID.fromString(id);
    }

    public void updateStateWithUuid(TileState state, Collector collector) {
        state.getPersistentDataContainer().set(collectorIdKey,
                PersistentDataType.STRING, collector.getId().toString());
        state.update();
    }

    // TODO use key
    public void updateStateWithLevel(Collector collector, int level) {
        Block block = collector.getLocation().getBlock();

        if (block.getState() instanceof TileState state) {
            state.getPersistentDataContainer().set(levelKey, PersistentDataType.INTEGER, 2);
            if (state instanceof Nameable nameable) {
                nameable.customName(configService.getConfig().messages().get("collectorItemName", Placeholder.unparsed("level", collector.getLevel().toString())).decoration(TextDecoration.ITALIC, false));
            }
            state.update();
        }
    }
}
