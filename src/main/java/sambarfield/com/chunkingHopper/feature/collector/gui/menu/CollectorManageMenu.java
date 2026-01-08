package sambarfield.com.chunkingHopper.feature.collector.gui.menu;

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
import sambarfield.com.chunkingHopper.feature.collector.gui.CollectorMenuContext;
import sambarfield.com.chunkingHopper.feature.collector.gui.CollectorMenuService;
import sambarfield.com.chunkingHopper.feature.collector.model.Collector;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorService;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;
import sambarfield.com.chunkingHopper.infra.config.model.MessageSettings;
import sambarfield.com.chunkingHopper.infra.gui.BaseGui;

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

    // TODO use keys
    public void open(CollectorMenuContext ctx) {
        MessageSettings messages = configService.getConfig().messages();

        PaginatedGui gui = Gui.paginated()
                .title(messages.get("manageMenuTitle", Placeholder.unparsed("player_name", ctx.target().getName())))
                .rows(6)
                .pageSize(45)
                .disableAllInteractions()
                .create();

        addPlayerCollectors(gui, ctx);
        addNavigation(gui);

        gui.open(ctx.viewer());
    }

    // TODO use keys
    private void addPlayerCollectors(PaginatedGui gui, CollectorMenuContext ctx) {
        MessageSettings messages = configService.getConfig().messages();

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

            // TODO decoration into config
            // TODO add config for collect failed storage full
            gui.addItem(
                ItemBuilder.from(collector.isFullOnLastPickup() ? Material.FURNACE_MINECART : Material.HOPPER_MINECART)
                    .name(messages.get("manageCollectorName", Placeholder.unparsed("collector_name", collector.getName())).decoration(TextDecoration.ITALIC, false))
                    .lore(
                        messages.get("manageCollectorLore", placeholders),
                        messages.get("manageCollectorLore2", placeholders),
                        messages.get("manageCollectorLore3", placeholders),
                        messages.get("manageCollectorLore4", placeholders),
                        collector.isFullOnLastPickup() ? Component.text("Collect Failed - Storage Full").color(NamedTextColor.RED).decoration(TextDecoration.ITALIC, false) : null
                    )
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
