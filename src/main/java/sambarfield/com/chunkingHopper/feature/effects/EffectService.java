package sambarfield.com.chunkingHopper.feature.effects;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;

public class EffectService {

    public static void playCollectorPickupEffect(Location location) {
        World world = location.getWorld();

        location = location.toCenterLocation().add(0, 0.6, 0);

        if (world != null) {
            world.spawnParticle(Particle.HAPPY_VILLAGER, location, 3, 0.2, 0.1, 0.2, 0.02);
            world.playSound(location, Sound.ENTITY_ITEM_PICKUP, 0.3f, 1.5f);
        }
    }
}
