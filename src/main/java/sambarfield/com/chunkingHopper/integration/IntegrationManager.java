package sambarfield.com.chunkingHopper.integration;

import org.bukkit.Bukkit;
import sambarfield.com.chunkingHopper.integration.collector.CollectorProvider;
import sambarfield.com.chunkingHopper.integration.collector.RoseStackerCollectorProvider;
import sambarfield.com.chunkingHopper.integration.collector.VanillaCollectorProvider;

public class IntegrationManager {
    public static CollectorProvider getCollectorProvider() {
        if (Bukkit.getPluginManager().isPluginEnabled("RoseStacker")) {
            return new RoseStackerCollectorProvider();
        } else {
            return new VanillaCollectorProvider();
        }
    }
}
