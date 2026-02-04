package com.aresrpg.mcworld;

import java.util.Map;

/**
 * Maps Minecraft block IDs to Hytale block types.
 * Unmapped blocks default to Rock_Stone.
 *
 * Hytale block naming conventions:
 * - Soil_* for dirt, grass, sand, gravel, clay
 * - Rock_* for stone types
 * - Rock_Gem_* for gems (Diamond, Emerald, Ruby, Sapphire, Topaz)
 * - Ore_* for ore blocks (Iron, Gold, Copper, Cobalt, Silver, etc.)
 * - Fluid_Water/Fluid_Lava for fluids (asset map names, NOT Water_Source/Lava_Source)
 * - Wood_*_Trunk for logs
 * - Plant_Leaves_* for foliage
 */
public final class BlockMapper {

    private static final String DEFAULT_BLOCK = "Rock_Stone";
    private static final String AIR_MARKER = "__AIR__";

    // MC namespaced ID -> Hytale block type
    private static final Map<String, String> BLOCK_MAP = Map.ofEntries(
        // ============ AIR / SKIP ============
        Map.entry("minecraft:air", AIR_MARKER),
        Map.entry("minecraft:cave_air", AIR_MARKER),
        Map.entry("minecraft:void_air", AIR_MARKER),
        Map.entry("minecraft:glass", "Rock_Crystal_White_Block"),
        Map.entry("minecraft:glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:torch", "Furniture_Crude_Torch"),
        Map.entry("minecraft:wall_torch", "Wood_Torch_Wall"),
        Map.entry("minecraft:soul_torch", "Furniture_Crude_Torch"),
        Map.entry("minecraft:soul_wall_torch", "Wood_Torch_Wall"),
        Map.entry("minecraft:lantern", "Deco_Lantern"),
        Map.entry("minecraft:soul_lantern", "Deco_Lantern"),
        Map.entry("minecraft:ladder", "Furniture_Ancient_Ladder"),
        Map.entry("minecraft:glow_lichen", "Plant_Crop_Mushroom_Glowing_Blue"),
        Map.entry("minecraft:barrier", AIR_MARKER),
        Map.entry("minecraft:light", AIR_MARKER),
        Map.entry("minecraft:structure_void", AIR_MARKER),

        // ============ FLUIDS ============
        // Note: Fluid_Water/Fluid_Lava are the item names in BlockType asset map
        // Water_Source/Lava_Source are internal fluid behavior definitions
        Map.entry("minecraft:water", "Fluid_Water"),
        Map.entry("minecraft:lava", "Fluid_Lava"),

        // ============ STONE VARIANTS ============
        Map.entry("minecraft:stone", "Rock_Stone"),
        Map.entry("minecraft:granite", "Rock_Sandstone_Red"),      // brownish-red stone
        Map.entry("minecraft:polished_granite", "Rock_Sandstone_Red_Brick_Smooth"),
        Map.entry("minecraft:diorite", "Rock_Marble"),             // white speckled
        Map.entry("minecraft:polished_diorite", "Rock_Marble_Brick_Smooth"),
        Map.entry("minecraft:andesite", "Rock_Basalt"),            // gray volcanic
        Map.entry("minecraft:polished_andesite", "Rock_Basalt_Brick_Smooth"),
        Map.entry("minecraft:deepslate", "Rock_Shale"),
        Map.entry("minecraft:cobblestone", "Rock_Stone_Cobble"),
        Map.entry("minecraft:mossy_cobblestone", "Rock_Stone_Cobble_Mossy"),
        Map.entry("minecraft:cobbled_deepslate", "Rock_Shale_Cobble"),
        Map.entry("minecraft:polished_deepslate", "Rock_Shale_Brick_Smooth"),
        Map.entry("minecraft:deepslate_bricks", "Rock_Shale_Brick"),
        Map.entry("minecraft:deepslate_tiles", "Rock_Shale_Brick"),
        Map.entry("minecraft:sandstone", "Rock_Sandstone"),
        Map.entry("minecraft:red_sandstone", "Rock_Sandstone_Red"),
        Map.entry("minecraft:smooth_sandstone", "Rock_Sandstone_Brick_Smooth"),
        Map.entry("minecraft:smooth_red_sandstone", "Rock_Sandstone_Red_Brick_Smooth"),
        Map.entry("minecraft:chiseled_sandstone", "Rock_Sandstone_Brick_Decorative"),
        Map.entry("minecraft:chiseled_red_sandstone", "Rock_Sandstone_Red_Brick_Decorative"),
        Map.entry("minecraft:cut_sandstone", "Rock_Sandstone_Brick"),
        Map.entry("minecraft:cut_red_sandstone", "Rock_Sandstone_Red_Brick"),
        Map.entry("minecraft:smooth_stone", "Rock_Stone_Brick_Smooth"),
        Map.entry("minecraft:tuff", "Rock_Volcanic"),              // volcanic rock
        Map.entry("minecraft:calcite", "Rock_Calcite"),
        Map.entry("minecraft:dripstone_block", "Rock_Calcite"),    // stalactite material

        // ============ DIRT / GRASS ============
        Map.entry("minecraft:grass_block", "Soil_Grass_Sunny"),
        Map.entry("minecraft:dirt", "Soil_Dirt"),
        Map.entry("minecraft:coarse_dirt", "Soil_Dirt_Dry"),
        Map.entry("minecraft:podzol", "Soil_Dirt"),
        Map.entry("minecraft:mycelium", "Soil_Grass_Deep"),
        Map.entry("minecraft:rooted_dirt", "Soil_Dirt"),
        Map.entry("minecraft:mud", "Soil_Dirt"),
        Map.entry("minecraft:muddy_mangrove_roots", "Soil_Dirt"),
        Map.entry("minecraft:packed_mud", "Soil_Dirt"),
        Map.entry("minecraft:farmland", "Soil_Dirt"),
        Map.entry("minecraft:dirt_path", "Soil_Dirt_Dry"),
        Map.entry("minecraft:moss_block", "Soil_Grass_Deep"),

        // ============ SAND / GRAVEL / CLAY ============
        Map.entry("minecraft:sand", "Soil_Gravel_Sand"),
        Map.entry("minecraft:red_sand", "Soil_Gravel_Sand_Red"),
        Map.entry("minecraft:gravel", "Soil_Gravel"),
        Map.entry("minecraft:clay", "Soil_Clay"),
        Map.entry("minecraft:suspicious_sand", "Soil_Gravel_Sand"),
        Map.entry("minecraft:suspicious_gravel", "Soil_Gravel"),

        // ============ STAINED GLASS ============
        Map.entry("minecraft:white_stained_glass", "Rock_Crystal_White_Block"),
        Map.entry("minecraft:white_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:light_gray_stained_glass", "Rock_Crystal_White_Block"),
        Map.entry("minecraft:light_gray_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:gray_stained_glass", "Rock_Crystal_White_Block"),
        Map.entry("minecraft:gray_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:black_stained_glass", "Rock_Crystal_Purple_Block"),
        Map.entry("minecraft:black_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:blue_stained_glass", "Rock_Crystal_Blue_Block"),
        Map.entry("minecraft:blue_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:light_blue_stained_glass", "Rock_Crystal_Cyan_Block"),
        Map.entry("minecraft:light_blue_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:cyan_stained_glass", "Rock_Crystal_Cyan_Block"),
        Map.entry("minecraft:cyan_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:green_stained_glass", "Rock_Crystal_Green_Block"),
        Map.entry("minecraft:green_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:lime_stained_glass", "Rock_Crystal_Green_Block"),
        Map.entry("minecraft:lime_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:pink_stained_glass", "Rock_Crystal_Pink_Block"),
        Map.entry("minecraft:pink_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:magenta_stained_glass", "Rock_Crystal_Pink_Block"),
        Map.entry("minecraft:magenta_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:purple_stained_glass", "Rock_Crystal_Purple_Block"),
        Map.entry("minecraft:purple_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:red_stained_glass", "Rock_Crystal_Red_Block"),
        Map.entry("minecraft:red_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:orange_stained_glass", "Rock_Crystal_Yellow_Block"),
        Map.entry("minecraft:orange_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:yellow_stained_glass", "Rock_Crystal_Yellow_Block"),
        Map.entry("minecraft:yellow_stained_glass_pane", "Furniture_Village_Window"),
        Map.entry("minecraft:brown_stained_glass", "Rock_Crystal_Red_Block"),
        Map.entry("minecraft:brown_stained_glass_pane", "Furniture_Village_Window"),

        // ============ ORES ============
        // Coal -> Cobalt (dark ore)
        Map.entry("minecraft:coal_ore", "Ore_Cobalt"),
        Map.entry("minecraft:deepslate_coal_ore", "Ore_Cobalt_Shale"),
        // Iron
        Map.entry("minecraft:iron_ore", "Ore_Iron_Stone"),
        Map.entry("minecraft:deepslate_iron_ore", "Ore_Iron_Shale"),
        // Gold
        Map.entry("minecraft:gold_ore", "Ore_Gold_Stone"),
        Map.entry("minecraft:deepslate_gold_ore", "Ore_Gold_Shale"),
        // Copper
        Map.entry("minecraft:copper_ore", "Ore_Copper_Stone"),
        Map.entry("minecraft:deepslate_copper_ore", "Ore_Copper_Shale"),
        // Diamond -> Gem
        Map.entry("minecraft:diamond_ore", "Rock_Gem_Diamond"),
        Map.entry("minecraft:deepslate_diamond_ore", "Rock_Gem_Diamond"),
        // Emerald -> Gem
        Map.entry("minecraft:emerald_ore", "Rock_Gem_Emerald"),
        Map.entry("minecraft:deepslate_emerald_ore", "Rock_Gem_Emerald"),
        // Lapis -> Sapphire (blue gem)
        Map.entry("minecraft:lapis_ore", "Rock_Gem_Sapphire"),
        Map.entry("minecraft:deepslate_lapis_ore", "Rock_Gem_Sapphire"),
        // Redstone -> Ruby (red gem)
        Map.entry("minecraft:redstone_ore", "Rock_Gem_Ruby"),
        Map.entry("minecraft:deepslate_redstone_ore", "Rock_Gem_Ruby"),
        // Nether ores
        Map.entry("minecraft:nether_gold_ore", "Ore_Gold_Volcanic"),
        Map.entry("minecraft:nether_quartz_ore", "Rock_Quartzite"),

        // ============ WOOD - OAK ============
        Map.entry("minecraft:oak_log", "Wood_Oak_Trunk"),
        Map.entry("minecraft:oak_wood", "Wood_Oak_Trunk"),
        Map.entry("minecraft:stripped_oak_log", "Wood_Oak_Trunk"),
        Map.entry("minecraft:stripped_oak_wood", "Wood_Oak_Trunk"),
        Map.entry("minecraft:oak_planks", "Wood_Hardwood_Planks"),

        // ============ WOOD - BIRCH ============
        Map.entry("minecraft:birch_log", "Wood_Birch_Trunk"),
        Map.entry("minecraft:birch_wood", "Wood_Birch_Trunk"),
        Map.entry("minecraft:stripped_birch_log", "Wood_Birch_Trunk"),
        Map.entry("minecraft:stripped_birch_wood", "Wood_Birch_Trunk"),
        Map.entry("minecraft:birch_planks", "Wood_Lightwood_Planks"),

        // ============ WOOD - SPRUCE -> FIR ============
        Map.entry("minecraft:spruce_log", "Wood_Fir_Trunk"),
        Map.entry("minecraft:spruce_wood", "Wood_Fir_Trunk"),
        Map.entry("minecraft:stripped_spruce_log", "Wood_Fir_Trunk"),
        Map.entry("minecraft:stripped_spruce_wood", "Wood_Fir_Trunk"),
        Map.entry("minecraft:spruce_planks", "Wood_Softwood_Planks"),

        // ============ WOOD - JUNGLE ============
        Map.entry("minecraft:jungle_log", "Wood_Jungle_Trunk"),
        Map.entry("minecraft:jungle_wood", "Wood_Jungle_Trunk"),
        Map.entry("minecraft:stripped_jungle_log", "Wood_Jungle_Trunk"),
        Map.entry("minecraft:stripped_jungle_wood", "Wood_Jungle_Trunk"),
        Map.entry("minecraft:jungle_planks", "Wood_Tropicalwood_Planks"),

        // ============ WOOD - ACACIA -> DRY ============
        Map.entry("minecraft:acacia_log", "Wood_Dry_Trunk"),
        Map.entry("minecraft:acacia_wood", "Wood_Dry_Trunk"),
        Map.entry("minecraft:stripped_acacia_log", "Wood_Dry_Trunk"),
        Map.entry("minecraft:stripped_acacia_wood", "Wood_Dry_Trunk"),
        Map.entry("minecraft:acacia_planks", "Wood_Drywood_Planks"),

        // ============ WOOD - DARK OAK ============
        Map.entry("minecraft:dark_oak_log", "Wood_Oak_Trunk"),
        Map.entry("minecraft:dark_oak_wood", "Wood_Oak_Trunk"),
        Map.entry("minecraft:stripped_dark_oak_log", "Wood_Oak_Trunk"),
        Map.entry("minecraft:stripped_dark_oak_wood", "Wood_Oak_Trunk"),
        Map.entry("minecraft:dark_oak_planks", "Wood_Darkwood_Planks"),

        // ============ WOOD - MANGROVE ============
        Map.entry("minecraft:mangrove_log", "Wood_Jungle_Trunk"),
        Map.entry("minecraft:mangrove_wood", "Wood_Jungle_Trunk"),
        Map.entry("minecraft:stripped_mangrove_log", "Wood_Jungle_Trunk"),
        Map.entry("minecraft:stripped_mangrove_wood", "Wood_Jungle_Trunk"),
        Map.entry("minecraft:mangrove_planks", "Wood_Tropicalwood_Planks"),
        Map.entry("minecraft:mangrove_roots", "Wood_Jungle_Trunk"),

        // ============ WOOD - CHERRY -> MAPLE ============
        Map.entry("minecraft:cherry_log", "Wood_Maple_Trunk"),
        Map.entry("minecraft:cherry_wood", "Wood_Maple_Trunk"),
        Map.entry("minecraft:stripped_cherry_log", "Wood_Maple_Trunk"),
        Map.entry("minecraft:stripped_cherry_wood", "Wood_Maple_Trunk"),
        Map.entry("minecraft:cherry_planks", "Wood_Hardwood_Planks"),

        // ============ WOOD - CRIMSON / WARPED (Nether) ============
        Map.entry("minecraft:crimson_stem", "Wood_Dry_Trunk"),
        Map.entry("minecraft:stripped_crimson_stem", "Wood_Dry_Trunk"),
        Map.entry("minecraft:crimson_hyphae", "Wood_Dry_Trunk"),
        Map.entry("minecraft:crimson_planks", "Wood_Drywood_Planks"),
        Map.entry("minecraft:warped_stem", "Wood_Jungle_Trunk"),
        Map.entry("minecraft:stripped_warped_stem", "Wood_Jungle_Trunk"),
        Map.entry("minecraft:warped_hyphae", "Wood_Jungle_Trunk"),
        Map.entry("minecraft:warped_planks", "Wood_Tropicalwood_Planks"),

        // ============ LEAVES ============
        Map.entry("minecraft:oak_leaves", "Plant_Leaves_Oak"),
        Map.entry("minecraft:birch_leaves", "Plant_Leaves_Birch"),
        Map.entry("minecraft:spruce_leaves", "Plant_Leaves_Fir"),
        Map.entry("minecraft:jungle_leaves", "Plant_Leaves_Jungle"),
        Map.entry("minecraft:acacia_leaves", "Plant_Leaves_Dry"),
        Map.entry("minecraft:dark_oak_leaves", "Plant_Leaves_Oak"),
        Map.entry("minecraft:azalea_leaves", "Plant_Leaves_Azalea"),
        Map.entry("minecraft:flowering_azalea_leaves", "Plant_Leaves_Azalea"),
        Map.entry("minecraft:mangrove_leaves", "Plant_Leaves_Jungle"),
        Map.entry("minecraft:cherry_leaves", "Plant_Leaves_Maple"),

        // ============ FENCES (mapped to beams for vertical post look) ============
        Map.entry("minecraft:oak_fence", "Wood_Hardwood_Beam"),
        Map.entry("minecraft:oak_fence_gate", "Wood_Hardwood_Beam"),
        Map.entry("minecraft:birch_fence", "Wood_Lightwood_Beam"),
        Map.entry("minecraft:birch_fence_gate", "Wood_Lightwood_Beam"),
        Map.entry("minecraft:spruce_fence", "Wood_Softwood_Beam"),
        Map.entry("minecraft:spruce_fence_gate", "Wood_Softwood_Beam"),
        Map.entry("minecraft:jungle_fence", "Wood_Tropicalwood_Beam"),
        Map.entry("minecraft:jungle_fence_gate", "Wood_Tropicalwood_Beam"),
        Map.entry("minecraft:acacia_fence", "Wood_Drywood_Beam"),
        Map.entry("minecraft:acacia_fence_gate", "Wood_Drywood_Beam"),
        Map.entry("minecraft:dark_oak_fence", "Wood_Darkwood_Beam"),
        Map.entry("minecraft:dark_oak_fence_gate", "Wood_Darkwood_Beam"),
        Map.entry("minecraft:mangrove_fence", "Wood_Tropicalwood_Beam"),
        Map.entry("minecraft:mangrove_fence_gate", "Wood_Tropicalwood_Beam"),
        Map.entry("minecraft:cherry_fence", "Wood_Hardwood_Beam"),
        Map.entry("minecraft:cherry_fence_gate", "Wood_Hardwood_Beam"),
        Map.entry("minecraft:crimson_fence", "Wood_Drywood_Beam"),
        Map.entry("minecraft:crimson_fence_gate", "Wood_Drywood_Beam"),
        Map.entry("minecraft:warped_fence", "Wood_Tropicalwood_Beam"),
        Map.entry("minecraft:warped_fence_gate", "Wood_Tropicalwood_Beam"),
        Map.entry("minecraft:nether_brick_fence", "Rock_Volcanic_Brick_Beam"),

        // ============ STAIRS ============
        // Wood stairs
        Map.entry("minecraft:oak_stairs", "Wood_Hardwood_Stairs"),
        Map.entry("minecraft:birch_stairs", "Wood_Lightwood_Stairs"),
        Map.entry("minecraft:spruce_stairs", "Wood_Softwood_Stairs"),
        Map.entry("minecraft:jungle_stairs", "Wood_Tropicalwood_Stairs"),
        Map.entry("minecraft:acacia_stairs", "Wood_Drywood_Stairs"),
        Map.entry("minecraft:dark_oak_stairs", "Wood_Darkwood_Stairs"),
        Map.entry("minecraft:mangrove_stairs", "Wood_Tropicalwood_Stairs"),
        Map.entry("minecraft:cherry_stairs", "Wood_Hardwood_Stairs"),
        Map.entry("minecraft:crimson_stairs", "Wood_Drywood_Stairs"),
        Map.entry("minecraft:warped_stairs", "Wood_Tropicalwood_Stairs"),
        // Stone stairs
        Map.entry("minecraft:stone_stairs", "Rock_Stone_Cobble_Stairs"),
        Map.entry("minecraft:cobblestone_stairs", "Rock_Stone_Cobble_Stairs"),
        Map.entry("minecraft:mossy_cobblestone_stairs", "Rock_Stone_Cobble_Stairs"),
        Map.entry("minecraft:stone_brick_stairs", "Rock_Stone_Brick_Stairs"),
        Map.entry("minecraft:mossy_stone_brick_stairs", "Rock_Stone_Brick_Stairs"),
        Map.entry("minecraft:granite_stairs", "Rock_Sandstone_Red_Cobble_Stairs"),
        Map.entry("minecraft:polished_granite_stairs", "Rock_Sandstone_Red_Brick_Stairs"),
        Map.entry("minecraft:diorite_stairs", "Rock_Marble_Cobble_Stairs"),
        Map.entry("minecraft:polished_diorite_stairs", "Rock_Marble_Brick_Stairs"),
        Map.entry("minecraft:andesite_stairs", "Rock_Basalt_Cobble_Stairs"),
        Map.entry("minecraft:polished_andesite_stairs", "Rock_Basalt_Brick_Stairs"),
        Map.entry("minecraft:deepslate_brick_stairs", "Rock_Shale_Brick_Stairs"),
        Map.entry("minecraft:deepslate_tile_stairs", "Rock_Shale_Brick_Stairs"),
        Map.entry("minecraft:cobbled_deepslate_stairs", "Rock_Shale_Cobble_Stairs"),
        Map.entry("minecraft:polished_deepslate_stairs", "Rock_Shale_Brick_Stairs"),
        Map.entry("minecraft:brick_stairs", "Soil_Clay_Brick_Stairs"),
        Map.entry("minecraft:sandstone_stairs", "Rock_Sandstone_Cobble_Stairs"),
        Map.entry("minecraft:smooth_sandstone_stairs", "Rock_Sandstone_Brick_Stairs"),
        Map.entry("minecraft:red_sandstone_stairs", "Rock_Sandstone_Red_Cobble_Stairs"),
        Map.entry("minecraft:smooth_red_sandstone_stairs", "Rock_Sandstone_Red_Brick_Stairs"),
        Map.entry("minecraft:nether_brick_stairs", "Rock_Volcanic_Brick_Stairs"),
        Map.entry("minecraft:quartz_stairs", "Rock_Quartzite_Brick_Stairs"),
        Map.entry("minecraft:prismarine_stairs", "Rock_Aqua_Cobble_Stairs"),
        Map.entry("minecraft:prismarine_brick_stairs", "Rock_Aqua_Brick_Stairs"),
        Map.entry("minecraft:dark_prismarine_stairs", "Rock_Aqua_Brick_Stairs"),
        Map.entry("minecraft:purpur_stairs", "Rock_Marble_Brick_Stairs"),
        Map.entry("minecraft:end_stone_brick_stairs", "Rock_Chalk_Brick_Stairs"),
        Map.entry("minecraft:blackstone_stairs", "Rock_Shale_Cobble_Stairs"),
        Map.entry("minecraft:polished_blackstone_stairs", "Rock_Shale_Brick_Stairs"),
        Map.entry("minecraft:polished_blackstone_brick_stairs", "Rock_Shale_Brick_Stairs"),
        Map.entry("minecraft:mud_brick_stairs", "Soil_Clay_Ocean_Brick_Stairs"),

        // ============ SLABS (map to base material) ============
        // Wood slabs
        Map.entry("minecraft:oak_slab", "Wood_Hardwood_Planks"),
        Map.entry("minecraft:birch_slab", "Wood_Lightwood_Planks"),
        Map.entry("minecraft:spruce_slab", "Wood_Softwood_Planks"),
        Map.entry("minecraft:jungle_slab", "Wood_Tropicalwood_Planks"),
        Map.entry("minecraft:acacia_slab", "Wood_Drywood_Planks"),
        Map.entry("minecraft:dark_oak_slab", "Wood_Darkwood_Planks"),
        Map.entry("minecraft:mangrove_slab", "Wood_Tropicalwood_Planks"),
        Map.entry("minecraft:cherry_slab", "Wood_Hardwood_Planks"),
        Map.entry("minecraft:crimson_slab", "Wood_Drywood_Planks"),
        Map.entry("minecraft:warped_slab", "Wood_Tropicalwood_Planks"),
        // Stone slabs
        Map.entry("minecraft:stone_slab", "Rock_Stone_Brick_Half"),
        Map.entry("minecraft:smooth_stone_slab", "Rock_Stone_Brick_Smooth_Half"),
        Map.entry("minecraft:cobblestone_slab", "Rock_Stone_Cobble_Half"),
        Map.entry("minecraft:mossy_cobblestone_slab", "Rock_Stone_Cobble_Mossy_Half"),
        Map.entry("minecraft:stone_brick_slab", "Rock_Stone_Brick_Half"),
        Map.entry("minecraft:mossy_stone_brick_slab", "Rock_Stone_Brick_Half"),
        Map.entry("minecraft:granite_slab", "Rock_Sandstone_Red_Cobble_Half"),
        Map.entry("minecraft:polished_granite_slab", "Rock_Sandstone_Red_Brick_Half"),
        Map.entry("minecraft:diorite_slab", "Rock_Marble_Cobble_Half"),
        Map.entry("minecraft:polished_diorite_slab", "Rock_Marble_Brick_Half"),
        Map.entry("minecraft:andesite_slab", "Rock_Basalt_Cobble_Half"),
        Map.entry("minecraft:polished_andesite_slab", "Rock_Basalt_Brick_Half"),
        Map.entry("minecraft:deepslate_brick_slab", "Rock_Shale_Brick_Half"),
        Map.entry("minecraft:deepslate_tile_slab", "Rock_Shale_Brick_Half"),
        Map.entry("minecraft:cobbled_deepslate_slab", "Rock_Shale_Cobble_Half"),
        Map.entry("minecraft:polished_deepslate_slab", "Rock_Shale_Brick_Smooth_Half"),
        Map.entry("minecraft:brick_slab", "Soil_Clay_Brick_Half"),
        Map.entry("minecraft:sandstone_slab", "Rock_Sandstone_Cobble_Half"),
        Map.entry("minecraft:smooth_sandstone_slab", "Rock_Sandstone_Brick_Smooth_Half"),
        Map.entry("minecraft:cut_sandstone_slab", "Rock_Sandstone_Brick_Half"),
        Map.entry("minecraft:red_sandstone_slab", "Rock_Sandstone_Red_Cobble_Half"),
        Map.entry("minecraft:smooth_red_sandstone_slab", "Rock_Sandstone_Red_Brick_Smooth_Half"),
        Map.entry("minecraft:cut_red_sandstone_slab", "Rock_Sandstone_Red_Brick_Half"),
        Map.entry("minecraft:nether_brick_slab", "Rock_Volcanic_Brick_Half"),
        Map.entry("minecraft:quartz_slab", "Rock_Quartzite_Brick_Half"),
        Map.entry("minecraft:prismarine_slab", "Rock_Aqua_Cobble_Half"),
        Map.entry("minecraft:prismarine_brick_slab", "Rock_Aqua_Brick_Half"),
        Map.entry("minecraft:dark_prismarine_slab", "Rock_Aqua_Brick_Half"),
        Map.entry("minecraft:purpur_slab", "Rock_Marble_Brick_Half"),
        Map.entry("minecraft:end_stone_brick_slab", "Rock_Chalk_Brick_Half"),
        Map.entry("minecraft:blackstone_slab", "Rock_Shale_Cobble_Half"),
        Map.entry("minecraft:polished_blackstone_slab", "Rock_Shale_Brick_Half"),
        Map.entry("minecraft:polished_blackstone_brick_slab", "Rock_Shale_Brick_Half"),
        Map.entry("minecraft:mud_brick_slab", "Soil_Clay_Ocean_Brick_Half"),

        // ============ WALLS ============
        Map.entry("minecraft:cobblestone_wall", "Rock_Stone_Cobble_Wall"),
        Map.entry("minecraft:mossy_cobblestone_wall", "Rock_Stone_Cobble_Wall"),
        Map.entry("minecraft:stone_brick_wall", "Rock_Stone_Brick_Wall"),
        Map.entry("minecraft:mossy_stone_brick_wall", "Rock_Stone_Brick_Wall"),
        Map.entry("minecraft:granite_wall", "Rock_Sandstone_Red_Cobble_Wall"),
        Map.entry("minecraft:diorite_wall", "Rock_Marble_Cobble_Wall"),
        Map.entry("minecraft:andesite_wall", "Rock_Basalt_Cobble_Wall"),
        Map.entry("minecraft:deepslate_brick_wall", "Rock_Shale_Brick_Wall"),
        Map.entry("minecraft:deepslate_tile_wall", "Rock_Shale_Brick_Wall"),
        Map.entry("minecraft:cobbled_deepslate_wall", "Rock_Shale_Cobble_Wall"),
        Map.entry("minecraft:polished_deepslate_wall", "Rock_Shale_Brick_Wall"),
        Map.entry("minecraft:brick_wall", "Soil_Clay_Brick_Wall"),
        Map.entry("minecraft:sandstone_wall", "Rock_Sandstone_Cobble_Wall"),
        Map.entry("minecraft:red_sandstone_wall", "Rock_Sandstone_Red_Cobble_Wall"),
        Map.entry("minecraft:nether_brick_wall", "Rock_Volcanic_Brick_Wall"),
        Map.entry("minecraft:red_nether_brick_wall", "Rock_Volcanic_Brick_Wall"),
        Map.entry("minecraft:prismarine_wall", "Rock_Aqua_Cobble_Wall"),
        Map.entry("minecraft:end_stone_brick_wall", "Rock_Chalk_Brick_Wall"),
        Map.entry("minecraft:blackstone_wall", "Rock_Shale_Cobble_Wall"),
        Map.entry("minecraft:polished_blackstone_wall", "Rock_Shale_Brick_Wall"),
        Map.entry("minecraft:polished_blackstone_brick_wall", "Rock_Shale_Brick_Wall"),
        Map.entry("minecraft:mud_brick_wall", "Soil_Clay_Ocean_Brick_Wall"),

        // ============ BEDROCK ============
        Map.entry("minecraft:bedrock", "Rock_Bedrock"),

        // ============ SNOW / ICE ============
        Map.entry("minecraft:snow", "Soil_Snow"),
        Map.entry("minecraft:snow_block", "Soil_Snow"),
        Map.entry("minecraft:powder_snow", "Soil_Snow"),
        Map.entry("minecraft:ice", "Rock_Ice"),
        Map.entry("minecraft:packed_ice", "Rock_Ice"),
        Map.entry("minecraft:blue_ice", "Rock_Ice"),
        Map.entry("minecraft:frosted_ice", "Rock_Ice"),

        // ============ BRICKS ============
        Map.entry("minecraft:bricks", "Soil_Clay_Brick"),
        Map.entry("minecraft:stone_bricks", "Rock_Stone_Brick"),
        Map.entry("minecraft:mossy_stone_bricks", "Rock_Stone_Brick_Mossy"),
        Map.entry("minecraft:cracked_stone_bricks", "Rock_Stone_Brick"),
        Map.entry("minecraft:chiseled_stone_bricks", "Rock_Stone_Brick_Decorative"),
        Map.entry("minecraft:infested_stone", "Rock_Stone"),
        Map.entry("minecraft:infested_cobblestone", "Rock_Stone_Cobble"),
        Map.entry("minecraft:infested_stone_bricks", "Rock_Stone_Brick"),
        Map.entry("minecraft:infested_mossy_stone_bricks", "Rock_Stone_Brick_Mossy"),
        Map.entry("minecraft:infested_cracked_stone_bricks", "Rock_Stone_Brick"),
        Map.entry("minecraft:infested_chiseled_stone_bricks", "Rock_Stone_Brick_Decorative"),
        Map.entry("minecraft:infested_deepslate", "Rock_Shale"),
        Map.entry("minecraft:mud_bricks", "Soil_Clay_Ocean_Brick"),

        // ============ PRISMARINE ============
        Map.entry("minecraft:prismarine", "Rock_Aqua"),
        Map.entry("minecraft:prismarine_bricks", "Rock_Aqua_Brick"),
        Map.entry("minecraft:dark_prismarine", "Rock_Aqua_Brick"),
        Map.entry("minecraft:sea_lantern", "Rock_Aqua_Brick_Ornate"),

        // ============ TERRACOTTA ============
        Map.entry("minecraft:terracotta", "Soil_Clay"),
        Map.entry("minecraft:white_terracotta", "Soil_Clay_White"),
        Map.entry("minecraft:orange_terracotta", "Soil_Clay_Orange"),
        Map.entry("minecraft:magenta_terracotta", "Soil_Clay_Purple"),
        Map.entry("minecraft:light_blue_terracotta", "Soil_Clay_Cyan"),
        Map.entry("minecraft:yellow_terracotta", "Soil_Clay_Yellow"),
        Map.entry("minecraft:lime_terracotta", "Soil_Clay_Lime"),
        Map.entry("minecraft:pink_terracotta", "Soil_Clay_Pink"),
        Map.entry("minecraft:gray_terracotta", "Soil_Clay_Grey"),
        Map.entry("minecraft:light_gray_terracotta", "Soil_Clay_Grey"),
        Map.entry("minecraft:cyan_terracotta", "Soil_Clay_Cyan"),
        Map.entry("minecraft:purple_terracotta", "Soil_Clay_Purple"),
        Map.entry("minecraft:blue_terracotta", "Soil_Clay_Blue"),
        Map.entry("minecraft:brown_terracotta", "Soil_Clay_Orange"),
        Map.entry("minecraft:green_terracotta", "Soil_Clay_Green"),
        Map.entry("minecraft:red_terracotta", "Soil_Clay_Red"),
        Map.entry("minecraft:black_terracotta", "Soil_Clay_Black"),

        // ============ GLAZED TERRACOTTA ============
        Map.entry("minecraft:white_glazed_terracotta", "Soil_Clay_Smooth_White"),
        Map.entry("minecraft:orange_glazed_terracotta", "Soil_Clay_Smooth_Orange"),
        Map.entry("minecraft:magenta_glazed_terracotta", "Soil_Clay_Smooth_Purple"),
        Map.entry("minecraft:light_blue_glazed_terracotta", "Soil_Clay_Smooth_Cyan"),
        Map.entry("minecraft:yellow_glazed_terracotta", "Soil_Clay_Smooth_Yellow"),
        Map.entry("minecraft:lime_glazed_terracotta", "Soil_Clay_Smooth_Lime"),
        Map.entry("minecraft:pink_glazed_terracotta", "Soil_Clay_Smooth_Pink"),
        Map.entry("minecraft:gray_glazed_terracotta", "Soil_Clay_Smooth_Grey"),
        Map.entry("minecraft:light_gray_glazed_terracotta", "Soil_Clay_Smooth_Grey"),
        Map.entry("minecraft:cyan_glazed_terracotta", "Soil_Clay_Smooth_Cyan"),
        Map.entry("minecraft:purple_glazed_terracotta", "Soil_Clay_Smooth_Purple"),
        Map.entry("minecraft:blue_glazed_terracotta", "Soil_Clay_Smooth_Blue"),
        Map.entry("minecraft:brown_glazed_terracotta", "Soil_Clay_Smooth_Orange"),
        Map.entry("minecraft:green_glazed_terracotta", "Soil_Clay_Smooth_Green"),
        Map.entry("minecraft:red_glazed_terracotta", "Soil_Clay_Smooth_Red"),
        Map.entry("minecraft:black_glazed_terracotta", "Soil_Clay_Smooth_Black"),

        // ============ CONCRETE ============
        Map.entry("minecraft:white_concrete", "Soil_Clay_Smooth_White"),
        Map.entry("minecraft:orange_concrete", "Soil_Clay_Smooth_Orange"),
        Map.entry("minecraft:magenta_concrete", "Soil_Clay_Smooth_Purple"),
        Map.entry("minecraft:light_blue_concrete", "Soil_Clay_Smooth_Cyan"),
        Map.entry("minecraft:yellow_concrete", "Soil_Clay_Smooth_Yellow"),
        Map.entry("minecraft:lime_concrete", "Soil_Clay_Smooth_Lime"),
        Map.entry("minecraft:pink_concrete", "Soil_Clay_Smooth_Pink"),
        Map.entry("minecraft:gray_concrete", "Soil_Clay_Smooth_Grey"),
        Map.entry("minecraft:light_gray_concrete", "Soil_Clay_Smooth_Grey"),
        Map.entry("minecraft:cyan_concrete", "Soil_Clay_Smooth_Cyan"),
        Map.entry("minecraft:purple_concrete", "Soil_Clay_Smooth_Purple"),
        Map.entry("minecraft:blue_concrete", "Soil_Clay_Smooth_Blue"),
        Map.entry("minecraft:brown_concrete", "Soil_Clay_Smooth_Orange"),
        Map.entry("minecraft:green_concrete", "Soil_Clay_Smooth_Green"),
        Map.entry("minecraft:red_concrete", "Soil_Clay_Smooth_Red"),
        Map.entry("minecraft:black_concrete", "Soil_Clay_Smooth_Black"),
        Map.entry("minecraft:white_concrete_powder", "Soil_Clay_White"),
        Map.entry("minecraft:black_concrete_powder", "Soil_Clay_Black"),

        // ============ NETHER ============
        Map.entry("minecraft:netherrack", "Rock_Volcanic"),
        Map.entry("minecraft:nether_bricks", "Rock_Volcanic_Brick"),
        Map.entry("minecraft:red_nether_bricks", "Rock_Volcanic_Brick"),
        Map.entry("minecraft:cracked_nether_bricks", "Rock_Volcanic_Brick"),
        Map.entry("minecraft:chiseled_nether_bricks", "Rock_Volcanic_Brick_Decorative"),
        Map.entry("minecraft:soul_sand", "Soil_Dirt_Burnt"),
        Map.entry("minecraft:soul_soil", "Soil_Dirt_Burnt"),
        Map.entry("minecraft:basalt", "Rock_Basalt"),
        Map.entry("minecraft:polished_basalt", "Rock_Basalt_Brick_Smooth"),
        Map.entry("minecraft:smooth_basalt", "Rock_Basalt_Brick_Smooth"),
        Map.entry("minecraft:blackstone", "Rock_Shale"),
        Map.entry("minecraft:polished_blackstone", "Rock_Shale_Brick_Smooth"),
        Map.entry("minecraft:polished_blackstone_bricks", "Rock_Shale_Brick"),
        Map.entry("minecraft:cracked_polished_blackstone_bricks", "Rock_Shale_Brick"),
        Map.entry("minecraft:chiseled_polished_blackstone", "Rock_Shale_Brick_Decorative"),
        Map.entry("minecraft:gilded_blackstone", "Rock_Shale_Brick_Ornate"),
        Map.entry("minecraft:glowstone", "Rock_Crystal_Yellow_Block"),
        Map.entry("minecraft:magma_block", "Rock_Volcanic_Cracked_Lava"),
        Map.entry("minecraft:crying_obsidian", "Rock_Shale"),
        Map.entry("minecraft:ancient_debris", "Ore_Adamantite_Magma"),
        Map.entry("minecraft:nether_wart_block", "Rock_Volcanic"),
        Map.entry("minecraft:warped_wart_block", "Rock_Aqua"),
        Map.entry("minecraft:shroomlight", "Rock_Quartzite"),

        // ============ END ============
        Map.entry("minecraft:end_stone", "Rock_Chalk"),
        Map.entry("minecraft:end_stone_bricks", "Rock_Chalk_Brick"),
        Map.entry("minecraft:obsidian", "Rock_Shale"),
        Map.entry("minecraft:purpur_block", "Rock_Marble"),
        Map.entry("minecraft:purpur_pillar", "Rock_Marble_Brick_Pillar_Middle"),

        // ============ QUARTZ ============
        Map.entry("minecraft:quartz_block", "Rock_Quartzite"),
        Map.entry("minecraft:smooth_quartz", "Rock_Quartzite_Brick_Smooth"),
        Map.entry("minecraft:chiseled_quartz_block", "Rock_Quartzite_Brick_Decorative"),
        Map.entry("minecraft:quartz_bricks", "Rock_Quartzite_Brick"),
        Map.entry("minecraft:quartz_pillar", "Rock_Quartzite_Brick_Pillar_Middle"),

        // ============ WOOL ============
        Map.entry("minecraft:white_wool", "Cloth_Block_Wool_White"),
        Map.entry("minecraft:black_wool", "Cloth_Block_Wool_Black"),
        Map.entry("minecraft:gray_wool", "Cloth_Block_Wool_Gray"),
        Map.entry("minecraft:light_gray_wool", "Cloth_Block_Wool_Gray_Light"),
        Map.entry("minecraft:brown_wool", "Cloth_Block_Wool_Orange"), // no brown in Hytale
        Map.entry("minecraft:red_wool", "Cloth_Block_Wool_Red"),
        Map.entry("minecraft:orange_wool", "Cloth_Block_Wool_Orange"),
        Map.entry("minecraft:yellow_wool", "Cloth_Block_Wool_Yellow"),
        Map.entry("minecraft:lime_wool", "Cloth_Block_Wool_Green_Light"),
        Map.entry("minecraft:green_wool", "Cloth_Block_Wool_Green"),
        Map.entry("minecraft:cyan_wool", "Cloth_Block_Wool_Cyan"),
        Map.entry("minecraft:light_blue_wool", "Cloth_Block_Wool_Blue_Light"),
        Map.entry("minecraft:blue_wool", "Cloth_Block_Wool_Blue"),
        Map.entry("minecraft:purple_wool", "Cloth_Block_Wool_Purple"),
        Map.entry("minecraft:magenta_wool", "Cloth_Block_Wool_Purple_Light"),
        Map.entry("minecraft:pink_wool", "Cloth_Block_Wool_Pink"),

        // ============ MISC ============
        Map.entry("minecraft:bone_block", "Rock_Chalk"),
        Map.entry("minecraft:sculk", "Rock_Shale"),
        Map.entry("minecraft:sculk_catalyst", "Rock_Shale"),
        Map.entry("minecraft:sculk_shrieker", "Rock_Shale"),
        Map.entry("minecraft:sculk_vein", AIR_MARKER),
        Map.entry("minecraft:amethyst_block", "Rock_Gem_Voidstone"),
        Map.entry("minecraft:budding_amethyst", "Rock_Gem_Voidstone"),
        Map.entry("minecraft:raw_iron_block", "Ore_Iron_Stone"),
        Map.entry("minecraft:raw_copper_block", "Ore_Copper_Stone"),
        Map.entry("minecraft:raw_gold_block", "Ore_Gold_Stone"),
        Map.entry("minecraft:iron_block", "Ore_Iron_Stone"),
        Map.entry("minecraft:gold_block", "Rock_Gold_Brick"),
        Map.entry("minecraft:copper_block", "Ore_Copper_Stone"),
        Map.entry("minecraft:exposed_copper", "Ore_Copper_Stone"),
        Map.entry("minecraft:weathered_copper", "Ore_Copper_Stone"),
        Map.entry("minecraft:oxidized_copper", "Ore_Copper_Stone"),
        Map.entry("minecraft:diamond_block", "Rock_Gem_Diamond"),
        Map.entry("minecraft:emerald_block", "Rock_Gem_Emerald"),
        Map.entry("minecraft:lapis_block", "Rock_Gem_Sapphire"),
        Map.entry("minecraft:redstone_block", "Rock_Gem_Ruby"),
        Map.entry("minecraft:coal_block", "Rock_Shale"),
        Map.entry("minecraft:netherite_block", "Ore_Adamantite"),
        Map.entry("minecraft:honeycomb_block", "Soil_Clay_Yellow"),
        Map.entry("minecraft:hay_block", "Soil_Clay_Yellow"),
        Map.entry("minecraft:dried_kelp_block", "Soil_Grass_Deep"),
        Map.entry("minecraft:sponge", "Soil_Clay_Yellow"),
        Map.entry("minecraft:wet_sponge", "Soil_Clay_Ocean"),

        // ============ METAL / IRON ============
        // Iron bars (fence-like)
        Map.entry("minecraft:iron_bars", "Deco_Iron_Bars"),
        // Chains
        Map.entry("minecraft:chain", "Deco_Iron_Chain_Small"),
        // Doors and trapdoors (Temple_Dark uses Rock_Shale, closest to iron/metal aesthetic)
        Map.entry("minecraft:iron_door", "Furniture_Temple_Dark_Door"),
        Map.entry("minecraft:iron_trapdoor", "Furniture_Temple_Dark_Trapdoor"),
        // Heavy weighted pressure plate (iron)
        Map.entry("minecraft:heavy_weighted_pressure_plate", "Deco_Iron_Bars_Platforms"),
        // Light weighted pressure plate (gold) - map to iron platform as closest
        Map.entry("minecraft:light_weighted_pressure_plate", "Deco_Iron_Bars_Platforms"),
        // Lightning rod
        Map.entry("minecraft:lightning_rod", "Deco_Iron_Chain_Small"),
        // Anvils
        Map.entry("minecraft:anvil", "Deco_Iron_Stack"),
        Map.entry("minecraft:chipped_anvil", "Deco_Iron_Stack"),
        Map.entry("minecraft:damaged_anvil", "Deco_Iron_Stack"),
        // Cauldron
        Map.entry("minecraft:cauldron", "Alchemy_Cauldron"),
        Map.entry("minecraft:water_cauldron", "Alchemy_Cauldron"),
        Map.entry("minecraft:lava_cauldron", "Alchemy_Cauldron"),
        Map.entry("minecraft:powder_snow_cauldron", "Alchemy_Cauldron"),
        // Hopper
        Map.entry("minecraft:hopper", "Deco_Iron_Stack"),

        // ============ DECORATIVE ============
        Map.entry("minecraft:cobweb", "Deco_SpiderWeb"),
        Map.entry("minecraft:vine", "Plant_Vine_Wall"),

        // ============ SKULLS / HEADS ============
        Map.entry("minecraft:skeleton_skull", "Deco_Bone_Skull_Feran"),
        Map.entry("minecraft:skeleton_wall_skull", "Deco_Bone_Skull_Feran"),
        Map.entry("minecraft:wither_skeleton_skull", "Deco_Bone_Skull_Feran"),
        Map.entry("minecraft:wither_skeleton_wall_skull", "Deco_Bone_Skull_Feran"),
        Map.entry("minecraft:zombie_head", "Deco_Bone_Skull_Feran"),
        Map.entry("minecraft:zombie_wall_head", "Deco_Bone_Skull_Feran"),
        Map.entry("minecraft:player_head", "Deco_Bone_Skull_Feran"),
        Map.entry("minecraft:player_wall_head", "Deco_Bone_Skull_Feran"),
        Map.entry("minecraft:creeper_head", "Deco_Bone_Skull_Feran"),
        Map.entry("minecraft:creeper_wall_head", "Deco_Bone_Skull_Feran"),
        Map.entry("minecraft:dragon_head", "Deco_Bone_Skull_Feran"),
        Map.entry("minecraft:dragon_wall_head", "Deco_Bone_Skull_Feran"),
        Map.entry("minecraft:piglin_head", "Deco_Bone_Skull_Feran"),
        Map.entry("minecraft:piglin_wall_head", "Deco_Bone_Skull_Feran"),

        // ============ GRASS / FERNS (plant blocks) ============
        // Short grass variants
        Map.entry("minecraft:short_grass", "Plant_Grass_Sharp"),
        Map.entry("minecraft:grass", "Plant_Grass_Sharp_Wild"), // legacy name
        // Tall grass
        Map.entry("minecraft:tall_grass", "Plant_Grass_Sharp_Wild"),
        // Ferns
        Map.entry("minecraft:fern", "Plant_Fern"),
        Map.entry("minecraft:large_fern", "Plant_Fern_Tall"),
        // Snowy grass (when in snowy biomes)
        Map.entry("minecraft:snowy_grass", "Plant_Grass_Snowy"),
        // Seagrass (map to wet grass)
        Map.entry("minecraft:seagrass", "Plant_Grass_Wet"),
        Map.entry("minecraft:tall_seagrass", "Plant_Grass_Wet_Tall"),
        // Crops
        Map.entry("minecraft:wheat", "Plant_Seaweed_Arid_Yellow"),
        // Dead bush
        Map.entry("minecraft:dead_bush", "Plant_Bush_Dead"),
        // Kelp (underwater plants)
        Map.entry("minecraft:kelp", "Plant_Seaweed_Grass_Tall"),
        Map.entry("minecraft:kelp_plant", "Plant_Seaweed_Grass_Tall"),

        // ============ FLOWERS ============
        Map.entry("minecraft:poppy", "Plant_Flower_Common_Red"),
        Map.entry("minecraft:dandelion", "Plant_Flower_Common_Yellow"),
        Map.entry("minecraft:blue_orchid", "Plant_Flower_Orchid_Blue"),
        Map.entry("minecraft:allium", "Plant_Flower_Common_Purple"),
        Map.entry("minecraft:azure_bluet", "Plant_Flower_Orchid_Cyan"),
        Map.entry("minecraft:red_tulip", "Plant_Flower_Flax_Pink"),
        Map.entry("minecraft:orange_tulip", "Plant_Flower_Flax_Orange"),
        Map.entry("minecraft:white_tulip", "Plant_Flower_Flax_White"),
        Map.entry("minecraft:pink_tulip", "Plant_Flower_Flax_Pink"),
        Map.entry("minecraft:oxeye_daisy", "Plant_Flower_Common_White"),
        Map.entry("minecraft:cornflower", "Plant_Flower_Common_Blue"),
        Map.entry("minecraft:lily_of_the_valley", "Plant_Flower_Common_White"),
        Map.entry("minecraft:wither_rose", "Plant_Flower_Poisoned_Orange"),
        Map.entry("minecraft:sunflower", "Plant_Flower_Tall_Yellow"),
        Map.entry("minecraft:lilac", "Plant_Flower_Tall_Purple"),
        Map.entry("minecraft:rose_bush", "Plant_Flower_Tall_Red"),
        Map.entry("minecraft:peony", "Plant_Flower_Tall_Pink"),
        Map.entry("minecraft:torchflower", "Plant_Flower_Common_Yellow"),
        Map.entry("minecraft:pitcher_plant", "Plant_Flower_Tall_Purple"),

        // ============ PISTONS / REDSTONE (NO EQUIVALENTS) ============
        Map.entry("minecraft:piston", AIR_MARKER),
        Map.entry("minecraft:sticky_piston", AIR_MARKER),
        Map.entry("minecraft:piston_head", AIR_MARKER),
        Map.entry("minecraft:moving_piston", AIR_MARKER),
        Map.entry("minecraft:dispenser", AIR_MARKER),
        Map.entry("minecraft:dropper", AIR_MARKER),
        Map.entry("minecraft:observer", AIR_MARKER),
        Map.entry("minecraft:lever", "Deco_Lever"),
        // Buttons - no proper Hytale equivalent, skip placement
        Map.entry("minecraft:stone_button", AIR_MARKER),
        Map.entry("minecraft:oak_button", AIR_MARKER),
        Map.entry("minecraft:birch_button", AIR_MARKER),
        Map.entry("minecraft:spruce_button", AIR_MARKER),
        Map.entry("minecraft:jungle_button", AIR_MARKER),
        Map.entry("minecraft:acacia_button", AIR_MARKER),
        Map.entry("minecraft:dark_oak_button", AIR_MARKER),
        Map.entry("minecraft:mangrove_button", AIR_MARKER),
        Map.entry("minecraft:cherry_button", AIR_MARKER),
        Map.entry("minecraft:crimson_button", AIR_MARKER),
        Map.entry("minecraft:warped_button", AIR_MARKER),
        Map.entry("minecraft:polished_blackstone_button", AIR_MARKER),

        // ============ ITEM FRAMES ============
        Map.entry("minecraft:item_frame", "Deco_Map"),
        Map.entry("minecraft:glow_item_frame", "Deco_Map"),

        // ============ DOORS / TRAPDOORS ============
        // Wood trapdoors
        Map.entry("minecraft:oak_trapdoor", "Furniture_Village_Trapdoor"),
        Map.entry("minecraft:birch_trapdoor", "Furniture_Crude_Trapdoor"),
        Map.entry("minecraft:spruce_trapdoor", "Furniture_Crude_Trapdoor"),
        Map.entry("minecraft:jungle_trapdoor", "Furniture_Jungle_Trapdoor"),
        Map.entry("minecraft:acacia_trapdoor", "Furniture_Desert_Trapdoor"),
        Map.entry("minecraft:dark_oak_trapdoor", "Furniture_Lumberjack_Trapdoor"),
        Map.entry("minecraft:mangrove_trapdoor", "Furniture_Jungle_Trapdoor"),
        Map.entry("minecraft:cherry_trapdoor", "Furniture_Village_Trapdoor"),
        Map.entry("minecraft:crimson_trapdoor", "Furniture_Desert_Trapdoor"),
        Map.entry("minecraft:warped_trapdoor", "Furniture_Jungle_Trapdoor"),
        // Wood doors
        Map.entry("minecraft:oak_door", "Furniture_Village_Door"),
        Map.entry("minecraft:birch_door", "Furniture_Crude_Door"),
        Map.entry("minecraft:spruce_door", "Furniture_Crude_Door"),
        Map.entry("minecraft:jungle_door", "Furniture_Jungle_Door"),
        Map.entry("minecraft:acacia_door", "Furniture_Desert_Door"),
        Map.entry("minecraft:dark_oak_door", "Furniture_Lumberjack_Door"),
        Map.entry("minecraft:mangrove_door", "Furniture_Jungle_Door"),
        Map.entry("minecraft:cherry_door", "Furniture_Village_Door"),
        Map.entry("minecraft:crimson_door", "Furniture_Desert_Door"),
        Map.entry("minecraft:warped_door", "Furniture_Jungle_Door"),

        // ============ PORTALS (no equivalent - skip or use rock) ============
        Map.entry("minecraft:end_portal", AIR_MARKER),
        Map.entry("minecraft:end_portal_frame", "Rock_Shale"),
        Map.entry("minecraft:nether_portal", AIR_MARKER),
        Map.entry("minecraft:end_gateway", AIR_MARKER),

        // ============ JUKEBOX / NOTE BLOCKS ============
        Map.entry("minecraft:jukebox", "Wood_Hardwood_Planks"),
        Map.entry("minecraft:note_block", "Wood_Hardwood_Planks"),

        // ============ CARPETS (flat roof blocks for thin profile) ============
        Map.entry("minecraft:white_carpet", "Cloth_Roof_White_Flat"),
        Map.entry("minecraft:black_carpet", "Cloth_Roof_Leather_Flat"),
        Map.entry("minecraft:gray_carpet", "Cloth_Roof_Hide_Flat"),
        Map.entry("minecraft:light_gray_carpet", "Cloth_Roof_White_Flat"),
        Map.entry("minecraft:brown_carpet", "Cloth_Roof_Hide_Flat"),
        Map.entry("minecraft:red_carpet", "Cloth_Roof_Red_Flat"),
        Map.entry("minecraft:orange_carpet", "Cloth_Roof_Orange_Flat"),
        Map.entry("minecraft:yellow_carpet", "Cloth_Roof_Yellow_Flat"),
        Map.entry("minecraft:lime_carpet", "Cloth_Roof_Green_Flat"),
        Map.entry("minecraft:green_carpet", "Cloth_Roof_Green_Flat"),
        Map.entry("minecraft:cyan_carpet", "Cloth_Roof_Blue_Flat"),
        Map.entry("minecraft:light_blue_carpet", "Cloth_Roof_Blue_Flat"),
        Map.entry("minecraft:blue_carpet", "Cloth_Roof_Blue_Flat"),
        Map.entry("minecraft:purple_carpet", "Cloth_Roof_Blue_Flat"),
        Map.entry("minecraft:magenta_carpet", "Cloth_Roof_Red_Flat"),
        Map.entry("minecraft:pink_carpet", "Cloth_Roof_Red_Flat"),
        Map.entry("minecraft:moss_carpet", "Soil_Grass_Deep"),

        // ============ REDSTONE TORCHES ============
        Map.entry("minecraft:redstone_torch", "Wood_Torch_Wall"),
        Map.entry("minecraft:redstone_wall_torch", "Wood_Torch_Wall"),

        // ============ MUSHROOMS ============
        Map.entry("minecraft:brown_mushroom", "Plant_Crop_Mushroom_Common_Brown"),
        Map.entry("minecraft:red_mushroom", "Plant_Crop_Mushroom_Cap_Red"),
        Map.entry("minecraft:brown_mushroom_block", "Plant_Crop_Mushroom_Block_Brown"),
        Map.entry("minecraft:red_mushroom_block", "Plant_Crop_Mushroom_Block_Red"),
        Map.entry("minecraft:mushroom_stem", "Wood_Softwood_Trunk")
    );

    private BlockMapper() {}

    /**
     * Convert MC block ID to Hytale block type.
     * @param mcBlockId Minecraft namespaced block ID (e.g., "minecraft:stone")
     * @return Hytale block type string, or null for air blocks
     */
    public static String toHytale(String mcBlockId) {
        if (mcBlockId == null) return null;

        // Normalize: ensure minecraft: prefix
        var normalized = mcBlockId.contains(":") ? mcBlockId : "minecraft:" + mcBlockId;

        // Strip block state (e.g., "minecraft:grass_block[snowy=false]" -> "minecraft:grass_block")
        var bracketIndex = normalized.indexOf('[');
        if (bracketIndex > 0) {
            normalized = normalized.substring(0, bracketIndex);
        }

        var result = BLOCK_MAP.getOrDefault(normalized.toLowerCase(), DEFAULT_BLOCK);
        return AIR_MARKER.equals(result) ? null : result;
    }

    /**
     * Check if a block should be treated as air (not placed).
     */
    public static boolean isAir(String mcBlockId) {
        return toHytale(mcBlockId) == null;
    }

    /**
     * MC facing direction to Hytale rotation mapping.
     * Hytale uses NESW: North=0, East=1, South=2, West=3
     */
    private static final Map<String, Integer> FACING_TO_ROTATION = Map.of(
        "north", 0,
        "east", 1,
        "south", 2,
        "west", 3
    );

    /**
     * Get Hytale rotation for a MC block based on its state properties.
     * @param mcBlockId Minecraft namespaced block ID
     * @param properties Block state properties (e.g., facing, half, shape)
     * @return Hytale rotation (0-3 for NESW)
     */
    public static int getRotation(String mcBlockId, Map<String, String> properties) {
        if (mcBlockId == null || properties == null || properties.isEmpty()) {
            return 0;
        }

        // Normalize block ID
        var normalized = mcBlockId.contains(":") ? mcBlockId : "minecraft:" + mcBlockId;
        var bracketIndex = normalized.indexOf('[');
        if (bracketIndex > 0) {
            normalized = normalized.substring(0, bracketIndex);
        }
        normalized = normalized.toLowerCase();

        // Blocks with "facing" property - pass MC facing directly to Hytale rotation
        var facing = properties.get("facing");
        if (facing != null) {
            return FACING_TO_ROTATION.getOrDefault(facing.toLowerCase(), 0);
        }

        // Iron bars and fences use connection properties (north, south, east, west)
        // MC connections describe which neighbors the bar connects TO
        // Hytale rotation describes which direction the bar FACES (perpendicular to span)
        // - Bar spanning N-S (connects north/south) → faces East → rotation 1
        // - Bar spanning E-W (connects east/west) → faces North → rotation 0
        if (normalized.contains("iron_bars") || normalized.contains("_fence")) {
            boolean north = "true".equals(properties.get("north"));
            boolean south = "true".equals(properties.get("south"));
            boolean east = "true".equals(properties.get("east"));
            boolean west = "true".equals(properties.get("west"));

            // Determine primary axis orientation
            boolean nsAxis = north || south;
            boolean ewAxis = east || west;

            // Bar spanning N-S (has north/south connections, no east/west)
            // Faces East (perpendicular to span direction)
            if (nsAxis && !ewAxis) {
                return 1; // East - bar spans North-South
            }
            // Bar spanning E-W or corners/crosses default to North facing
            // (bar spans East-West)
            return 0;
        }

        return 0;
    }
}
