package sambarfield.com.chunkingHopper.service.collector;

import sambarfield.com.chunkingHopper.model.ChunkKey;
import sambarfield.com.chunkingHopper.model.Collector;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/*
    With this index, a collector can be retrieved either by a chunk or by its ID.
 */
public class SpatialIndex {
    // Chunk -> Collectors
    private final Map<ChunkKey, Set<Collector>> chunkIndex = new ConcurrentHashMap<>();
    // Collector UUID -> Collector (for PDC lookup)
    private final Map<UUID, Collector> idIndex = new ConcurrentHashMap<>();

    public void register(Collector collector) {
        idIndex.put(collector.getId(), collector);
        // Map to 1x1 or 3x3 chunks
        updateChunkMapping(collector, true);
    }

    public void updateChunkMapping(Collector collector, boolean add) {
        // Level 2 collectors watch a 3x3 chunk area, or 1 chunk from the player in radius.
        int radius = (collector.getLevel() == 2) ? 1 : 0;
        int chunkX = collector.getLocation().getBlockX() >> 4;
        int chunkZ = collector.getLocation().getBlockZ() >> 4;
        String world = collector.getLocation().getWorld().getName();

        // Generate chunk keys for the collector
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                ChunkKey key = new ChunkKey(world, chunkX + x, chunkZ + z);
                // Add new chunk keys
                if (add) {
                    chunkIndex.computeIfAbsent(key, k -> Collections.newSetFromMap(new ConcurrentHashMap<>()))
                            .add(collector);
                } else {
                    // Remove unused keys
                    Set<Collector> collectors = chunkIndex.get(key);
                    if (collectors != null) {
                        collectors.remove(collector);
                        if (collectors.isEmpty()) chunkIndex.remove(key);
                    }
                }
            }
        }
    }

    public void unregister(Collector collector) {
        // Remove collector from indexes
        chunkIndex.remove(collector.getId());
        updateChunkMapping(collector, false);
    }

    public Collector getById(UUID id) {
        return idIndex.get(id);
    }

    public int getByIdIndexSize() {
        return idIndex.size();
    }

    public Set<Collector> getCollectorsInChunk(ChunkKey key) {
        return chunkIndex.getOrDefault(key, Collections.emptySet());
    }

    public void updateCollectorRange(Collector collector) {
        unregister(collector);
        register(collector);
    }
}
