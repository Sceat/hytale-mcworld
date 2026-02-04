<p align="center">
  <img src="assets/banner.png" alt="hytale-mcworld banner" width="100%">
</p>
<h1 align="center">hytale-mcworld</h1>
<p align="center">
  <img src="https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Hytale-Server_Plugin-00C4B3?style=for-the-badge&logo=data:image/svg+xml;base64,PHN2Zy8+" />
  <img src="https://img.shields.io/badge/License-MIT-blue?style=for-the-badge" />
</p>

---

```bash
./gradlew build
cp build/libs/hytale-mcworld.jar /path/to/hytale-server/mods/
```

```bash
# Drop your MC world into the server
cp -r my_minecraft_world/ server/mcworlds/my_world/

# In-game: opens world selector GUI
/mcworld
```

*Converts Minecraft .mca region files into Hytale worlds with 700+ block mappings.*

## Features

- 700+ Minecraft to Hytale block mappings
- Parallel chunk processing (virtual threads)
- Block rotation, doors, trapdoors, fences
- Water and lava fluid placement
- Reads level.dat for spawn coordinates
- Fat JAR build (no external dependencies)

## Prerequisites

- Java 25
- `HytaleServer.jar` in project root (not included)

## World Setup

```
server/mcworlds/
  my_world/
    level.dat
    region/
      r.0.0.mca
      r.0.-1.mca
      ...
```

Place your Minecraft world's `level.dat` and `region/` folder inside `server/mcworlds/{world_name}/`. The plugin auto-discovers worlds on startup.

## Project Structure

```
src/main/java/com/aresrpg/mcworld/
  MCWorldPlugin.java     # Entry point, world discovery, /mcworld command
  WorldImporter.java     # Core conversion engine
  RegionReader.java      # .mca region file parser
  ChunkStreamer.java      # Chunk data cache with block iteration
  BlockMapper.java       # Minecraft -> Hytale block mappings
  LevelDatReader.java    # Reads level.dat for spawn coords
```

## How It Works

1. Plugin scans `server/mcworlds/` for directories containing `level.dat` + `region/`
2. `/mcworld` opens a world selector GUI where you pick which world to import
3. 8 concurrent regions, 32 concurrent chunks via virtual threads
4. Each MC block is mapped to its Hytale equivalent (unmapped blocks become `Rock_Stone`)
5. Block states (rotation, facing, open/closed) are preserved where applicable

> [!WARNING]
> Large worlds can take significant time and memory. Import in sections if needed.

## Tint & Block Mapping

### World Tint (Grass Color Fix)

Imported grass often appears dark/black. The plugin already applies `TintProvider.DEFAULT_TINT` per-column in `WorldImporter.java` after blocks are placed, which fixes most cases. Hytale's tint system is **per-column, not per-block** -- if specific biomes still look wrong, the tint application may need biome-aware logic.

### Improving Block Mappings

All mappings live in `BlockMapper.java` inside a single `BLOCK_MAP` (`Map.ofEntries(...)`, 700+ entries). Unmapped blocks fall back to `Rock_Stone`.

**Find what's missing** -- after an import, check `ImportResult.unmappedBlocks()`:

```java
var result = importer.importWorld(world);
result.unmappedBlocks().forEach(block ->
    logger.info("Unmapped: %s".formatted(block))
);
```

**Add a mapping:**

```java
// In BlockMapper.java BLOCK_MAP
Map.entry("minecraft:cherry_planks", "Wood_Cherry_Planks"),
```

**Block rotation** is handled in `getRotation()`, which reads MC block properties (`facing`, `axis`, `half`) and translates them to Hytale orientations. Doors, trapdoors, and fences have dedicated handling.

**Known gaps:** many decorative blocks, redstone components, and newer MC blocks (1.20+) have no Hytale equivalent yet.

## License

[MIT](LICENSE)
