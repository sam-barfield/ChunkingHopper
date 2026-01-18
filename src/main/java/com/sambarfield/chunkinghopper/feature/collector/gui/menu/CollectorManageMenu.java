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
import dev.triumphteam.gui.guis.PaginatedGui;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import com.sambarfield.chunkinghopper.feature.collector.gui.CollectorMenuContext;
import com.sambarfield.chunkinghopper.feature.collector.gui.CollectorMenuService;
import com.sambarfield.chunkinghopper.feature.collector.model.Collector;
import com.sambarfield.chunkinghopper.feature.collector.service.CollectorService;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;
import com.sambarfield.chunkinghopper.infra.gui.BaseGui;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class CollectorManageMenu extends BaseGui {

    private final ConfigurationService configService;
    private final CollectorService collectorService;
    private final CollectorMenuService menuService;

    public CollectorManageMenu(ConfigurationService configService, CollectorService collectorService, CollectorMenuService menuService) {
        this.configService = configService;
        this.collectorService = collectorService;
        this.menuService = menuService;
    }

    public void open(CollectorMenuContext ctx) {
        PaginatedGui gui = Gui.paginated()
                .title(configService.parse(configService.getMessages().collector().menu().manageMenu().title(), Placeholder.unparsed("player_name", ctx.target().getName())))
                .rows(6)
                .pageSize(45)
                .disableAllInteractions()
                .create();

        addPlayerCollectors(gui, ctx);
        addNavigation(gui);

        gui.open(ctx.viewer());
    }

    private void addPlayerCollectors(PaginatedGui gui, CollectorMenuContext ctx) {
        Set<Collector> targetCollectors = collectorService.getIndex().getByPlayer(ctx.target().getUniqueId());
        if (targetCollectors.isEmpty()) return;

        for (Collector collector : targetCollectors) {
            TagResolver[] placeholders = {
                    Placeholder.unparsed("rate_second", collector.getStats().getItemsPerSecond().toString()),
                    Placeholder.unparsed("rate_minute", collector.getStats().getItemsPerMinute().toString()),
                    Placeholder.unparsed("level", collector.getLevel().toString()),
                    Placeholder.unparsed("location", String.format("%s, %s, %s",
                            collector.getLocation().getBlockX(),
                            collector.getLocation().getBlockY(),
                            collector.getLocation().getBlockZ())
                    )
            };

            List<String> lore = new ArrayList<>(configService.getMessages().collector().menu().manageMenu().manageCollectorButton().lore());
            if (collector.isFullOnLastPickup()) {
                lore.add(configService.getMessages().collector().menu().manageMenu().manageCollectorButton().failedFull());
            }

            gui.addItem(
                    ItemBuilder.from(collector.isFullOnLastPickup() ? Material.FURNACE_MINECART : Material.HOPPER_MINECART)
                            .name(configService.parse(configService.getMessages().collector().menu().manageMenu().manageCollectorButton().title(), Placeholder.unparsed("collector_name", collector.getName())))
                            .lore(configService.parseList(lore, placeholders))
                            .asGuiItem(event -> menuService.openMainMenu(ctx.forCollector(collector)))
            );
        }
    }

    private void addNavigation(PaginatedGui gui) {
        GuiItem fillerItem = ItemBuilder.from(Material.GRAY_STAINED_GLASS_PANE).name(Component.empty()).asGuiItem();

        for (int col = 1; col <= 9; col++) {
            // Skip buttons
            if (col == 3 || col == 5 || col == 7) continue;
            gui.setItem(6, col, fillerItem);
        }

        // Previous page
        gui.setItem(6, 3, ItemBuilder.from(Material.PAPER)
                .name(Component.text("Previous").color(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false))
                .lore(Component.text("Page " + gui.getPrevPageNum()).color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
                .asGuiItem(event -> {
                    if (gui.previous()) {
                        addNavigation(gui);
                        gui.update();
                    }
                }));

        // Page number
        gui.setItem(6, 5, ItemBuilder.from(Material.BOOK)
                .name(Component.text("Page " + gui.getCurrentPageNum() + "/" + Math.max(1, gui.getPagesNum())).color(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false))
                .lore(Component.text(gui.getPageItems().size() + " items").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
                .asGuiItem());

        // Next page
        gui.setItem(6, 7, ItemBuilder.from(Material.PAPER)
                .name(Component.text("Next").color(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false))
                .lore(Component.text("Page " + gui.getNextPageNum()).color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
                .asGuiItem(event -> {
                    if (gui.next()) {
                        addNavigation(gui);
                        gui.update();
                    }
                }));
    }
}
