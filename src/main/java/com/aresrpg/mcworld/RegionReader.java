package com.aresrpg.mcworld;

import net.querz.mca.MCAFile;
import net.querz.mca.Chunk;
import net.querz.mca.ParserHandler;
import net.querz.nbt.CompoundTag;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/**
 * Block data with name and state properties.
 */
record BlockData(String name, Map<String, String> properties) {
    static final BlockData AIR = new BlockData("minecraft:air", Map.of());
}

/**
 * Reads Minecraft region files (.mca) and extracts chunk/block data.
 * Uses Querz NBT library nbt7 branch: https://github.com/Querz/NBT
 */
public final class RegionReader {

    // Chunk dimensions
    public static final int CHUNK_SIZE = 16;

    // Modern MC chunks go from Y=-64 to Y=320
    public static final int MIN_Y = -64;
    public static final int MAX_Y = 320;

    /**
     * Wrapper around Querz Chunk that provides block lookup.
     */
    public record MCChunkData(
        int chunkX,
        int chunkZ,
        Chunk chunk
    ) {
        /**
         * Check if a section exists (non-null) at the given section Y index.
         * Section Y is calculated as Math.floorDiv(worldY, 16).
         */
        public boolean hasSection(int sectionY) {
            try {
                return chunk.getSection(sectionY) != null;
            } catch (Exception _) {
                return false;
            }
        }

        /**
         * Get block data (name + properties) at local coordinates within this chunk.
         * localX/localZ are 0-15, localY is world Y coordinate.
         */
        public BlockData getBlockDataAt(int localX, int localY, int localZ) {
            try {
                int dataVersion = chunk.getDataVersion();
                // Section Y index (sections are 16 blocks tall)
                int sectionY = Math.floorDiv(localY, 16);
                CompoundTag section = chunk.getSection(sectionY);
                if (section == null) return BlockData.AIR;

                var blockParser = ParserHandler.getBlockParser(dataVersion, section);
                if (blockParser == null) return BlockData.AIR;

                // Block coordinates within the section (0-15)
                int blockY = Math.floorMod(localY, 16);
                CompoundTag blockState = blockParser.getBlockAt(localX, blockY, localZ);
                if (blockState == null) return BlockData.AIR;

                String name = blockState.getString("Name");
                if (name == null) return BlockData.AIR;

                // Extract properties from the Properties tag
                Map<String, String> properties = Map.of();
                CompoundTag propsTag = blockState.getCompoundTag("Properties");
                if (propsTag != null && !propsTag.isEmpty()) {
                    var propsMap = new HashMap<String, String>();
                    for (var key : propsTag.keySet()) {
                        var value = propsTag.getString(key);
                        if (value != null) {
                            propsMap.put(key, value);
                        }
                    }
                    properties = Map.copyOf(propsMap);
                }

                return new BlockData(name, properties);
            } catch (Exception _) {
                return BlockData.AIR;
            }
        }
    }

    private RegionReader() {}

    /**
     * Read all chunks from a region file.
     * Extracts region coordinates from filename (r.X.Z.mca) and computes global chunk coordinates.
     */
    public static List<MCChunkData> readRegion(Path regionFile) throws IOException {
        var mcaFile = new MCAFile(regionFile.toFile());
        mcaFile.load();

        var chunks = new ArrayList<MCChunkData>();

        for (Chunk chunk : mcaFile) {
            if (chunk != null && !chunk.isEmpty()) {
                // Querz NBT already computes global chunk coordinates
                chunks.add(new MCChunkData(chunk.getX(), chunk.getZ(), chunk));
            }
        }

        return chunks;
    }

    /**
     * Read a specific chunk from a region directory.
     * Returns null if chunk doesn't exist or format is incompatible.
     */
    public static MCChunkData readChunk(Path regionDir, int chunkX, int chunkZ) throws IOException {
        int regionX = Math.floorDiv(chunkX, 32);
        int regionZ = Math.floorDiv(chunkZ, 32);

        var regionFile = regionDir.resolve("r." + regionX + "." + regionZ + ".mca");
        if (!regionFile.toFile().exists()) return null;

        var mcaFile = new MCAFile(regionFile.toFile());
        mcaFile.load();

        int localX = Math.floorMod(chunkX, 32);
        int localZ = Math.floorMod(chunkZ, 32);

        try {
            var chunk = mcaFile.getChunkAt(localX, localZ);
            if (chunk == null || chunk.isEmpty()) return null;
            return new MCChunkData(chunkX, chunkZ, chunk);
        } catch (Exception _) {
            // World format incompatibility
            return null;
        }
    }
}
