/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.gui.menu;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.wesjd.anvilgui.AnvilGUI;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import com.sambarfield.chunkinghopper.core.ChunkingHopper;
import com.sambarfield.chunkinghopper.core.constant.Permissions;
import com.sambarfield.chunkinghopper.feature.collector.gui.CollectorMenuContext;
import com.sambarfield.chunkinghopper.feature.collector.gui.CollectorMenuService;
import com.sambarfield.chunkinghopper.feature.collector.service.CollectorService;
import com.sambarfield.chunkinghopper.feature.effects.VisualisationService;
import com.sambarfield.chunkinghopper.feature.effects.type.BoundaryVisualisation;
import com.sambarfield.chunkinghopper.feature.linking.item.LinkerItem;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;
import com.sambarfield.chunkinghopper.infra.gui.BaseGui;
import com.sambarfield.chunkinghopper.util.ChunkUtils;
import com.sambarfield.chunkinghopper.util.InventoryUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class CollectorMainMenu extends BaseGui {

    private final ConfigurationService configService;
    private final CollectorService collectorService;
    private final VisualisationService visualService;
    private final CollectorMenuService menuService;
    private final LinkerItem linkerItem;
    private final ChunkingHopper plugin;

    public CollectorMainMenu(ConfigurationService configService, CollectorService collectorService,
                             VisualisationService visualService, CollectorMenuService menuService,
                             LinkerItem linkerItem, ChunkingHopper plugin) {
        this.configService = configService;
        this.collectorService = collectorService;
        this.visualService = visualService;
        this.menuService = menuService;
        this.linkerItem = linkerItem;
        this.plugin = plugin;
    }

    public void open(CollectorMenuContext ctx) {
        Gui gui = Gui.gui()
                .title(configService.parse(configService.getMessages().collector().menu().mainMenu().title(), Placeholder.unparsed("collector_name", ctx.collector().getName())))
                .rows(6)
                .disableAllInteractions()
                .create();

        gui.getFiller().fillBottom(ItemBuilder.from(Material.BLACK_STAINED_GLASS_PANE).name(Component.empty()).asGuiItem());
        List<GuiItem> buttons = new ArrayList<>();

        if (configService.getConfig().collector().upgrades().allowUpgrades()) {
            buttons.add(getUpgradeButton(ctx));
        }

        buttons.add(getFilterButton(ctx));
        buttons.add(getLinkInfoButton(ctx));

        if (ctx.manageMode() && Permissions.TELEPORT.has(ctx.viewer())) {
            buttons.add(getTeleportButton(ctx));
        }

        if (!ctx.manageMode() && configService.getConfig().visualisation().allowCollectorVisualisation()) {
            buttons.add(getVisualiseButton(ctx));
        }

        if (!ctx.manageMode()) {
            buttons.add(getLinkerButton(ctx));
        }

        buttons.add(getRenameButton(ctx));
        buttons.add(getStatsButton(ctx));
        buttons.add(getRedstoneSensitivityButton(ctx));

        // Space buttons out nicely
        addItemEveryOtherSlot(gui, 2, 9, buttons);
        addItemEveryOtherSlot(gui, 4, 9, buttons);

        gui.setItem(6, 8, getRefreshButton(ctx));

        if (ctx.manageMode()) {
            gui.setItem(6, 2, getBackButton(ctx));
        }

        gui.open(ctx.viewer());
    }

    // Rename collector button
    private GuiItem getRenameButton(CollectorMenuContext ctx) {
        return ItemBuilder.from(Material.NAME_TAG)
                .name(configService.getMessages().collector().menu().mainMenu().renameButton().title())
                .lore(configService.parseList(configService.getMessages().collector().menu().mainMenu().renameButton().lore(),
                        Placeholder.unparsed("collector_name", ctx.collector().getName())))
                .asGuiItem(event -> new AnvilGUI.Builder()
                        .onClose(state -> open(ctx))
                        .onClick((slot, state) -> {
                            if (slot == AnvilGUI.Slot.OUTPUT) {
                                ctx.collector().setName(state.getText());

                                collectorService.updateCollector(ctx.collector());
                                ctx.viewer().sendMessage(configService.parse(configService.getMessages().collector().menu().mainMenu().renameButton().success(), Placeholder.unparsed("new_name", state.getText())));

                                return List.of(AnvilGUI.ResponseAction.close());
                            }
                            return Collections.emptyList();
                        })
                        .text(ctx.collector().getName())
                        .plugin(plugin)
                        .open(ctx.viewer()));
    }

    // Upgrade collector button
    private GuiItem getUpgradeButton(CollectorMenuContext ctx) {
        boolean isMax = ctx.collector().getLevel() >= 2;
        int cost = configService.getConfig().collector().upgrades().upgradeCreditCost();

        TagResolver[] placeholders = {
                Placeholder.unparsed("range", isMax ? "3x3 Chunks" : "1x1 Chunk"),
                Placeholder.unparsed("upgrade_cost", String.valueOf(cost))
        };

        // Note: Ensure to create a copy rather than reference the model, or we'll remove items from the model.
        List<String> upgradeLore = new ArrayList<>(configService.getMessages().collector().menu().mainMenu().upgradeButton().lore());
        if (isMax && !upgradeLore.isEmpty()) {
            upgradeLore.removeLast();
        }

        return ItemBuilder.from(isMax ? Material.NETHER_STAR : Material.EMERALD)
                .name(isMax ? configService.getMessages().collector().menu().mainMenu().upgradeButton().titleMax()
                        : configService.getMessages().collector().menu().mainMenu().upgradeButton().title())
                .lore(configService.parseList(upgradeLore, placeholders))
                .asGuiItem(event -> {
                    boolean success = collectorService.handleUpgrade(ctx, isMax, cost);

                    // Refresh GUI
                    if (success) {
                        open(ctx);
                    }
                });
    }

    // Collector filter button
    private GuiItem getFilterButton(CollectorMenuContext ctx) {
        return ItemBuilder.from(Material.HOPPER)
                .name(configService.parse(configService.getMessages().collector().menu().mainMenu().filterButton().title()))
                .lore(configService.parseList(configService.getMessages().collector().menu().mainMenu().filterButton().lore(),
                        Placeholder.unparsed("filter_mode", ctx.collector().getFilter().isWhitelist() ? "Whitelist" : "Blacklist")))
                .asGuiItem(event -> menuService.openFilterMenu(ctx));
    }

    // Storage Link Status Button
    private GuiItem getLinkInfoButton(CollectorMenuContext ctx) {
        Location linkedChest = ctx.collector().getLinkedChest();

        String chestLocation = linkedChest == null ? "None"
                : linkedChest.getBlockX() + ", " + linkedChest.getBlockY() + ", " + linkedChest.getBlockZ();

        // Safely load chest chunk and fetch its inventory
        Inventory linkedChestInventory = null;
        if (linkedChest != null && linkedChest.isWorldLoaded()) {
            try (ChunkUtils.ChunkTicket ticket = new ChunkUtils.ChunkTicket(linkedChest, plugin)) {
                if (ticket.isLoaded()) {
                    if (linkedChest.getBlock().getState() instanceof Container container) {
                        linkedChestInventory = container.getInventory();
                    } else {
                        // If the storage link is not a container, then it's been deleted/replaced
                        ctx.collector().setLinkedChest(null);
                        collectorService.updateCollector(ctx.collector());
                    }
                }
            }
        }

        String chestFullness = linkedChestInventory == null ? "--" : InventoryUtils.getInventoryFullnessString(linkedChestInventory);

        TagResolver[] placeholders = {
                Placeholder.unparsed("storage_location", chestLocation),
                Placeholder.unparsed("storage_fullness", chestFullness),
        };

        return ItemBuilder.from(Material.CHEST)
                .name(configService.parse(configService.getMessages().collector().menu().mainMenu().storageLinkButton().title(), placeholders))
                .lore(configService.parseList(configService.getMessages().collector().menu().mainMenu().storageLinkButton().lore(), placeholders))
                .asGuiItem();
    }

    // Visualise Collector Range Button
    private GuiItem getVisualiseButton(CollectorMenuContext ctx) {
        return ItemBuilder.from(Material.ENDER_EYE)
                .name(configService.parse(configService.getMessages().collector().menu().mainMenu().visualiseButton().title()))
                .lore(configService.parseList(configService.getMessages().collector().menu().mainMenu().visualiseButton().lore()))
                .asGuiItem(event -> {
                    visualService.toggle(ctx.viewer(), new BoundaryVisualisation(ctx.collector()));
                    ctx.viewer().closeInventory();
                });
    }

    // Teleport button
    private GuiItem getTeleportButton(CollectorMenuContext ctx) {
        return ItemBuilder.from(Material.ENDER_PEARL)
                .name(configService.parse(configService.getMessages().collector().menu().mainMenu().teleportButton().title()))
                .lore(configService.parseList(configService.getMessages().collector().menu().mainMenu().teleportButton().lore()))
                .asGuiItem(event -> {
                    ctx.viewer().teleport(ctx.collector().getLocation());
                    ctx.viewer().closeInventory();
                });
    }

    // TODO move into feature/linker (to do when add filter hopper)
    // Linker Tool Retrieval Button
    private GuiItem getLinkerButton(CollectorMenuContext ctx) {
        return ItemBuilder.from(Material.WOODEN_HOE)
                .name(configService.getMessages().linking().toolButton().title())
                .lore(configService.getMessages().linking().toolButton().lore())
                .glow(true)
                .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_DESTROYS)
                .asGuiItem(event -> {
                    if (!configService.getConfig().linking().limits().allowLinkerRetrieval()) {
                        ctx.viewer().sendMessage(configService.getMessages().linking().toolButton().disabled());
                        return;
                    }

                    ItemStack linkerTool = linkerItem.create();

                    // Don't give one if they already have one
                    if (linkerItem.hasLinker(ctx.viewer())) {
                        ctx.viewer().sendMessage(configService.getMessages().linking().toolButton().retrievalFailedDuplicate());
                        return;
                    }

                    // Add to inventory and handle leftovers
                    HashMap<Integer, ItemStack> leftovers = ctx.viewer().getInventory().addItem(linkerTool);
                    if (!leftovers.isEmpty()) {
                        ctx.viewer().sendMessage(configService.getMessages().linking().toolButton().retrievalFailedFullInv());
                        return;
                    }

                    ctx.viewer().sendMessage(configService.getMessages().linking().toolButton().retrieved());
                    ctx.viewer().playSound(ctx.viewer().getLocation(), Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
                });
    }

    // Collector stats button
    private GuiItem getStatsButton(CollectorMenuContext ctx) {
        String ownerName = Bukkit.createProfile(ctx.collector().getOwner()).getName();

        TagResolver[] placeholders = {
                Placeholder.unparsed("rate_second", ctx.collector().getStats().getItemsPerSecond().toString()),
                Placeholder.unparsed("rate_minute", ctx.collector().getStats().getItemsPerMinute().toString()),
                Placeholder.unparsed("owner_name", ownerName != null ? ownerName : "Unknown"),
        };

        return ItemBuilder.from(Material.GRINDSTONE)
                .name(configService.parse(configService.getMessages().collector().menu().mainMenu().statusButton().title(), placeholders))
                .lore(configService.parseList(configService.getMessages().collector().menu().mainMenu().statusButton().lore(), placeholders))
                .asGuiItem();
    }

    // Redstone sensitivity button
    private GuiItem getRedstoneSensitivityButton(CollectorMenuContext ctx) {
        return ItemBuilder.from(Material.REDSTONE_TORCH)
                .name(configService.parse(configService.getMessages().collector().menu().mainMenu().redstoneButton().title()))
                .lore(configService.parseList(configService.getMessages().collector().menu().mainMenu().redstoneButton().lore(),
                        Placeholder.parsed("redstone_control", ctx.collector().isRedstoneSensitive() ? "<green>Enabled" : "<red>Disabled")))
                .asGuiItem(event -> {
                    ctx.collector().setRedstoneSensitive(!ctx.collector().isRedstoneSensitive());
                    collectorService.updateCollector(ctx.collector());
                    open(ctx);
                });
    }

    // Refresh menu button
    private GuiItem getRefreshButton(CollectorMenuContext ctx) {
        return ItemBuilder.from(Material.CLOCK)
                .name(configService.parse(configService.getMessages().collector().menu().shared().refreshButton().title()))
                .asGuiItem(event -> open(ctx));
    }

    private GuiItem getBackButton(CollectorMenuContext ctx) {
        return ItemBuilder.from(Material.PAPER)
                .name(Component.text("Back").color(NamedTextColor.WHITE))
                .lore(Component.text("Go back to menu").color(NamedTextColor.GRAY))
                .asGuiItem(event -> menuService.back(ctx.viewer()));
    }

}
