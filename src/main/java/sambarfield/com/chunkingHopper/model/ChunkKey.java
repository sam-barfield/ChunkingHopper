package sambarfield.com.chunkingHopper.model;

import org.bukkit.Chunk;

public record ChunkKey(String world, int x, int z) {
    public static ChunkKey from(Chunk chunk) {
        return new ChunkKey(chunk.getWorld().getName(), chunk.getX(), chunk.getZ());
    }
}
