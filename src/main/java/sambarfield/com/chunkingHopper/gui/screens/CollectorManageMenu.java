package sambarfield.com.chunkingHopper.gui.screens;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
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
        Gui gui = Gui.gui()
                .title(plugin.getMessage("manageMenuTitle", Placeholder.unparsed("player_name", player.getName())))
                .rows(6)
                .disableAllInteractions()
                .create();

        addPlayerCollectors(gui, player);

        gui.open(player);
    }

    private void addPlayerCollectors(Gui gui, Player player) {
        Set<Collector> playerCollectors = plugin.getSpatialIndex().getByPlayer(player.getUniqueId());
        if (playerCollectors.isEmpty()) return;

        int slot = 0;
        for (Collector collector : playerCollectors) {
            gui.setItem(slot++,
                ItemBuilder.from(Material.HOPPER)
                    .name(plugin.getMessage("manageCollectorName", Placeholder.unparsed("collector_name", collector.getName())).decoration(TextDecoration.ITALIC, false))
                    .lore(
                        plugin.getMessage("manageCollectorLore",
                            Placeholder.unparsed("rate_second", collector.getStats().getItemsPerSecond().toString()),
                            Placeholder.unparsed("rate_minute", collector.getStats().getItemsPerMinute().toString()),
                            Placeholder.unparsed("level", collector.getLevel().toString())
                        ),
                        plugin.getMessage("manageCollectorLore2",
                            Placeholder.unparsed("rate_second", collector.getStats().getItemsPerSecond().toString()),
                            Placeholder.unparsed("rate_minute", collector.getStats().getItemsPerMinute().toString()),
                                Placeholder.unparsed("level", collector.getLevel().toString())
                        ),
                        plugin.getMessage("manageCollectorLore3",
                            Placeholder.unparsed("rate_second", collector.getStats().getItemsPerSecond().toString()),
                            Placeholder.unparsed("rate_minute", collector.getStats().getItemsPerMinute().toString()),
                                Placeholder.unparsed("level", collector.getLevel().toString())
                        )
                    )
                    .asGuiItem(event -> plugin.getGuiManager().openCollectorMenu(player, collector, true)));
        }
    }
}
