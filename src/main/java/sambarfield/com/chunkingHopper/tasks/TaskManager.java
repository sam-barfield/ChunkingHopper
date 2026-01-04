package sambarfield.com.chunkingHopper.tasks;

import sambarfield.com.chunkingHopper.ChunkingHopper;

public class TaskManager {
    private final ChunkingHopper plugin;

    private ItemScannerTask itemScannerTask;
    private VisualisationTask visualisationTask;

    private final long startDelayTicks = 100L;

    public TaskManager(ChunkingHopper plugin) {
        this.plugin = plugin;
    }

    // Start all tasks
    public void startAll() {
        startItemScanner();
        startVisualisationTask();
    }

    // Stop all tasks
    public void stopAll() {
        stopItemScanner();
        stopVisualisationTask();
    }

    public void startItemScanner() {
        stopItemScanner();

        long interval = plugin.getConfigManager().getCollector().getScannerIntervalTicks();

        this.itemScannerTask = new ItemScannerTask(plugin, plugin.getCollectionEngine());
        this.itemScannerTask.runTaskTimer(plugin, startDelayTicks, interval);

        plugin.getLogger().info("Started ItemScannerTask [" + interval + " ticks]");
    }

    public void stopItemScanner() {
        if (this.itemScannerTask != null) {
            this.itemScannerTask.cancel();
            this.itemScannerTask = null;
        }
    }

    public void startVisualisationTask() {
        stopVisualisationTask();

        long interval = plugin.getConfigManager().getCollector().getVisualisationTaskTicks();

        this.visualisationTask = new VisualisationTask(plugin.getVisualizationService());
        this.visualisationTask.runTaskTimer(plugin, startDelayTicks, interval);

        plugin.getLogger().info("Started VisualisationTask [" + interval + " ticks]");
    }

    public void stopVisualisationTask() {
        if (visualisationTask != null) {
            visualisationTask.cancel();
            visualisationTask = null;
        }
    }
}
