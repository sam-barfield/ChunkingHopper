/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.infra.config.model;

import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.List;

@ConfigSerializable
public record MessageModel(
        GeneralMessages general,
        VisualisationMessages visualisation,
        LinkingMessages linking,
        CollectorMessages collector,
        TrustMessages trust
) {
    @ConfigSerializable
    public record GeneralMessages(ErrorMessages error, String itemGiven) {
    }

    @ConfigSerializable
    public record ErrorMessages(
            Component noPermissionCmd,
            Component playerNotFound,
            Component playerOnlyCmd,
            Component invalidArguments,
            Component invalidAmount,
            Component invalidItemType
    ) {
    }

    @ConfigSerializable
    public record VisualisationMessages(Component toggleEnabled, Component toggleDisabled, Component toggleSwitched) {
    }

    @ConfigSerializable
    public record LinkingMessages(
            Component itemName,
            ConnectingMessages connecting,
            ToolButtonMessages toolButton
    ) {
    }

    @ConfigSerializable
    public record ConnectingMessages(
            Component collectorSelected,
            String connectionSuccess,
            Component invalidTarget,
            Component advice,
            String invalidDistance
    ) {
    }

    @ConfigSerializable
    public record ToolButtonMessages(
            Component title,
            List<Component> lore,
            Component disabled,
            Component retrieved,
            Component retrievalFailedFullInv,
            Component retrievalFailedDuplicate
    ) {
    }

    @ConfigSerializable
    public record CollectorMessages(
            String itemName,
            Component invalidOwner,
            Component dataMissing,
            CollectorUpgradeMessages upgrade,
            CollectorLimitMessages limit,
            MenuMessages menu
    ) {
    }

    @ConfigSerializable
    public record CollectorUpgradeMessages(Component unavailable, Component unavailableConfig, String success) {
    }

    @ConfigSerializable
    public record CollectorLimitMessages(Component maxCollectorsChunk, Component maxCollectorsPlayer) {
    }

    @ConfigSerializable
    public record MenuMessages(MainMenuMessages mainMenu, FilterMenuMessages filterMenu, ManageMenuMessages manageMenu,
                               SharedMessages shared) {
    }

    @ConfigSerializable
    public record MainMenuMessages(
            String title,
            UpgradeButtonMessages upgradeButton,
            ButtonMessages filterButton,
            ButtonMessages storageLinkButton,
            ButtonMessages visualiseButton,
            RenameButtonMessages renameButton,
            ButtonMessages statusButton,
            ButtonMessages teleportButton,
            ButtonMessages redstoneButton
    ) {
    }

    @ConfigSerializable
    public record RenameButtonMessages(Component title, List<String> lore, String success) {
    }

    @ConfigSerializable
    public record UpgradeButtonMessages(Component title, Component titleMax, List<String> lore) {
    }

    @ConfigSerializable
    public record FilterMenuMessages(String title, ButtonMessages modeButton, Component invalidFilterItem,
                                     Component filterIsFull) {
    }

    @ConfigSerializable
    public record ManageMenuMessages(String title, ManageCollectorButtonMessages manageCollectorButton) {
    }

    @ConfigSerializable
    public record ManageCollectorButtonMessages(String title, List<String> lore, String failedFull) {
    }

    @ConfigSerializable
    public record SharedMessages(ButtonMessages refreshButton) {
    }

    // For buttons with just title/lore
    @ConfigSerializable
    public record ButtonMessages(String title, List<String> lore) {
    }

    @ConfigSerializable
    public record TrustMessages(
            Component invalidTrustArg,
            Component alreadyTrusted,
            Component alreadyNotTrusted,
            Component trustingSelf,
            String trustSuccess,
            String trustRemovedSuccess,
            Component trustResetSuccess
    ) {
    }
}