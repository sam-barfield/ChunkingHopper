/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.listener;

import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import com.sambarfield.chunkinghopper.core.model.Result;
import com.sambarfield.chunkinghopper.feature.collector.gui.CollectorMenuContext;
import com.sambarfield.chunkinghopper.feature.collector.gui.CollectorMenuService;
import com.sambarfield.chunkinghopper.feature.collector.item.CollectorItem;
import com.sambarfield.chunkinghopper.feature.collector.model.Collector;
import com.sambarfield.chunkinghopper.feature.collector.service.CollectorService;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;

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

    @EventHandler(priority = EventPriority.HIGHEST)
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
