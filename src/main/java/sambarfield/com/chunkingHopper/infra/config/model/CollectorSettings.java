package sambarfield.com.chunkingHopper.infra.config.model;

public record CollectorSettings(
        boolean allowUpgrades,
        int upgradeCreditCost,
        boolean allowCollectorVisualisation,
        boolean allowLinkRetrieval,
        int scannerItemAgeDelayTicks,
        int scannerIntervalTicks,
        int maxCollectorsPerChunk,
        int visualisationTaskTicks,
        int defaultCollectorsLimit,
        int maxStorageLinkDistance
) {}