package sambarfield.com.chunkingHopper.api.provider;

import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.core.model.Result;

public interface EconomyHook {

    Result take(Player player, int amount);

}
