package com.aresrpg.mcworld;

import net.querz.nbt.CompoundTag;
import net.querz.nbt.IntArrayTag;
import net.querz.nbt.io.NBTReader;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.nio.file.Path;
import java.util.zip.GZIPInputStream;

/**
 * Reads Minecraft level.dat files to extract world metadata.
 */
public final class LevelDatReader {

    public record SpawnPoint(int x, int y, int z) {
        public int chunkX() {
            return Math.floorDiv(x, 16);
        }
        public int chunkZ() {
            return Math.floorDiv(z, 16);
        }
    }

    private LevelDatReader() {}

    /**
     * Read spawn coordinates from level.dat.
     * Modern MC (1.18+) stores spawn in Data.spawn.pos as IntArrayTag.
     */
    public static SpawnPoint readSpawn(Path levelDat) {
        try (var fis = new FileInputStream(levelDat.toFile());
             var gis = new GZIPInputStream(fis);
             var bis = new BufferedInputStream(gis)) {

            var reader = new NBTReader();
            CompoundTag root = (CompoundTag) reader.read(bis);
            CompoundTag data = root.getCompound("Data");

            // Try modern format first (1.18+): Data.spawn.pos
            CompoundTag spawn = data.getCompound("spawn");
            if (spawn != null && spawn.containsKey("pos")) {
                IntArrayTag posTag = (IntArrayTag) spawn.get("pos");
                int[] pos = posTag.getValue();
                return new SpawnPoint(pos[0], pos[1], pos[2]);
            }

            // Fallback to old format: Data.SpawnX/Y/Z
            if (data.containsKey("SpawnX")) {
                return new SpawnPoint(
                    data.getInt("SpawnX"),
                    data.getInt("SpawnY"),
                    data.getInt("SpawnZ")
                );
            }

            // Default to 0,0,0 if not found
            return new SpawnPoint(0, 64, 0);
        } catch (Exception _) {
            return new SpawnPoint(0, 64, 0);
        }
    }
}
