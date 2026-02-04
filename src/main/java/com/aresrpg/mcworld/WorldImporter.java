package com.aresrpg.mcworld;

import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.section.ChunkSection;
import com.hypixel.hytale.server.core.universe.world.chunk.section.FluidSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.builtin.hytalegenerator.tintproviders.TintProvider;

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.Consumer;
import java.util.logging.Level;

/**
 * Imports Minecraft worlds into Hytale by placing blocks chunk-by-chunk.
 *
 * Uses virtual threads for I/O and batches block placements to avoid lag.
 * Tracks unmapped MC blocks for debugging/extension of BlockMapper.
 */
public final class WorldImporter {

    // Limit concurrent chunk processing to prevent memory explosion
    private static final int MAX_CONCURRENT_CHUNKS = 32;
    private static final Semaphore chunkSemaphore = new Semaphore(MAX_CONCURRENT_CHUNKS);

    // MC Y range: -64 to 320, Hytale Y starts at 0
    private static final int MC_MIN_Y = -64;
    private static final int Y_OFFSET = -MC_MIN_Y; // Add 64 to convert MC Y to Hytale Y

    // Practical Y range for import - most worlds don't use full -64 to 320
    private static final int IMPORT_MIN_Y = -32;  // Deepslate starts around -32
    private static final int IMPORT_MAX_Y = 256;  // Most builds under 256

    // Batch size for block placements per tick

    // Default filler value for setBlock
    private static final int DEFAULT_FILLER = 0;

    // Fluid type IDs for FluidSection
    private static final int FLUID_LAVA = 6;
    private static final int FLUID_WATER = 7;

    private final HytaleLogger logger;
    private final ChunkStreamer streamer;

    // Cache of block name -> Hytale block ID
    private final Map<String, Integer> blockIdCache = new ConcurrentHashMap<>();

    public WorldImporter(HytaleLogger logger) {
        this.logger = logger;
        this.streamer = new ChunkStreamer(logger);
    }

    /**
     * Result of an import operation.
     */
    public record ImportResult(
        int blocksPlaced,
        int chunksProcessed,
        Set<String> unmappedBlocks,
        long durationMs
    ) {}

    /**
     * Import a Minecraft world into a Hytale world.
     *
     * @param world           Hytale world to place blocks into
     * @param mcWorldPath     Path to MC world folder (contains /region/)
     * @param centerX         Center chunk X coordinate
     * @param centerZ         Center chunk Z coordinate
     * @param radiusChunks    Radius in chunks to import
     * @param progressCallback Called with progress 0.0 to 1.0
     * @return Future completing with import results
     */
    public CompletableFuture<ImportResult> importWorld(
        World world,
        Path mcWorldPath,
        int centerX,
        int centerZ,
        int radiusChunks,
        Consumer<Float> progressCallback
    ) {
        var startTime = System.currentTimeMillis();
        var regionPath = mcWorldPath.resolve("region");

        // Track stats
        var blocksPlaced = new AtomicInteger(0);
        var chunksProcessed = new AtomicInteger(0);
        var unmappedBlocks = ConcurrentHashMap.<String>newKeySet();

        // Calculate total chunks for progress tracking
        int diameter = radiusChunks * 2 + 1;
        int totalChunks = diameter * diameter;

        logger.at(Level.INFO).log("Starting MC world import: center=(%d,%d), radius=%d, totalChunks=%d",
            centerX, centerZ, radiusChunks, totalChunks);

        // Use virtual thread executor for I/O-bound chunk loading
        return CompletableFuture.supplyAsync(() -> {
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                // First, load all MC chunks into memory
                logger.at(Level.INFO).log("Loading MC chunks from %s", regionPath);
                streamer.loadChunksAround(regionPath, centerX, centerZ, radiusChunks).join();

                // Process chunks in batches
                var chunkFutures = new ArrayList<CompletableFuture<Void>>();

                for (int dx = -radiusChunks; dx <= radiusChunks; dx++) {
                    for (int dz = -radiusChunks; dz <= radiusChunks; dz++) {
                        int chunkX = centerX + dx;
                        int chunkZ = centerZ + dz;

                        var future = CompletableFuture.runAsync(() -> {
                            try {
                                processChunk(world, chunkX, chunkZ, blocksPlaced, unmappedBlocks);
                                int processed = chunksProcessed.incrementAndGet();
                                float progress = (float) processed / totalChunks;
                                progressCallback.accept(progress);

                                if (processed % 10 == 0) {
                                    logger.at(Level.INFO).log("Import progress: %d/%d chunks (%.1f%%)",
                                        processed, totalChunks, progress * 100);
                                }
                            } catch (Exception e) {
                                logger.at(Level.WARNING).log("Failed to process chunk %d,%d: %s",
                                    chunkX, chunkZ, e.getMessage());
                            }
                        }, executor);

                        chunkFutures.add(future);
                    }
                }

                // Wait for all chunks to complete
                CompletableFuture.allOf(chunkFutures.toArray(CompletableFuture[]::new)).join();
            }

            var duration = System.currentTimeMillis() - startTime;
            var result = new ImportResult(
                blocksPlaced.get(),
                chunksProcessed.get(),
                unmappedBlocks,
                duration
            );

            logger.at(Level.INFO).log("Import complete: %d blocks in %d chunks, %d unmapped block types, %dms",
                result.blocksPlaced(), result.chunksProcessed(), result.unmappedBlocks().size(), result.durationMs());

            if (!unmappedBlocks.isEmpty()) {
                logger.at(Level.WARNING).log("Unmapped blocks: %s", unmappedBlocks);
            }

            return result;
        }, Executors.newVirtualThreadPerTaskExecutor());
    }

    // MC chunk is 16x16, Hytale chunk is 32x32
    private static final int MC_CHUNK_SIZE = 16;
    private static final int HYTALE_CHUNK_SIZE = 32; // ChunkUtil.SIZE

    /**
     * Process a single MC chunk - place blocks into Hytale world.
     * MC chunks are 16x16, Hytale chunks are 32x32, so we need proper coordinate translation.
     * Blocks are placed directly without clearing - MC terrain overlays on Hytale terrain.
     */
    private void processChunk(
        World world,
        int mcChunkX,
        int mcChunkZ,
        AtomicInteger blocksPlaced,
        Set<String> unmappedBlocks
    ) {
        processChunk(world, streamer, mcChunkX, mcChunkZ, blocksPlaced, unmappedBlocks);
    }

    /**
     * Process a single MC chunk using a specific streamer instance.
     * Used for parallel region processing where each region has its own streamer.
     */
    private void processChunk(
        World world,
        ChunkStreamer chunkStreamer,
        int mcChunkX,
        int mcChunkZ,
        AtomicInteger blocksPlaced,
        Set<String> unmappedBlocks
    ) {
        // Get MC blocks for this chunk with rotation info (practical Y range)
        var blockInfos = chunkStreamer.getChunkBlocksWithRotation(mcChunkX, mcChunkZ, IMPORT_MIN_Y, IMPORT_MAX_Y);
        if (blockInfos.isEmpty()) {
            return;
        }

        // Cache for Hytale chunks we load (an MC chunk can span 1-4 Hytale chunks at boundaries)
        // Store WorldChunk instead of BlockChunk so we can call setTicking for fluids
        var loadedChunks = new HashMap<Long, WorldChunk>();

        int placed = 0;
        for (var blockInfo : blockInfos) {
            var pos = blockInfo.pos();
            var hytaleBlockName = blockInfo.hytaleBlock();
            int rotation = blockInfo.rotation();

            // Get block ID from cache or lookup
            int blockId = getBlockId(hytaleBlockName, unmappedBlocks);
            if (blockId < 0) {
                continue; // Skip unmapped blocks
            }

            // Convert MC Y to Hytale Y
            int hytaleY = pos.y() + Y_OFFSET;
            if (hytaleY < 0 || hytaleY >= ChunkUtil.HEIGHT) {
                continue; // Out of Hytale Y bounds
            }

            // Calculate world coordinates from MC chunk + local position
            int worldX = mcChunkX * MC_CHUNK_SIZE + pos.x();
            int worldZ = mcChunkZ * MC_CHUNK_SIZE + pos.z();

            // Convert world coords to Hytale chunk coords
            int hytaleChunkX = Math.floorDiv(worldX, HYTALE_CHUNK_SIZE);
            int hytaleChunkZ = Math.floorDiv(worldZ, HYTALE_CHUNK_SIZE);
            long chunkIndex = ChunkUtil.indexChunk(hytaleChunkX, hytaleChunkZ);

            // Get or load the Hytale chunk
            var worldChunk = loadedChunks.get(chunkIndex);
            if (worldChunk == null) {
                try {
                    worldChunk = world.getChunkAsync(chunkIndex).join();
                    if (worldChunk != null) {
                        loadedChunks.put(chunkIndex, worldChunk);
                    }
                } catch (Exception _) {
                    continue;
                }
            }

            if (worldChunk == null) {
                continue;
            }

            var blockChunk = worldChunk.getBlockChunk();
            if (blockChunk == null) {
                continue;
            }

            // Calculate local position within Hytale chunk (0-31)
            int localX = Math.floorMod(worldX, HYTALE_CHUNK_SIZE);
            int localZ = Math.floorMod(worldZ, HYTALE_CHUNK_SIZE);

            // Place block in the chunk with proper rotation
            try {
                // Handle fluids differently - use FluidSection API
                if (hytaleBlockName.equals("Fluid_Water") || hytaleBlockName.equals("Fluid_Lava")) {
                    int fluidId = hytaleBlockName.equals("Fluid_Water") ? FLUID_WATER : FLUID_LAVA;
                    placeFluid(world, worldX, hytaleY, worldZ, fluidId);
                    placed++;
                    continue; // Skip normal block placement
                }

                blockChunk.setBlock(localX, hytaleY, localZ, blockId, rotation, DEFAULT_FILLER);

                // Handle door/trapdoor open state from MC properties
                if (hytaleBlockName.contains("_Door") || hytaleBlockName.contains("_Trapdoor")) {
                    var props = blockInfo.properties();
                    if (props != null && "true".equals(props.get("open"))) {
                        var baseBlockType = BlockType.getAssetMap().getAsset(hytaleBlockName);
                        if (baseBlockType != null) {
                            var openedType = baseBlockType.getBlockForState("OpenDoorOut");
                            if (openedType != null) {
                                int openedId = BlockType.getAssetMap().getIndex(openedType.getId());
                                if (openedId > 0) {
                                    blockChunk.setBlock(localX, hytaleY, localZ, openedId, rotation, DEFAULT_FILLER);
                                }
                            }
                        }
                    }
                }

                placed++;
            } catch (Exception _) {
                // Silently skip individual block failures
            }
        }

        // Set tint for all columns in modified chunks (fixes dark grass)
        for (var worldChunk : loadedChunks.values()) {
            var blockChunk = worldChunk.getBlockChunk();
            if (blockChunk != null) {
                for (int tx = 0; tx < HYTALE_CHUNK_SIZE; tx++) {
                    for (int tz = 0; tz < HYTALE_CHUNK_SIZE; tz++) {
                        blockChunk.setTint(tx, tz, TintProvider.DEFAULT_TINT);
                    }
                }
            }
        }

        // Invalidate lighting for all modified chunks
        for (var worldChunk : loadedChunks.values()) {
            try {
                world.getChunkLighting().invalidateLightInChunk(worldChunk);
            } catch (Exception _) {
                // Ignore lighting errors
            }
        }

        blocksPlaced.addAndGet(placed);
    }

    /**
     * Get Hytale block ID for a block name, caching results.
     */
    private int getBlockId(String hytaleBlockName, Set<String> unmappedBlocks) {
        return blockIdCache.computeIfAbsent(hytaleBlockName, name -> {
            var assetMap = BlockType.getAssetMap();
            int id = assetMap.getIndex(name);

            if (id <= 0) {
                // Block not found in Hytale registry
                unmappedBlocks.add(name);
                return -1;
            }

            return id;
        });
    }

    /**
     * Import with default progress logging.
     */
    public CompletableFuture<ImportResult> importWorld(
        World world,
        Path mcWorldPath,
        int centerX,
        int centerZ,
        int radiusChunks
    ) {
        return importWorld(world, mcWorldPath, centerX, centerZ, radiusChunks,
            progress -> {}); // No-op callback
    }

    /**
     * Import ALL chunks from ALL region files in a Minecraft world.
     * This iterates every .mca file and imports every non-empty chunk.
     */
    public CompletableFuture<ImportResult> importEntireWorld(
        World world,
        Path mcWorldPath,
        Consumer<Float> progressCallback
    ) {
        var startTime = System.currentTimeMillis();
        var regionPath = mcWorldPath.resolve("region");

        // Track stats
        var blocksPlaced = new AtomicInteger(0);
        var chunksProcessed = new AtomicInteger(0);
        var unmappedBlocks = ConcurrentHashMap.<String>newKeySet();

        return CompletableFuture.supplyAsync(() -> {
            try {
                // Find all .mca files
                var regionFiles = java.nio.file.Files.list(regionPath)
                    .filter(p -> p.toString().endsWith(".mca"))
                    .toList();

                if (regionFiles.isEmpty()) {
                    logger.at(Level.WARNING).log("No region files found in %s", regionPath);
                    return new ImportResult(0, 0, Set.of(), 0);
                }

                // Count total chunks for progress (estimate: each region has up to 1024 chunks)
                int totalRegions = regionFiles.size();
                var totalChunksProcessed = new AtomicInteger(0);

                logger.at(Level.INFO).log("Starting full world import: %d region files (8 concurrent regions)", totalRegions);

                // Process regions in parallel (limit to 8 concurrent regions to avoid memory issues)
                var regionsCompleted = new AtomicInteger(0);
                var regionFutures = new ArrayList<CompletableFuture<Void>>();

                try (var regionExecutor = Executors.newFixedThreadPool(8)) {
                    for (var regionFile : regionFiles) {
                        var future = CompletableFuture.runAsync(() -> {
                            var fileName = regionFile.getFileName().toString();
                            int regionIdx = regionsCompleted.get() + 1;
                            logger.at(Level.INFO).log("Processing region %d/%d: %s", regionIdx, totalRegions, fileName);

                            try {
                                // Each region gets its own ChunkStreamer to avoid cache conflicts
                                var regionStreamer = new ChunkStreamer(logger);

                                // Read all chunks from this region
                                var chunks = RegionReader.readRegion(regionFile);

                                // Load chunks into this region's streamer cache
                                for (var chunk : chunks) {
                                    regionStreamer.cacheChunk(chunk);
                                }

                                // Process each chunk with bounded concurrency using semaphore
                                try (var chunkExecutor = Executors.newVirtualThreadPerTaskExecutor()) {
                                    var chunkFutures = new ArrayList<CompletableFuture<Void>>();
                                    for (var chunk : chunks) {
                                        var chunkFuture = CompletableFuture.runAsync(() -> {
                                            try {
                                                chunkSemaphore.acquire();
                                                try {
                                                    processChunk(world, regionStreamer, chunk.chunkX(), chunk.chunkZ(), blocksPlaced, unmappedBlocks);
                                                    int processed = chunksProcessed.incrementAndGet();

                                                    if (processed % 100 == 0) {
                                                        logger.at(Level.INFO).log("Import progress: %d chunks processed, %d blocks placed",
                                                            processed, blocksPlaced.get());
                                                    }
                                                } finally {
                                                    chunkSemaphore.release();
                                                }
                                            } catch (InterruptedException _) {
                                                Thread.currentThread().interrupt();
                                                logger.at(Level.WARNING).log("Chunk processing interrupted: %d,%d", chunk.chunkX(), chunk.chunkZ());
                                            }
                                        }, chunkExecutor);
                                        chunkFutures.add(chunkFuture);
                                    }
                                    // Wait for all chunks in this region
                                    CompletableFuture.allOf(chunkFutures.toArray(CompletableFuture[]::new)).join();
                                }

                                // Cleanup this region's streamer
                                regionStreamer.shutdown();

                                // Update progress based on regions completed
                                int completed = regionsCompleted.incrementAndGet();
                                float progress = (float) completed / totalRegions;
                                progressCallback.accept(progress);

                                logger.at(Level.INFO).log("Completed region %d/%d: %s", completed, totalRegions, fileName);

                            } catch (Exception e) {
                                logger.at(Level.WARNING).log("Failed to process region %s: %s", fileName, e.getMessage());
                            }
                        }, regionExecutor);
                        regionFutures.add(future);
                    }

                    // Wait for all regions to complete
                    CompletableFuture.allOf(regionFutures.toArray(CompletableFuture[]::new)).join();
                }

            } catch (Exception e) {
                logger.at(Level.SEVERE).log("Failed to list region files: %s", e.getMessage());
            }

            var duration = System.currentTimeMillis() - startTime;
            var result = new ImportResult(
                blocksPlaced.get(),
                chunksProcessed.get(),
                unmappedBlocks,
                duration
            );

            logger.at(Level.INFO).log("Full import complete: %d blocks in %d chunks, %d unmapped block types, %dms",
                result.blocksPlaced(), result.chunksProcessed(), result.unmappedBlocks().size(), result.durationMs());

            if (!unmappedBlocks.isEmpty()) {
                logger.at(Level.WARNING).log("Unmapped blocks: %s", unmappedBlocks);
            }

            return result;
        }, Executors.newVirtualThreadPerTaskExecutor());
    }

    /**
     * Cleanup resources.
     */
    public void shutdown() {
        streamer.shutdown();
        blockIdCache.clear();
    }

    /**
     * Place a fluid at the given world coordinates using FluidSection API.
     * This is async but we don't wait for completion since fluids are independent.
     */
    private void placeFluid(World world, int wx, int wy, int wz, int fluidId) {
        world.getChunkStore()
            .getChunkSectionReferenceAsync(
                ChunkUtil.chunkCoordinate(wx),
                ChunkUtil.chunkCoordinate(wy),
                ChunkUtil.chunkCoordinate(wz))
            .thenAcceptAsync((section) -> {
                try {
                    Store<ChunkStore> sectionStore = section.getStore();
                    FluidSection fluidSection = sectionStore.getComponent(section, FluidSection.getComponentType());

                    if (fluidSection != null) {
                        fluidSection.setFluid(ChunkUtil.indexBlock(wx, wy, wz), fluidId, (byte) 1);

                        // Mark chunk for saving and enable fluid ticking
                        ChunkSection chunkSection = sectionStore.getComponent(section, ChunkSection.getComponentType());
                        if (chunkSection != null) {
                            WorldChunk worldChunk = sectionStore.getComponent(
                                chunkSection.getChunkColumnReference(),
                                WorldChunk.getComponentType()
                            );
                            if (worldChunk != null) {
                                worldChunk.markNeedsSaving();
                                worldChunk.setTicking(wx, wy, wz, true);
                            }
                        }
                    }
                } catch (Exception _) {
                    // Silently skip fluid placement failures
                }
            }, world);
    }
}
