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
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.config.constants.Permissions;
import sambarfield.com.chunkingHopper.gui.BaseGui;
import sambarfield.com.chunkingHopper.gui.GuiContext;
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

    public void open(GuiContext ctx) {

        Gui gui = Gui.gui()
                .title(plugin.getMessage("mainMenuTitle", Placeholder.unparsed("collector_name", ctx.collector().getName())))
                .rows(6)
                .disableAllInteractions()
                .create();

        gui.getFiller().fillBottom(ItemBuilder.from(Material.BLACK_STAINED_GLASS_PANE).name(Component.empty()).asGuiItem());

        List<GuiItem> buttons = new ArrayList<>();

        if (plugin.getConfigManager().getCollector().isAllowUpgrades()) {
            buttons.add(getUpgradeButton(ctx));
        }

        buttons.add(getFilterButton(ctx));
        buttons.add(getLinkInfoButton(ctx));

        if (ctx.manageMode() && Permissions.TELEPORT.has(ctx.viewer())) {
            buttons.add(getTeleportButton(ctx));
        }

        if (!ctx.manageMode()) {
            buttons.add(getVisualiseButton(ctx));
            buttons.add(getLinkerButton(ctx));
        }

        buttons.add(getRenameButton(ctx));

        buttons.add(getStatsButton(ctx));

        // Space buttons out nicely
        addItemEveryOtherSlot(gui, 2, 9, buttons);
        addItemEveryOtherSlot(gui, 4, 9, buttons);

        gui.setItem(6, 8, getRefreshButton(ctx));

        if (ctx.manageMode()) {
            gui.setItem(6, 2, getBackButton(ctx));
        }

        gui.open(ctx.viewer());
    }

    private GuiItem getRenameButton(GuiContext ctx) {
        return ItemBuilder.from(Material.NAME_TAG)
            .name(plugin.getMessage("renameButtonTitle").decoration(TextDecoration.ITALIC, false))
            .lore(plugin.getMessage("renameButtonLore", Placeholder.unparsed("collector_name", ctx.collector().getName())))
            .asGuiItem(event -> new AnvilGUI.Builder()
                .onClose(stateSnapshot -> open(ctx))
                .onClick((slot, stateSnapshot) -> {
                    if (slot == AnvilGUI.Slot.OUTPUT) {
                        ctx.collector().setName(stateSnapshot.getText());

                        // Save & update index
                        plugin.getCollectorDao().save(ctx.collector());
                        plugin.getCollectorIndex().updateCollector(ctx.collector());

                        ctx.viewer().sendMessage(plugin.getMessage("renameSuccess", Placeholder.unparsed("new_name", stateSnapshot.getText())));

                        return List.of(AnvilGUI.ResponseAction.close());
                    }
                    return Collections.emptyList();
                })
                .text(ctx.collector().getName())
                .title("Rename Collector")
                .plugin(plugin)
                .open(ctx.viewer()));
    }

    // Upgrade Collector Button
    private GuiItem getUpgradeButton(GuiContext ctx) {
        boolean isMax = ctx.collector().getLevel() >= 2;
        int upgradeCost = plugin.getConfigManager().getCollector().getUpgradeCreditCost();

        return ItemBuilder.from(isMax ? Material.NETHER_STAR : Material.EMERALD)
            .name(plugin.getMessage(isMax ? "upgradeButtonTitleMaxed" : "upgradeButtonTitle"))
            .lore(plugin.getMessage("upgradeButtonLore", Placeholder.unparsed("range", isMax ? "3x3 Chunks" : "1x1 Chunk")),
                    !isMax ? plugin.getMessage("upgradeButtonLorePrice", Placeholder.unparsed("upgrade_cost", String.valueOf(upgradeCost))) : null)
            .asGuiItem(event -> handleUpgrade(ctx, isMax, upgradeCost));
    }

    private void handleUpgrade(GuiContext ctx, boolean isMax, int cost) {
        if (isMax) return;

        if (!Bukkit.getPluginManager().isPluginEnabled("PlayerPoints")) {
            ctx.viewer().sendMessage(plugin.getMessage("upgradesUnavailablePP"));
            return;
        }

        if (!plugin.getConfigManager().getCollector().isAllowUpgrades()) {
            ctx.viewer().sendMessage(plugin.getMessage("upgradesUnavailableConfig"));
            return;
        }

        boolean success = PlayerPoints.getInstance().getAPI().take(ctx.viewer().getUniqueId(), cost);
        if (!success) {
            ctx.viewer().sendMessage(plugin.getMessage("upgradeNotEnoughCredits"));
            return;
        }

        // Moved the Upgrading and PDC Logic to ItemManager
        plugin.getItemManager().getCollectorItem().upgradeInWorld(ctx.collector());
        ctx.viewer().sendMessage(plugin.getMessage("upgradeSuccess", Placeholder.unparsed("range", "3x3 Chunks")));

        // Refresh
        open(ctx);
    }

    // Collector Filter Button
    private GuiItem getFilterButton(GuiContext ctx) {
        return ItemBuilder.from(Material.HOPPER)
            .name(plugin.getMessage("itemFilterButton"))
            .lore(plugin.getMessage("itemFilterButtonLore",
                Placeholder.unparsed("filter_mode",
                    ctx.collector().getFilter().isWhitelist() ? "Whitelist" : "Blacklist")))
            .asGuiItem(event -> plugin.getGuiManager().openFilterMenu(ctx));
    }

    // Storage Link Status Button
    private GuiItem getLinkInfoButton(GuiContext ctx) {
        // Link Information
        Location linkedChest = ctx.collector().getLinkedChest();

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
    private GuiItem getVisualiseButton(GuiContext ctx) {
        return ItemBuilder.from(Material.ENDER_EYE)
            .name(plugin.getMessage("visualiseRangeButtonTitle"))
            .lore(plugin.getMessage("visualiseRangeButtonLore"))
            .asGuiItem(event -> {
                if (!plugin.getConfigManager().getCollector().isAllowCollectorVisualisation()) {
                    ctx.viewer().sendMessage(plugin.getMessage("visualiseRangeDisabledInConfig"));
                    return;
                }

                plugin.getVisualizationService().toggle(ctx.viewer(), new BoundaryVisualisation(ctx.collector()));
                ctx.viewer().closeInventory();
            });
    }

    private GuiItem getTeleportButton(GuiContext ctx) {
        return ItemBuilder.from(Material.ENDER_PEARL)
            .name(plugin.getMessage("manageCollectorTeleportName"))
            .lore(plugin.getMessage("manageCollectorTeleportLore"))
            .asGuiItem(event -> {
                ctx.viewer().teleport(ctx.collector().getLocation());
                ctx.viewer().closeInventory();
            });
    }

    // Linker Tool Retrieval Button
    private GuiItem getLinkerButton(GuiContext ctx) {
        return ItemBuilder.from(Material.WOODEN_HOE)
            .name(plugin.getMessage("linkerToolButtonTitle"))
            .lore(plugin.getMessage("linkerToolButtonLore"))
            .glow(true)
            .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_DESTROYS)
            .asGuiItem(event -> {
                if (!plugin.getConfigManager().getCollector().isAllowLinkRetrieval()) {
                    ctx.viewer().sendMessage(plugin.getMessage("linkerRetrievalDisabled"));
                    return;
                }

                ItemStack linkerTool = plugin.getItemManager().getLinkerItem().create();

                // Add to inventory and handle leftovers
                var leftovers = ctx.viewer().getInventory().addItem(linkerTool);

                if (leftovers.isEmpty()) {
                    ctx.viewer().sendMessage(plugin.getMessage("linkerRetrieved"));
                } else {
                    ctx.viewer().sendMessage(plugin.getMessage("linkerRetrievalFailedFullInventory"));
                }

                ctx.viewer().playSound(ctx.viewer().getLocation(), Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
            });
    }

    // Collector stats button
    private GuiItem getStatsButton(GuiContext ctx) {
        String ownerName = Bukkit.createProfile(ctx.collector().getOwner()).getName();

        TagResolver[] placeholders = {
                Placeholder.unparsed("rate_second", ctx.collector().getStats().getItemsPerSecond().toString()),
                Placeholder.unparsed("rate_minute", ctx.collector().getStats().getItemsPerMinute().toString()),
                Placeholder.unparsed("owner_name", ownerName != null ? ownerName : "Unknown"),
        };

        return ItemBuilder.from(Material.GRINDSTONE)
            .name(plugin.getMessage("collectorStatusButtonTitle"))
            .lore(plugin.getMessage("collectorStatusButtonLore1", placeholders),
                    plugin.getMessage("collectorStatusButtonLore2", placeholders),
                    plugin.getMessage("collectorStatusButtonLore3", placeholders))
            .asGuiItem();
    }

    // Refresh menu button
    private GuiItem getRefreshButton(GuiContext ctx) {
        return ItemBuilder.from(Material.CLOCK)
            .name(plugin.getMessage("refreshButtonTitle"))
            .asGuiItem(event -> open(ctx));
    }

    private GuiItem getBackButton(GuiContext ctx) {
        return ItemBuilder.from(Material.PAPER)
            .name(Component.text("Back").color(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false))
            .lore(Component.text("Go back to menu").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
            .asGuiItem(event -> plugin.getGuiManager().goBack(ctx.viewer()));
    }
}
