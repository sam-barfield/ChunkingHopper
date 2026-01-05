package sambarfield.com.chunkingHopper.config.configs;

import org.bukkit.configuration.ConfigurationSection;

public class CollectorConfig {
    private boolean allowUpgrades;
    private int upgradeCreditCost;
    private boolean allowCollectorVisualisation;
    private boolean allowLinkRetrieval;
    private int scannerItemAgeDelayTicks;
    private int scannerIntervalTicks;
    private int maxCollectorsPerChunk;
    private int visualisationTaskTicks;
    private int defaultCollectorsLimit;
    private int maxStorageLinkDistance;

    public CollectorConfig(ConfigurationSection section) {
        if (section == null) return;
        allowUpgrades = section.getBoolean("allowUpgrades");
        upgradeCreditCost = section.getInt("upgradeCreditCost");
        allowCollectorVisualisation = section.getBoolean("allowCollectorVisualisation");
        allowLinkRetrieval = section.getBoolean("allowLinkerRetrieval");
        scannerItemAgeDelayTicks = section.getInt("scannerItemAgeDelayTicks");
        scannerIntervalTicks = section.getInt("scannerIntervalTicks");
        maxCollectorsPerChunk = section.getInt("maxCollectorsPerChunk");
        visualisationTaskTicks = section.getInt("visualisationTaskTicks");
        defaultCollectorsLimit = section.getInt("defaultCollectorsLimit");
        maxStorageLinkDistance = section.getInt("maxStorageLinkDistance");
    }

    public boolean isAllowUpgrades() {
        return allowUpgrades;
    }

    public int getUpgradeCreditCost() {
        return upgradeCreditCost;
    }

    public boolean isAllowCollectorVisualisation() {
        return allowCollectorVisualisation;
    }

    public boolean isAllowLinkRetrieval() {
        return allowLinkRetrieval;
    }

    public int getScannerItemAgeDelayTicks() {
        return scannerItemAgeDelayTicks;
    }

    public int getScannerIntervalTicks() {
        return scannerIntervalTicks;
    }

    public int getMaxCollectorsPerChunk() {
        return maxCollectorsPerChunk;
    }

    public int getVisualisationTaskTicks() {
        return visualisationTaskTicks;
    }

    public int getDefaultCollectorsLimit() {
        return defaultCollectorsLimit;
    }

    public int getMaxStorageLinkDistance() {
        return maxStorageLinkDistance;
    }
}
