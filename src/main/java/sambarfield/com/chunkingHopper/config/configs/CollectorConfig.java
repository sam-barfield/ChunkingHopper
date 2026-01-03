package sambarfield.com.chunkingHopper.config.configs;

import org.bukkit.configuration.ConfigurationSection;

public class CollectorConfig {
    private boolean allowUpgrades;
    private int upgradeCreditCost;
    private boolean allowCollectorVisualisation;
    private boolean allowLinkRetrieval;
    private String collectorItemNameLevel1;
    private String collectorItemNameLevel2;
    private String collectorLinkerName;
    private int scannerItemAgeDelayTicks;
    private int scannerIntervalTicks;
    private int maxCollectorsPerChunk;

    public CollectorConfig(ConfigurationSection section) {
        if (section == null) return;
        allowUpgrades = section.getBoolean("allowUpgrades");
        upgradeCreditCost = section.getInt("upgradeCreditCost");
        allowCollectorVisualisation = section.getBoolean("allowCollectorVisualisation");
        allowLinkRetrieval = section.getBoolean("allowLinkerRetrieval");
        collectorItemNameLevel1 = section.getString("collectorItemNameLevel1");
        collectorItemNameLevel2 = section.getString("collectorItemNameLevel2");
        collectorLinkerName = section.getString("collectorLinkerName");
        scannerItemAgeDelayTicks = section.getInt("scannerItemAgeDelayTicks");
        scannerIntervalTicks = section.getInt("scannerIntervalTicks");
        maxCollectorsPerChunk = section.getInt("maxCollectorsPerChunk");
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

    public String getCollectorItemNameLevel1() {
        return collectorItemNameLevel1;
    }

    public String getCollectorItemNameLevel2() {
        return collectorItemNameLevel2;
    }

    public String getCollectorLinkerName() {
        return collectorLinkerName;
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
}
