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
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import com.sambarfield.chunkinghopper.feature.collector.gui.CollectorMenuContext;
import com.sambarfield.chunkinghopper.feature.collector.gui.CollectorMenuService;
import com.sambarfield.chunkinghopper.feature.collector.item.CollectorItem;
import com.sambarfield.chunkinghopper.feature.collector.model.Collector;
import com.sambarfield.chunkinghopper.feature.collector.service.CollectorService;
import com.sambarfield.chunkinghopper.feature.linking.item.LinkerItem;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;
import com.sambarfield.chunkinghopper.infra.gui.BaseGui;

public class CollectorFilterMenu extends BaseGui {

    private final ConfigurationService configService;
    private final CollectorService collectorService;
    private final CollectorMenuService menuService;
    private final CollectorItem collectorItemFactory;
    private final LinkerItem linkerItemFactory;

    public CollectorFilterMenu(ConfigurationService configService, CollectorService collectorService,
                               CollectorMenuService menuService, CollectorItem collectorItemFactory,
                               LinkerItem linkerItemFactory) {
        this.configService = configService;
        this.collectorService = collectorService;
        this.menuService = menuService;
        this.collectorItemFactory = collectorItemFactory;
        this.linkerItemFactory = linkerItemFactory;
    }

    public void open(CollectorMenuContext ctx) {
        String mode = ctx.collector().getFilter().isWhitelist() ? "Whitelist" : "Blacklist";

        Gui gui = Gui.gui()
                .title(configService.parse(configService.getMessages().collector().menu().filterMenu().title(), Placeholder.unparsed("filter_mode", mode)))
                .rows(6)
                .disableAllInteractions()
                .create();

        refreshItems(gui, ctx.collector());

        // Control Row
        GuiItem fillerItem = ctx.collector().getFilter().isWhitelist()
                ? ItemBuilder.from(Material.WHITE_STAINED_GLASS_PANE).name(Component.empty()).asGuiItem()
                : ItemBuilder.from(Material.BLACK_STAINED_GLASS_PANE).name(Component.empty()).asGuiItem();

        gui.getFiller().fillBottom(fillerItem);

        // Toggle Mode
        gui.setItem(6, 5, ItemBuilder.from(ctx.collector().getFilter().isWhitelist() ? Material.WHITE_CONCRETE : Material.BLACK_CONCRETE)
                .name(configService.parse(configService.getMessages().collector().menu().filterMenu().modeButton().title(), Placeholder.unparsed("filter_mode", mode)))
                .asGuiItem(event -> {
                    ctx.collector().getFilter().setWhitelist(!ctx.collector().getFilter().isWhitelist());
                    collectorService.updateCollector(ctx.collector());
                    // Since we expect the title to change, we need to reopen the gui
                    open(ctx);
                }));

        // Back Button
        gui.setItem(6, 2, ItemBuilder.from(Material.PAPER)
                .name(Component.text("Back").color(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false))
                .lore(Component.text("Go back to menu").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
                .asGuiItem(event -> menuService.back(ctx.viewer()))
        );

        // Handle Player Inventory Clicks
        gui.setPlayerInventoryAction(event -> {
            // Cancel the default event to avoid item loss or duplication
            event.setCancelled(true);

            // Add the item straight to the filter, without a need for dragging or shift clicking by the player.
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType().isAir()) return;

            addFilterItem(ctx.viewer(), ctx.collector(), clicked, gui);
        });

        gui.open(ctx.viewer());
    }

    private void addFilterItem(Player player, Collector collector, ItemStack item, Gui gui) {
        // Prevent filtering the tools
        if (collectorItemFactory.isInstance(item)
                || linkerItemFactory.isInstance(item)) {
            player.sendMessage(configService.getMessages().collector().menu().filterMenu().invalidFilterItem());
            return;
        }

        // Check if already in filter
        boolean exists = collector.getFilter().getItems().stream().anyMatch(i -> i.isSimilar(item));
        if (exists) return;

        // Filter is full
        if (collector.getFilter().getItems().size() >= 45) {
            player.sendMessage(configService.getMessages().collector().menu().filterMenu().filterIsFull());
            return;
        }

        ItemStack virtual = item.clone();
        virtual.setAmount(1);

        // Check if already in filter, and if not add it, then refresh the filter inventory
        if (collector.getFilter().getItems().stream().noneMatch(i -> i.isSimilar(virtual))) {
            collectorService.addToFilter(collector, virtual);
            refreshItems(gui, collector);
        }
    }

    // Clear the gui top inventory and add items from the collector filter. With removal handler.
    private void refreshItems(Gui gui, Collector collector) {
        // Clear the filter slots
        for (int i = 0; i < 45; i++) gui.removeItem(i);

        int slot = 0;
        for (ItemStack item : collector.getFilter().getItems()) {
            gui.setItem(slot++, ItemBuilder.from(item).asGuiItem(event -> {
                collectorService.removeFromFilter(collector, item);
                refreshItems(gui, collector);
            }));
        }
        gui.update();
    }
}
