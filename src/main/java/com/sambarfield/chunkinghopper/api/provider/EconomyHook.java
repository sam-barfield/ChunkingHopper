package com.sambarfield.chunkinghopper.api.provider;

import org.bukkit.entity.Player;
import com.sambarfield.chunkinghopper.core.model.Result;

public interface EconomyHook {

    Result take(Player player, int amount);

}
