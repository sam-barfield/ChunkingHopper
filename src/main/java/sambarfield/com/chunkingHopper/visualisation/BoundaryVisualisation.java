package sambarfield.com.chunkingHopper.visualisation;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.model.Collector;

public class BoundaryVisualisation implements Visualisation {
    private final Collector collector;

    public BoundaryVisualisation(Collector collector) {
        this.collector = collector;
    }

    @Override
    public Object getSource() {
        return collector;
    }

    @Override
    public String getType() {
        return "collector_boundary";
    }

    @Override
    public void render(Player player) {
        Location loc = collector.getLocation();
        int radius = (collector.getLevel() >= 2) ? 1 : 0;

        int minX = (loc.getChunk().getX() - radius) * 16;
        int maxX = (loc.getChunk().getX() + radius) * 16 + 16;
        int minZ = (loc.getChunk().getZ() - radius) * 16;
        int maxZ = (loc.getChunk().getZ() + radius) * 16 + 16;

        double playerY = player.getLocation().getY();
        Particle.DustOptions options = new Particle.DustOptions(Color.GREEN, 2.0f);

        for (int i = 0; i < 3; i++) { // Render 3 layers of height
            drawRect(player, minX, maxX, minZ, maxZ, playerY + i, options);
        }
    }

    private void drawRect(Player player, int minX, int maxX, int minZ, int maxZ, double y, Particle.DustOptions options) {
        for (double x = minX; x <= maxX; x += 1.0) {
            player.spawnParticle(Particle.DUST, x, y, minZ, 1, options);
            player.spawnParticle(Particle.DUST, x, y, maxZ, 1, options);
        }
        for (double z = minZ; z <= maxZ; z += 1.0) {
            player.spawnParticle(Particle.DUST, minX, y, z, 1, options);
            player.spawnParticle(Particle.DUST, maxX, y, z, 1, options);
        }
    }
}
