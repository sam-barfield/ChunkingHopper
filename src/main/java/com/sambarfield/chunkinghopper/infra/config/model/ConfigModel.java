package com.sambarfield.chunkinghopper.infra.config.model;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public record ConfigModel(
        DatabaseSettings database,
        CollectorSettings collector,
        LinkingSettings linking,
        VisualisationSettings visualisation
) {
    @ConfigSerializable
    public record DatabaseSettings(String host, int port, String database, String username, String password) {
    }

    @ConfigSerializable
    public record CollectorSettings(
            boolean breakOnExplosion,
            UpgradeSettings upgrades,
            ScannerSettings scanner,
            LimitSettings limits
    ) {
    }

    @ConfigSerializable
    public record UpgradeSettings(boolean allowUpgrades, int upgradeCreditCost) {
    }

    @ConfigSerializable
    public record ScannerSettings(int itemAgeDelayTicks, int intervalTicks) {
    }

    @ConfigSerializable
    public record VisualisationSettings(boolean allowCollectorVisualisation, int intervalTicks) {
    }

    @ConfigSerializable
    public record LimitSettings(int maxCollectorsPerChunk, int defaultCollectorsLimit) {
    }

    @ConfigSerializable
    public record LinkingSettings(LinkingLimitSettings limits) {
    }

    @ConfigSerializable
    public record LinkingLimitSettings(boolean allowLinkerRetrieval, int maxStorageLinkDistance) {
    }
}