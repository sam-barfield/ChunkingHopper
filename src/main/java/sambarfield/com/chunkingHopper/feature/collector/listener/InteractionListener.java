package sambarfield.com.chunkingHopper.feature.collector.listener;

import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import sambarfield.com.chunkingHopper.core.model.Result;
import sambarfield.com.chunkingHopper.feature.collector.gui.CollectorMenuContext;
import sambarfield.com.chunkingHopper.feature.collector.gui.CollectorMenuService;
import sambarfield.com.chunkingHopper.feature.collector.item.CollectorItem;
import sambarfield.com.chunkingHopper.feature.collector.model.Collector;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorService;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;

import java.util.UUID;

public class InteractionListener implements Listener {

    private final CollectorService collectorService;
    private final ConfigurationService configService;
    private final CollectorItem collectorItem;
    private final CollectorMenuService menuService;

    public InteractionListener(CollectorService collectorService, ConfigurationService configService,
                               CollectorItem collectorItem, CollectorMenuService menuService) {
        this.collectorService = collectorService;
        this.configService = configService;
        this.collectorItem = collectorItem;
        this.menuService = menuService;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND)
            return;

        Block block = event.getClickedBlock();
        if (block == null || event.getAction() != Action.RIGHT_CLICK_BLOCK)
            return;

        Player player = event.getPlayer();
        if (!player.isSneaking())
            return;

        if (block.getState() instanceof TileState state) {
            UUID id = collectorItem.getCollectorUuidFromState(state);
            if (id == null)
                return;

            event.setCancelled(true);

            Collector collector = collectorService.getIndex().getById(id);

            if (collector == null) {
                player.sendMessage(configService.getMessages().collector().dataMissing());
                return;
            }

            Result result = collectorService.canAccess(player, collector);
            if (!result.allowed()) {
                player.sendMessage(result.reason());
            } else {
                menuService.openMainMenu(CollectorMenuContext.start(player, collector));
            }
        }
    }
}
