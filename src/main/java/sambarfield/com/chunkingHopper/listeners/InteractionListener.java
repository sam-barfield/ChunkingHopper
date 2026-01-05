package sambarfield.com.chunkingHopper.listeners;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.block.TileState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.config.constants.Permissions;
import sambarfield.com.chunkingHopper.model.Collector;

import java.util.UUID;

public class InteractionListener implements Listener {
    private final ChunkingHopper plugin;

    public InteractionListener(ChunkingHopper plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        Block block = event.getClickedBlock();
        if (block == null || event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();

        // Check for linker tool usage
        if (plugin.getItemManager().getLinkerItem().isInstance(player.getInventory().getItemInMainHand())) {
            event.setCancelled(true);
            handleLinking(player, block);
            return;
        }

        // Open GUI
        if (player.isSneaking()) {

            if (block.getState() instanceof TileState state) {
                UUID id = plugin.getItemManager().getCollectorItem().getCollectorUuidFromState(state);

                if (id != null) {
                    event.setCancelled(true);

                    Collector collector = plugin.getCollectorIndex().getById(id);
                    if (collector != null) {
                        if (collector.getOwner().equals(player.getUniqueId()) || Permissions.MANAGER_OTHERS.has(player)) {
                            plugin.getGuiManager().openMainMenu(player, collector);
                        } else {
                            player.sendMessage(plugin.getMessage("invalidOwner"));
                        }
                    } else {
                        player.sendMessage(plugin.getMessage("collectorDataMissing"));
                    }
                }
            }
        }
    }

    private void handleLinking(Player player, Block block) {
        Collector pending = plugin.getLinkService().getLinkingSession(player);
        Collector clickedCollector = null;

        if (block.getState() instanceof TileState state) {
            UUID id = plugin.getItemManager().getCollectorItem().getCollectorUuidFromState(state);

            if (id != null) {
                clickedCollector = plugin.getCollectorIndex().getById(id);
            }
        }

        // Start linking with a collector
        if (clickedCollector != null) {
            plugin.getLinkService().startLinking(player, clickedCollector);
            player.sendMessage(plugin.getMessage("linkerToCollector"));
            return;
        }

        // Finish link with storage
        if (pending != null) {
            if (block.getState() instanceof Container && isAllowedContainer(block)) {

                // Validate link
                if (!plugin.getLinkService().validateLink(player, block.getLocation())) {
                    return;
                }

                pending.setLinkedChest(block.getLocation());
                plugin.getCollectorDao().save(pending);

                plugin.getLinkService().endLinking(player);
                player.sendMessage(plugin.getMessage("linkerSuccess",
                        Placeholder.unparsed("link_location", block.getX() + ", " + block.getY() + ", " + block.getZ())));
            } else {
                player.sendMessage(plugin.getMessage("linkerInvalidTarget"));
            }
        } else {
            player.sendMessage(plugin.getMessage("linkerAdvice"));
        }
    }

    private boolean isAllowedContainer(Block block) {
        Material t = block.getType();
        return t == Material.CHEST ||
                t == Material.TRAPPED_CHEST ||
                t == Material.BARREL ||
                t == Material.DISPENSER ||
                t == Material.DROPPER ||
                Tag.SHULKER_BOXES.isTagged(t);
    }
}
