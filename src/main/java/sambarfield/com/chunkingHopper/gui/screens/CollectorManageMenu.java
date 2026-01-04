package sambarfield.com.chunkingHopper.gui.screens;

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
import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.gui.BaseGui;
import sambarfield.com.chunkingHopper.model.Collector;

import java.util.Set;

public class CollectorManageMenu extends BaseGui {

    public CollectorManageMenu(ChunkingHopper plugin) {
        super(plugin);
    }

    public void open(Player player) {
        PaginatedGui gui = Gui.paginated()
                .title(plugin.getMessage("manageMenuTitle", Placeholder.unparsed("player_name", player.getName())))
                .rows(6)
                .pageSize(45)
                .disableAllInteractions()
                .create();

        addPlayerCollectors(gui, player);
        addNavigation(gui);

        gui.open(player);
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

    private void addPlayerCollectors(PaginatedGui gui, Player player) {
        Set<Collector> playerCollectors = plugin.getCollectorIndex().getByPlayer(player.getUniqueId());
        if (playerCollectors.isEmpty()) return;

        for (Collector collector : playerCollectors) {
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

            gui.addItem(
                ItemBuilder.from(collector.isFullOnLastPickup() ? Material.FURNACE_MINECART : Material.HOPPER_MINECART)
                    .name(plugin.getMessage("manageCollectorName", Placeholder.unparsed("collector_name", collector.getName())).decoration(TextDecoration.ITALIC, false))
                    .lore(
                        plugin.getMessage("manageCollectorLore", placeholders),
                        plugin.getMessage("manageCollectorLore2", placeholders),
                        plugin.getMessage("manageCollectorLore3", placeholders),
                        plugin.getMessage("manageCollectorLore4", placeholders),
                        collector.isFullOnLastPickup() ? Component.text("Collect Failed - Storage Full").color(NamedTextColor.RED).decoration(TextDecoration.ITALIC, false) : null
                    )
                    .asGuiItem(event -> plugin.getGuiManager().openCollectorMenu(player, collector, true))
            );
        }
    }
}
