package sambarfield.com.chunkingHopper.gui.screens;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.wesjd.anvilgui.AnvilGUI;
import org.black_ixx.playerpoints.PlayerPoints;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.config.constants.Permissions;
import sambarfield.com.chunkingHopper.gui.BaseGui;
import sambarfield.com.chunkingHopper.model.Collector;
import sambarfield.com.chunkingHopper.utils.ChunkUtils;
import sambarfield.com.chunkingHopper.utils.InventoryUtils;
import sambarfield.com.chunkingHopper.visualisation.BoundaryVisualisation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CollectorMainMenu extends BaseGui {

    public CollectorMainMenu(ChunkingHopper plugin) {
        super(plugin);
    }
    private boolean manageMode;

    public void open(Player player, Collector collector, boolean isManage) {
        manageMode = isManage;

        Gui gui = Gui.gui()
                .title(plugin.getMessage("mainMenuTitle", Placeholder.unparsed("collector_name", collector.getName())))
                .rows(6)
                .disableAllInteractions()
                .create();

        gui.getFiller().fillBottom(ItemBuilder.from(Material.BLACK_STAINED_GLASS_PANE).name(Component.empty()).asGuiItem());

        List<GuiItem> buttons = new ArrayList<>();

        if (plugin.getConfigManager().getCollector().isAllowUpgrades()) {
            buttons.add(getUpgradeButton(player, collector));
        }

        buttons.add(getFilterButton(player, collector));
        buttons.add(getLinkInfoButton(collector));

        if (manageMode && Permissions.TELEPORT.has(player)) {
            buttons.add(getTeleportButton(player, collector));
        }

        if (!manageMode) {
            buttons.add(getVisualiseButton(player, collector));
            buttons.add(getLinkerButton(player));
        }

        buttons.add(getRenameButton(player, collector));

        buttons.add(getStatsButton(collector));

        // Space buttons out nicely
        addItemEveryOtherSlot(gui, 2, 9, buttons);
        addItemEveryOtherSlot(gui, 4, 9, buttons);

        gui.setItem(6, 8, getRefreshButton(player, collector));

        if (isManage) {
            gui.setItem(6, 2, getBackButton(player));
        }

        gui.open(player);
    }

    private GuiItem getRenameButton(Player player, Collector collector) {
        return ItemBuilder.from(Material.NAME_TAG)
            .name(plugin.getMessage("renameButtonTitle").decoration(TextDecoration.ITALIC, false))
            .lore(plugin.getMessage("renameButtonLore", Placeholder.unparsed("collector_name", collector.getName())))
            .asGuiItem(event -> new AnvilGUI.Builder()
                .onClose(stateSnapshot -> open(player, collector, manageMode))
                .onClick((slot, stateSnapshot) -> {
                    if (slot == AnvilGUI.Slot.OUTPUT) {
                        collector.setName(stateSnapshot.getText());

                        // Save & update index
                        plugin.getCollectorDao().save(collector);
                        plugin.getCollectorIndex().updateCollector(collector);

                        player.sendMessage(plugin.getMessage("renameSuccess", Placeholder.unparsed("new_name", stateSnapshot.getText())));

                        return List.of(AnvilGUI.ResponseAction.close());
                    }
                    return Collections.emptyList();
                })
                .text(collector.getName())
                .title("Rename Collector")
                .plugin(plugin)
                .open(player));
    }

    // Upgrade Collector Button
    private GuiItem getUpgradeButton(Player player, Collector collector) {
        boolean isMax = collector.getLevel() >= 2;
        int upgradeCost = plugin.getConfigManager().getCollector().getUpgradeCreditCost();

        return ItemBuilder.from(isMax ? Material.NETHER_STAR : Material.EMERALD)
            .name(plugin.getMessage(isMax ? "upgradeButtonTitleMaxed" : "upgradeButtonTitle"))
            .lore(plugin.getMessage("upgradeButtonLore", Placeholder.unparsed("range", isMax ? "3x3 Chunks" : "1x1 Chunk")),
                    !isMax ? plugin.getMessage("upgradeButtonLorePrice", Placeholder.unparsed("upgrade_cost", String.valueOf(upgradeCost))) : null)
            .asGuiItem(event -> handleUpgrade(player, collector, isMax, upgradeCost));
    }

    private void handleUpgrade(Player player, Collector collector, boolean isMax, int cost) {
        if (isMax) return;

        if (!Bukkit.getPluginManager().isPluginEnabled("PlayerPoints")) {
            player.sendMessage(plugin.getMessage("upgradesUnavailablePP"));
            return;
        }

        if (!plugin.getConfigManager().getCollector().isAllowUpgrades()) {
            player.sendMessage(plugin.getMessage("upgradesUnavailableConfig"));
            return;
        }

        boolean success = PlayerPoints.getInstance().getAPI().take(player.getUniqueId(), cost);
        if (!success) {
            player.sendMessage(plugin.getMessage("upgradeNotEnoughCredits"));
            return;
        }

        // Moved the Upgrading and PDC Logic to ItemManager
        plugin.getItemManager().getCollectorItem().upgradeInWorld(collector);
        player.sendMessage(plugin.getMessage("upgradeSuccess", Placeholder.unparsed("range", "3x3 Chunks")));

        // Refresh
        open(player, collector, manageMode);
    }

    // Collector Filter Button
    private GuiItem getFilterButton(Player player, Collector collector) {
        return ItemBuilder.from(Material.HOPPER)
            .name(plugin.getMessage("itemFilterButton"))
            .lore(plugin.getMessage("itemFilterButtonLore",
                Placeholder.unparsed("filter_mode",
                    collector.getFilter().isWhitelist() ? "Whitelist" : "Blacklist")))
            .asGuiItem(event -> plugin.getGuiManager().openCollectorFilterMenu(player, collector, false));
    }

    // Storage Link Status Button
    private GuiItem getLinkInfoButton(Collector collector) {
        // Link Information
        Location linkedChest = collector.getLinkedChest();

        String chestLocation = linkedChest == null
                ? "None"
                : linkedChest.getBlockX() + ", " + linkedChest.getBlockY() + ", " + linkedChest.getBlockZ();

        Inventory linkedChestInventory = ChunkUtils.loadContainerInventory(linkedChest, plugin);
        String chestFullness = linkedChestInventory == null ? "--" : InventoryUtils.getInventoryFullnessString(linkedChestInventory);

        TagResolver[] placeholders = {
                Placeholder.unparsed("storage_location", chestLocation),
                Placeholder.unparsed("storage_fullness", chestFullness),
        };

        return ItemBuilder.from(Material.CHEST)
            .name(plugin.getMessage("linkedStorageButtonTitle", placeholders))
            .lore(plugin.getMessage("linkedStorageButtonLore1", placeholders),
                    plugin.getMessage("linkedStorageButtonLore2", placeholders))
            .asGuiItem();
    }

    // Visualise Collector Range Button
    private GuiItem getVisualiseButton(Player player, Collector collector) {
        return ItemBuilder.from(Material.ENDER_EYE)
            .name(plugin.getMessage("visualiseRangeButtonTitle"))
            .lore(plugin.getMessage("visualiseRangeButtonLore"))
            .asGuiItem(event -> {
                if (!plugin.getConfigManager().getCollector().isAllowCollectorVisualisation()) {
                    player.sendMessage(plugin.getMessage("visualiseRangeDisabledInConfig"));
                    return;
                }

                plugin.getVisualizationService().toggle(player, new BoundaryVisualisation(collector));
                player.closeInventory();
            });
    }

    private GuiItem getTeleportButton(Player player, Collector collector) {
        return ItemBuilder.from(Material.ENDER_PEARL)
            .name(plugin.getMessage("manageCollectorTeleportName"))
            .lore(plugin.getMessage("manageCollectorTeleportLore"))
            .asGuiItem(event -> {
                player.teleport(collector.getLocation());
                player.closeInventory();
            });
    }

    // Linker Stick Retrieval Button
    private GuiItem getLinkerButton(Player player) {
        return ItemBuilder.from(Material.STICK)
            .name(plugin.getMessage("linkerStickButtonTitle"))
            .lore(plugin.getMessage("linkerStickButtonLore"))
            .glow(true)
            .asGuiItem(event -> {
                if (!plugin.getConfigManager().getCollector().isAllowLinkRetrieval()) {
                    player.sendMessage(plugin.getMessage("linkerRetrievalDisabled"));
                    return;
                }

                ItemStack linkerStick = plugin.getItemManager().getLinkerItem().create();

                // Add to inventory and handle leftovers
                var leftovers = player.getInventory().addItem(linkerStick);

                if (leftovers.isEmpty()) {
                    player.sendMessage(plugin.getMessage("linkerRetrieved"));
                } else {
                    player.sendMessage(plugin.getMessage("linkerRetrievalFailedFullInventory"));
                }

                player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
            });
    }

    // Collector stats button
    private GuiItem getStatsButton(Collector collector) {
        TagResolver[] placeholders = {
                Placeholder.unparsed("rate_second", collector.getStats().getItemsPerSecond().toString()),
                Placeholder.unparsed("rate_minute", collector.getStats().getItemsPerMinute().toString()),
        };

        return ItemBuilder.from(Material.GRINDSTONE)
            .name(plugin.getMessage("collectorStatusButtonTitle"))
            .lore(plugin.getMessage("collectorStatusButtonLore1", placeholders),
                    plugin.getMessage("collectorStatusButtonLore2", placeholders))
            .asGuiItem();
    }

    // Refresh menu button
    private GuiItem getRefreshButton(Player player, Collector collector) {
        return ItemBuilder.from(Material.CLOCK)
            .name(plugin.getMessage("refreshButtonTitle"))
            .asGuiItem(event -> open(player, collector, manageMode));
    }

    private GuiItem getBackButton(Player player) {
        return ItemBuilder.from(Material.PAPER)
            .name(Component.text("Back").color(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false))
            .lore(Component.text("Go back to menu").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
            .asGuiItem(event -> plugin.getGuiManager().openCollectorManagerMenu(player));
    }
}
