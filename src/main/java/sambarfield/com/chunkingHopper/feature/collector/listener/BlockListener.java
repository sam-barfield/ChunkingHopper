package sambarfield.com.chunkingHopper.feature.collector.listener;

import org.bukkit.block.TileState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import sambarfield.com.chunkingHopper.core.constant.Permissions;
import sambarfield.com.chunkingHopper.core.model.AccessResult;
import sambarfield.com.chunkingHopper.feature.collector.item.CollectorItem;
import sambarfield.com.chunkingHopper.feature.collector.model.ChunkKey;
import sambarfield.com.chunkingHopper.feature.collector.model.Collector;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorService;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;
import sambarfield.com.chunkingHopper.infra.config.model.MessageSettings;

import java.util.UUID;

public class BlockListener implements Listener {

    private final CollectorService collectorService;
    private final ConfigurationService configService;
    private final CollectorItem collectorItemFactory;

    public BlockListener(CollectorService collectorService, ConfigurationService configService,
                         CollectorItem collectorItemFactory) {
        this.collectorService = collectorService;
        this.configService = configService;
        this.collectorItemFactory = collectorItemFactory;
    }

    // It shouldn't be necessary to check permissions here, since the event would've been cancelled.
    @EventHandler(priority = EventPriority.LOW)
    public void onPlace(BlockPlaceEvent event) {
        ItemStack itemUsed = event.getItemInHand();
        if (!collectorItemFactory.isInstance(itemUsed))
            return;

        MessageSettings messages = configService.getConfig().messages();

        // Check if anymore collectors can be placed in that chunk
        int collectors = collectorService.getIndex().getCollectorsInChunk(ChunkKey.from(event.getBlockPlaced().getChunk())).size();
        if (collectors >= configService.getConfig().collector().maxCollectorsPerChunk()) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(messages.get("maxCollectorsPerChunk")); //TODO use key
            return;
        }

        // Check if the player has exceeded their collector limit
        int playerCollectors = collectorService.getIndex().getByPlayer(event.getPlayer().getUniqueId()).size();
        int defaultLimit = configService.getConfig().collector().defaultCollectorsLimit();
        int permissableLimit = Permissions.MAX_COLLECTORS.getLimit(event.getPlayer(), defaultLimit);

        if (playerCollectors >= permissableLimit) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(messages.get("maxCollectorsPerPlayer")); //TODO use key
            return;
        }

        // Place collector
        UUID id = UUID.randomUUID();
        Collector collector = new Collector(id, event.getPlayer().getUniqueId(), event.getBlockPlaced().getLocation());
        int level = collectorItemFactory.getLevel(itemUsed);
        collector.setLevel(level);

        collectorService.registerCollector(collector);

        // Update PDC State of placed hopper with collector id
        if (event.getBlock().getState() instanceof TileState state) {
            collectorItemFactory.updateStateWithUuid(state, collector);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        // TODO potential cause of ghost collectors?
        if (!(event.getBlock().getState() instanceof TileState state))
            return;

        UUID id = collectorItemFactory.getCollectorUuidFromState(state);
        if (id == null)
            return;

        // TODO log some kind of error/warning that the collector is missing from memory
        Collector collector = collectorService.getIndex().getById(id);
        if (collector == null)
            return;

        // Verify the player can break this collector
        AccessResult accessResult = collectorService.canAccess(event.getPlayer(), collector);
        if (!accessResult.allowed()) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(accessResult.reason());
            return;
        }

        int currentLevel = collector.getLevel();

        // Remove from index and database
        collectorService.deleteCollector(collector);

        // Drop a collector, not vanilla hopper
        event.setDropItems(false);
        event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), collectorItemFactory.create(currentLevel));
    }
}
