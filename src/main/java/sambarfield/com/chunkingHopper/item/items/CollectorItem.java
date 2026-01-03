package sambarfield.com.chunkingHopper.item.items;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.model.Collector;

public class CollectorItem {
    private final ChunkingHopper plugin;
    private final NamespacedKey collectorKey;
    private final NamespacedKey levelKey;
    private final NamespacedKey collectorIdKey;

    public CollectorItem(ChunkingHopper plugin) {
        this.plugin = plugin;
        this.collectorKey = new NamespacedKey(plugin, "is_collector");
        this.levelKey = new NamespacedKey(plugin, "collector_level");
        this.collectorIdKey = new NamespacedKey(plugin, "collector_uuid");
    }

    public ItemStack create(int level) {
        ItemStack item = new ItemStack(Material.HOPPER);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(getName(level));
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

    public Component getName(int level) {
        String rawName = (level == 2)
                ? plugin.getConfigManager().getCollector().getCollectorItemNameLevel2()
                : plugin.getConfigManager().getCollector().getCollectorItemNameLevel1();

        return MiniMessage.miniMessage().deserialize(rawName).decoration(TextDecoration.ITALIC, false);
    }

    public void upgradeInWorld(Collector collector) {
        collector.setLevel(2);
        Block block = collector.getLocation().getBlock();

        // Update level of block in the world by updating its PDC level key value
        if (block.getState() instanceof TileState state) {
            state.getPersistentDataContainer().set(levelKey, PersistentDataType.INTEGER, 2);
            if (state instanceof Nameable nameable) {
                nameable.customName(getName(2));
            }
            state.update();
        }

        plugin.getSpatialIndex().updateCollectorRange(collector);
        plugin.getCollectorDao().save(collector);
    }

    public NamespacedKey getCollectorUuidKey() {
        return collectorIdKey;
    }

    public NamespacedKey getLevelKey() {
        return levelKey;
    }

    public void playCollectionEffect(Collector collector) {
        Location effectLoc = collector.getLocation().toCenterLocation().add(0, 0.6, 0);

        World world = effectLoc.getWorld();
        world.spawnParticle(Particle.HAPPY_VILLAGER, effectLoc, 3, 0.2, 0.1, 0.2, 0.02);
        world.playSound(effectLoc, Sound.ENTITY_ITEM_PICKUP, 0.3f, 1.5f);
    }
}