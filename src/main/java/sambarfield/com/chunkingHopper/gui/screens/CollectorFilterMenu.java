package sambarfield.com.chunkingHopper.gui.screens;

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
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.gui.BaseGui;
import sambarfield.com.chunkingHopper.model.Collector;

public class CollectorFilterMenu extends BaseGui {

    public CollectorFilterMenu(ChunkingHopper plugin) {
        super(plugin);
    }

    public void open(Player player, Collector collector, boolean isManage) {
        String mode = collector.getFilter().isWhitelist() ? "Whitelist" : "Blacklist";

        Gui gui = Gui.gui()
                .title(plugin.getMessage("itemFilterMenuTitle", Placeholder.unparsed("filter_mode", mode)))
                .rows(6)
                .disableAllInteractions()
                .create();

        refreshItems(gui, collector);

        // Control Row
        GuiItem fillerItem = collector.getFilter().isWhitelist()
                ? ItemBuilder.from(Material.WHITE_STAINED_GLASS_PANE).name(Component.empty()).asGuiItem()
                : ItemBuilder.from(Material.BLACK_STAINED_GLASS_PANE).name(Component.empty()).asGuiItem();

        gui.getFiller().fillBottom(fillerItem);

        // Toggle Mode
        gui.setItem(6, 5, ItemBuilder.from(collector.getFilter().isWhitelist() ? Material.WHITE_CONCRETE : Material.BLACK_CONCRETE)
                .name(plugin.getMessage("itemFilterModeButtonTitle", Placeholder.unparsed("filter_mode", mode)))
                .asGuiItem(event -> {
                    collector.getFilter().setWhitelist(!collector.getFilter().isWhitelist());
                    plugin.getCollectorDao().save(collector);
                    // Since we expect the title to change, we need to reopen the gui
                    open(player, collector, isManage);
                }));

        // Back Button
        gui.setItem(6, 2, ItemBuilder.from(Material.PAPER)
                .name(Component.text("Back").color(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false))
                .lore(Component.text("Go back to menu").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
                .asGuiItem(event -> {
                    plugin.getGuiManager().openCollectorMenu(player, collector, isManage);
                })
        );

        // Handle Player Inventory Clicks
        gui.setPlayerInventoryAction(event -> {
            // Cancel the default event to avoid item loss or duplication
            event.setCancelled(true);

            // Add the item straight to the filter, without a need for dragging or shift clicking by the player.
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType().isAir()) return;

            addFilterItem(player, collector, clicked, gui);
        });

        gui.open(player);
    }

    private void addFilterItem(Player player, Collector collector, ItemStack item, Gui gui) {
        // Prevent filtering the tools
        if (plugin.getItemManager().getCollectorItem().isInstance(item)
                || plugin.getItemManager().getLinkerItem().isInstance(item)) {
            player.sendMessage(plugin.getMessage("invalidFilterItem"));
            return;
        }

        // Check if already in filter
        boolean exists = collector.getFilter().getItems().stream().anyMatch(i -> i.isSimilar(item));
        if (exists) return;

        // Filter is full
        if (collector.getFilter().getItems().size() >= 45) {
            player.sendMessage(plugin.getMessage("filterIsFull"));
            return;
        }

        ItemStack virtual = item.clone();
        virtual.setAmount(1);

        // Check if already in filter, and if not add it, then refresh the filter inventory
        if (collector.getFilter().getItems().stream().noneMatch(i -> i.isSimilar(virtual))) {
            collector.getFilter().getItems().add(virtual);
            plugin.getCollectorDao().save(collector);
            refreshItems(gui, collector);
        }
    }

    // Clear the gui top inventory and add items from the collector filter. With removal handler.
    private void refreshItems(Gui gui, Collector collector) {
        for (int i = 0; i < 45; i++) gui.removeItem(i);

        int slot = 0;
        for (ItemStack item : collector.getFilter().getItems()) {
            gui.setItem(slot++, ItemBuilder.from(item).asGuiItem(event -> {
                collector.getFilter().getItems().remove(item);
                plugin.getCollectorDao().save(collector);
                refreshItems(gui, collector);
            }));
        }
        gui.update();
    }
}