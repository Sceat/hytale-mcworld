package com.aresrpg.mcworld;

import com.aresrpg.mcworld.RegionReader.MCChunkData;
import com.hypixel.hytale.logger.HytaleLogger;

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.logging.Level;

/**
 * Streams MC world chunks to players by converting them to Hytale format.
 *
 * Strategy: Since direct packet creation may not be accessible,
 * we use the block placement API to set blocks in a virtual/temp world.
 */
public final class ChunkStreamer {

    // Hytale chunk dimensions (same as MC)
    public static final int CHUNK_WIDTH = 16;
    public static final int CHUNK_HEIGHT = 16;
    public static final int CHUNK_DEPTH = 16;

    private final ExecutorService executor;
    private final HytaleLogger logger;

    // Cache of loaded MC chunks
    private final Map<ChunkPos, MCChunkData> loadedChunks = new ConcurrentHashMap<>();

    public record ChunkPos(int x, int z) {}

    public record BlockPos(int x, int y, int z) {}

    /**
     * Block info with position, Hytale block type, rotation, and MC properties.
     */
    public record BlockInfo(BlockPos pos, String hytaleBlock, int rotation, Map<String, String> properties) {}

    public ChunkStreamer(HytaleLogger logger) {
        this.logger = logger;
        this.executor = Executors.newVirtualThreadPerTaskExecutor();
    }

    /**
     * Load MC chunks around a position into cache.
     */
    public CompletableFuture<Void> loadChunksAround(
        Path regionDir,
        int centerChunkX,
        int centerChunkZ,
        int radius
    ) {
        var futures = new ArrayList<CompletableFuture<Void>>();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int chunkX = centerChunkX + dx;
                int chunkZ = centerChunkZ + dz;
                var pos = new ChunkPos(chunkX, chunkZ);

                if (!loadedChunks.containsKey(pos)) {
                    var future = CompletableFuture.runAsync(() -> {
                        try {
                            var chunk = RegionReader.readChunk(regionDir, chunkX, chunkZ);
                            if (chunk != null) {
                                loadedChunks.put(pos, chunk);
                            }
                        } catch (Exception e) {
                            logger.at(Level.WARNING).log("Failed to load chunk %d,%d: %s", chunkX, chunkZ, e.getMessage());
                        }
                    }, executor);
                    futures.add(future);
                }
            }
        }

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    /**
     * Get the Hytale block type at a world position from loaded MC data.
     */
    public String getBlockAt(int worldX, int worldY, int worldZ) {
        int chunkX = Math.floorDiv(worldX, CHUNK_WIDTH);
        int chunkZ = Math.floorDiv(worldZ, CHUNK_DEPTH);

        var pos = new ChunkPos(chunkX, chunkZ);
        var chunk = loadedChunks.get(pos);
        if (chunk == null) return null;

        int localX = Math.floorMod(worldX, CHUNK_WIDTH);
        int localZ = Math.floorMod(worldZ, CHUNK_DEPTH);

        var mcBlock = chunk.getBlockDataAt(localX, worldY, localZ);
        return BlockMapper.toHytale(mcBlock.name());
    }

    /**
     * Get all non-air blocks in a chunk with rotation info.
     * Returns list of BlockInfo with position, Hytale block type, and rotation.
     */
    public List<BlockInfo> getChunkBlocksWithRotation(int chunkX, int chunkZ, int minY, int maxY) {
        var pos = new ChunkPos(chunkX, chunkZ);
        var chunk = loadedChunks.get(pos);
        if (chunk == null) return List.of();

        var blocks = new ArrayList<BlockInfo>();

        // Iterate by section (16 blocks tall each) to skip empty sections entirely
        int minSection = Math.floorDiv(minY, 16);
        int maxSection = Math.floorDiv(maxY - 1, 16);

        for (int sectionY = minSection; sectionY <= maxSection; sectionY++) {
            // Skip empty sections - saves 4096 getBlockAt calls per empty section
            if (!chunk.hasSection(sectionY)) {
                continue;
            }

            // Calculate Y range within this section
            int sectionMinY = sectionY * 16;
            int sectionMaxY = sectionMinY + 16;
            int startY = Math.max(sectionMinY, minY);
            int endY = Math.min(sectionMaxY, maxY);

            for (int y = startY; y < endY; y++) {
                for (int x = 0; x < CHUNK_WIDTH; x++) {
                    for (int z = 0; z < CHUNK_DEPTH; z++) {
                        var blockData = chunk.getBlockDataAt(x, y, z);
                        var hytaleBlock = BlockMapper.toHytale(blockData.name());

                        if (hytaleBlock != null) {
                            int rotation = BlockMapper.getRotation(blockData.name(), blockData.properties());
                            blocks.add(new BlockInfo(new BlockPos(x, y, z), hytaleBlock, rotation, blockData.properties()));
                        }
                    }
                }
            }
        }

        return blocks;
    }

    /**
     * Check if a chunk is loaded in cache.
     */
    public boolean isChunkLoaded(int chunkX, int chunkZ) {
        return loadedChunks.containsKey(new ChunkPos(chunkX, chunkZ));
    }

    /**
     * Add a chunk directly to the cache (for bulk loading from region files).
     */
    public void cacheChunk(RegionReader.MCChunkData chunk) {
        loadedChunks.put(new ChunkPos(chunk.chunkX(), chunk.chunkZ()), chunk);
    }

    /**
     * Get the number of cached chunks.
     */
    public int getCacheSize() {
        return loadedChunks.size();
    }

    /**
     * Clear loaded chunks.
     */
    public void clearCache() {
        loadedChunks.clear();
    }

    /**
     * Shutdown the executor.
     */
    public void shutdown() {
        executor.shutdown();
    }
}
