package sambarfield.com.chunkingHopper.item.items;

import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.config.constants.Permissions;
import sambarfield.com.chunkingHopper.model.Collector;

import java.util.UUID;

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

    public ItemStack create(Integer level) {
        ItemStack item = new ItemStack(Material.HOPPER);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(plugin.getMessage("collectorItemName", Placeholder.unparsed("level", level.toString())).decoration(TextDecoration.ITALIC, false));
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

    public void upgradeInWorld(Collector collector) {
        collector.setLevel(2);
        Block block = collector.getLocation().getBlock();

        // Update level of block in the world by updating its PDC level key value
        if (block.getState() instanceof TileState state) {
            state.getPersistentDataContainer().set(levelKey, PersistentDataType.INTEGER, 2);
            if (state instanceof Nameable nameable) {
                nameable.customName(plugin.getMessage("collectorItemName", Placeholder.unparsed("level", collector.getLevel().toString())).decoration(TextDecoration.ITALIC, false));
            }
            state.update();
        }

        plugin.getCollectorIndex().updateCollector(collector);
        plugin.getCollectorDao().save(collector);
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

    public void playCollectionEffect(Collector collector) {
        Location effectLoc = collector.getLocation().toCenterLocation().add(0, 0.6, 0);

        World world = effectLoc.getWorld();
        world.spawnParticle(Particle.HAPPY_VILLAGER, effectLoc, 3, 0.2, 0.1, 0.2, 0.02);
        world.playSound(effectLoc, Sound.ENTITY_ITEM_PICKUP, 0.3f, 1.5f);
    }

    public boolean isAllowedAccess(Player player, Collector collector) {
        // Allow if the player owns this collector
        if (collector.getOwner().equals(player.getUniqueId())) {
            return true;
        };

        // Allow if the player has manage_others permission
        if (Permissions.MANAGER_OTHERS.has(player)) {
            return true;
        }

        // Check island privileges if the collector is on an island
        if (plugin.getSuperiorSkyblockHook().isEnabled() && plugin.getSuperiorSkyblockHook().onAnIsland(collector.getLocation())) {
            if (!plugin.getSuperiorSkyblockHook().hasAccess(player, collector.getLocation())) {
                player.sendMessage(plugin.getMessage("invalidIslandPrivilege"));
                return false;
            } else {
                return true;
            }
        }

        player.sendMessage(plugin.getMessage("invalidOwner"));
        return false;
    }
}