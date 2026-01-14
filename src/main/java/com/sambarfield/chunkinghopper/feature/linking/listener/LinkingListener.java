/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.linking.listener;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.block.TileState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import com.sambarfield.chunkinghopper.core.model.Result;
import com.sambarfield.chunkinghopper.feature.collector.item.CollectorItem;
import com.sambarfield.chunkinghopper.feature.collector.model.Collector;
import com.sambarfield.chunkinghopper.feature.collector.service.CollectorService;
import com.sambarfield.chunkinghopper.feature.linking.item.LinkerItem;
import com.sambarfield.chunkinghopper.feature.linking.service.LinkerService;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;

import java.util.UUID;

public class LinkingListener implements Listener {

    private final CollectorService collectorService;
    private final LinkerService linkerService;
    private final ConfigurationService configService;
    private final CollectorItem collectorItem;
    private final LinkerItem linkerItem;

    public LinkingListener(CollectorService collectorService, LinkerService linkerService,
                           ConfigurationService configService, CollectorItem collectorItem, LinkerItem linkerItem) {
        this.collectorService = collectorService;
        this.linkerService = linkerService;
        this.configService = configService;
        this.collectorItem = collectorItem;
        this.linkerItem = linkerItem;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND)
            return;

        Block block = event.getClickedBlock();
        if (block == null || event.getAction() != Action.RIGHT_CLICK_BLOCK)
            return;

        Player player = event.getPlayer();

        // Check for linker tool usage
        if (linkerItem.isInstance(player.getInventory().getItemInMainHand())) {
            event.setCancelled(true);
            handleLinking(player, block);
        }
    }

    private void handleLinking(Player player, Block block) {
        Collector pending = linkerService.getLinkingSession(player);
        Collector clickedCollector = null;

        if (block.getState() instanceof TileState state) {
            UUID id = collectorItem.getCollectorUuidFromState(state);
            if (id != null) {
                clickedCollector = collectorService.getIndex().getById(id);
            }
        }

        // Start linking with a collector
        if (clickedCollector != null) {
            Result result = collectorService.canAccess(player, clickedCollector);
            if (!result.allowed()) {
                player.sendMessage(result.reason());
                return;
            }

            linkerService.startLinking(player, clickedCollector);
            return;
        }

        // Finish linking with storage
        if (pending != null) {
            if (block.getState() instanceof Container && linkerService.isAllowedContainer(block)) {
                if (!linkerService.validateLink(player, block.getLocation())) {
                    return;
                }

                pending.setLinkedChest(block.getLocation());
                collectorService.updateCollector(pending);
                linkerService.endLinking(player);

                player.sendMessage(configService.parse(configService.getMessages().linking().connecting().connectionSuccess(),
                        Placeholder.unparsed("link_location", block.getX() + ", " + block.getY() + ", " + block.getZ())));
            } else {
                player.sendMessage(configService.getMessages().linking().connecting().invalidTarget());
            }
        } else {
            player.sendMessage(configService.getMessages().linking().connecting().advice());
        }
    }
}
