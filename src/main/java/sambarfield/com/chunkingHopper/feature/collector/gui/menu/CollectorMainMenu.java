package sambarfield.com.chunkingHopper.feature.collector.gui.menu;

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
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.core.constant.Permissions;
import sambarfield.com.chunkingHopper.feature.collector.gui.CollectorMenuContext;
import sambarfield.com.chunkingHopper.feature.collector.gui.CollectorMenuService;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorService;
import sambarfield.com.chunkingHopper.feature.linking.item.LinkerItem;
import sambarfield.com.chunkingHopper.feature.visualisation.VisualisationService;
import sambarfield.com.chunkingHopper.feature.visualisation.type.BoundaryVisualisation;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;
import sambarfield.com.chunkingHopper.infra.config.model.CollectorSettings;
import sambarfield.com.chunkingHopper.infra.config.model.MessageSettings;
import sambarfield.com.chunkingHopper.infra.gui.BaseGui;
import sambarfield.com.chunkingHopper.util.ChunkUtils;
import sambarfield.com.chunkingHopper.util.InventoryUtils;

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

    //TODO use key
    public void open(CollectorMenuContext ctx) {
        MessageSettings messages = configService.getConfig().messages();
        CollectorSettings settings = configService.getConfig().collector();

        Gui gui = Gui.gui()
                .title(messages.get("mainMenuTitle", Placeholder.unparsed("collector_name", ctx.collector().getName()))) //TODO use key
                .rows(6)
                .disableAllInteractions()
                .create();

        gui.getFiller().fillBottom(ItemBuilder.from(Material.BLACK_STAINED_GLASS_PANE).name(Component.empty()).asGuiItem());
        List<GuiItem> buttons = new ArrayList<>();

        if (settings.allowUpgrades()) {
            buttons.add(getUpgradeButton(ctx));
        }

        buttons.add(getFilterButton(ctx));
        buttons.add(getLinkInfoButton(ctx));

        if (ctx.manageMode() && Permissions.TELEPORT.has(ctx.viewer())) {
            buttons.add(getTeleportButton(ctx));
        }

        if (!ctx.manageMode() && settings.allowCollectorVisualisation()) {
            buttons.add(getVisualiseButton(ctx));
        }

        if (!ctx.manageMode()) {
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

    // TODO use keys + add italic false to rename button name
    // Rename collector button
    private GuiItem getRenameButton(CollectorMenuContext ctx) {
        MessageSettings messages = configService.getConfig().messages();

        return ItemBuilder.from(Material.NAME_TAG)
            .name(messages.get("renameButtonTitle"))
            .lore(messages.get("renameButtonLore", Placeholder.unparsed("collector_name", ctx.collector().getName())))
            .asGuiItem(event -> new AnvilGUI.Builder()
                .onClose(state -> open(ctx))
                .onClick((slot, state) -> {
                    if (slot == AnvilGUI.Slot.OUTPUT) {
                        ctx.collector().setName(state.getText());

                        collectorService.updateCollector(ctx.collector());
                        ctx.viewer().sendMessage(messages.get("renameSuccess", Placeholder.unparsed("new_name", state.getText())));

                        return List.of(AnvilGUI.ResponseAction.close());
                    }
                    return Collections.emptyList();
                })
                .text(ctx.collector().getName())
                .plugin(plugin)
                .open(ctx.viewer()));
    }

    // TODO use keys
    // Upgrade collector button
    private GuiItem getUpgradeButton(CollectorMenuContext ctx) {
        CollectorSettings settings = configService.getConfig().collector();
        MessageSettings messages = configService.getConfig().messages();

        boolean isMax = ctx.collector().getLevel() >= 2;
        int cost = settings.upgradeCreditCost();

        return ItemBuilder.from(isMax ? Material.NETHER_STAR : Material.EMERALD)
            .name(messages.get(isMax ? "upgradeButtonTitleMaxed" : "upgradeButtonTitle"))
            .lore(messages.get("upgradeButtonLore", Placeholder.unparsed("range", isMax ? "3x3 Chunks" : "1x1 Chunk")),
                    !isMax ? messages.get("upgradeButtonLorePrice", Placeholder.unparsed("upgrade_cost", String.valueOf(cost))) : null)
            .asGuiItem(event -> {
                boolean success = collectorService.handleUpgrade(ctx, isMax, cost);

                // Refresh GUI
                if (success) {
                    open(ctx);
                }
            });
    }

    // TODO use keys
    // Collector filter button
    private GuiItem getFilterButton(CollectorMenuContext ctx) {
        MessageSettings messages = configService.getConfig().messages();

        return ItemBuilder.from(Material.HOPPER)
            .name(messages.get("itemFilterButton"))
            .lore(messages.get("itemFilterButtonLore",
                Placeholder.unparsed("filter_mode",
                    ctx.collector().getFilter().isWhitelist() ? "Whitelist" : "Blacklist")))
            .asGuiItem(event -> menuService.openFilterMenu(ctx));
    }

    // TODO use keys
    // Storage Link Status Button
    private GuiItem getLinkInfoButton(CollectorMenuContext ctx) {
        MessageSettings messages = configService.getConfig().messages();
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
            .name(messages.get("linkedStorageButtonTitle", placeholders))
            .lore(messages.get("linkedStorageButtonLore1", placeholders),
                  messages.get("linkedStorageButtonLore2", placeholders))
            .asGuiItem();
    }

    // TODO use keys
    // Visualise Collector Range Button
    private GuiItem getVisualiseButton(CollectorMenuContext ctx) {
        MessageSettings messages = configService.getConfig().messages();

        return ItemBuilder.from(Material.ENDER_EYE)
            .name(messages.get("visualiseRangeButtonTitle"))
            .lore(messages.get("visualiseRangeButtonLore"))
            .asGuiItem(event -> {
                visualService.toggle(ctx.viewer(), new BoundaryVisualisation(ctx.collector()));
                ctx.viewer().closeInventory();
            });
    }

    // TODO use keys
    // Teleport button
    private GuiItem getTeleportButton(CollectorMenuContext ctx) {
        MessageSettings messages = configService.getConfig().messages();

        return ItemBuilder.from(Material.ENDER_PEARL)
            .name(messages.get("manageCollectorTeleportName"))
            .lore(messages.get("manageCollectorTeleportLore"))
            .asGuiItem(event -> {
                ctx.viewer().teleport(ctx.collector().getLocation());
                ctx.viewer().closeInventory();
            });
    }

    // TODO use keys
    // Linker Tool Retrieval Button
    private GuiItem getLinkerButton(CollectorMenuContext ctx) {
        MessageSettings messages = configService.getConfig().messages();

        return ItemBuilder.from(Material.WOODEN_HOE)
            .name(messages.get("linkerToolButtonTitle"))
            .lore(messages.get("linkerToolButtonLore"))
            .glow(true)
            .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_DESTROYS)
            .asGuiItem(event -> {
                if (!configService.getConfig().collector().allowLinkRetrieval()) {
                    ctx.viewer().sendMessage(messages.get("linkerRetrievalDisabled"));
                    return;
                }

                ItemStack linkerTool = linkerItem.create();

                // Add to inventory and handle leftovers
                HashMap<Integer, ItemStack> leftovers = ctx.viewer().getInventory().addItem(linkerTool);
                if (!leftovers.isEmpty()) {
                    ctx.viewer().sendMessage(messages.get("linkerRetrievalFailedFullInventory"));
                    return;
                }

                ctx.viewer().sendMessage(messages.get("linkerRetrieved"));
                ctx.viewer().playSound(ctx.viewer().getLocation(), Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
            });
    }

    // TODO use keys
    // Collector stats button
    private GuiItem getStatsButton(CollectorMenuContext ctx) {
        MessageSettings messages = configService.getConfig().messages();
        String ownerName = Bukkit.createProfile(ctx.collector().getOwner()).getName();

        TagResolver[] placeholders = {
                Placeholder.unparsed("rate_second", ctx.collector().getStats().getItemsPerSecond().toString()),
                Placeholder.unparsed("rate_minute", ctx.collector().getStats().getItemsPerMinute().toString()),
                Placeholder.unparsed("owner_name", ownerName != null ? ownerName : "Unknown"),
        };

        return ItemBuilder.from(Material.GRINDSTONE)
            .name(messages.get("collectorStatusButtonTitle"))
            .lore(messages.get("collectorStatusButtonLore1", placeholders),
                  messages.get("collectorStatusButtonLore2", placeholders),
                  messages.get("collectorStatusButtonLore3", placeholders))
            .asGuiItem();
    }

    // TODO use keys
    // Refresh menu button
    private GuiItem getRefreshButton(CollectorMenuContext ctx) {
        MessageSettings messages = configService.getConfig().messages();

        return ItemBuilder.from(Material.CLOCK)
                .name(messages.get("refreshButtonTitle"))
                .asGuiItem(event -> open(ctx));
    }

    private GuiItem getBackButton(CollectorMenuContext ctx) {
        return ItemBuilder.from(Material.PAPER)
                .name(Component.text("Back").color(NamedTextColor.WHITE))
                .lore(Component.text("Go back to menu").color(NamedTextColor.GRAY))
                .asGuiItem(event -> menuService.back(ctx.viewer()));
    }

}
