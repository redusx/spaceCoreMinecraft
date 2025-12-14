package com.redus.spacecore.space.planet;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

import java.util.Random;

/**
 * Defines different types of planets with unique properties.
 * Each type has specific materials, size ranges, and characteristics.
 */
public enum PlanetType {
    // Basic rocky planets
    ROCKY("Rocky", Blocks.STONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(),
            Blocks.GRASS_BLOCK.getDefaultState(), 30, 120, 0x88CCFF, 20),

    // Desert worlds
    DESERT("Desert", Blocks.SANDSTONE.getDefaultState(), Blocks.SAND.getDefaultState(),
            Blocks.RED_SAND.getDefaultState(), 25, 100, 0xFFCC66, 18),

    // Frozen planets
    ICE("Ice", Blocks.PACKED_ICE.getDefaultState(), Blocks.BLUE_ICE.getDefaultState(),
            Blocks.SNOW_BLOCK.getDefaultState(), 35, 130, 0xCCEEFF, 15),

    // Volcanic worlds
    MOLTEN("Molten", Blocks.BLACKSTONE.getDefaultState(), Blocks.MAGMA_BLOCK.getDefaultState(),
            Blocks.NETHERRACK.getDefaultState(), 40, 150, 0xFF4400, 10),

    // Strange fungal worlds
    MUSHROOM("Mushroom", Blocks.MYCELIUM.getDefaultState(), Blocks.MUSHROOM_STEM.getDefaultState(),
            Blocks.RED_MUSHROOM_BLOCK.getDefaultState(), 20, 80, 0xFF88FF, 12),

    // Crystal formations
    CRYSTAL("Crystal", Blocks.AMETHYST_BLOCK.getDefaultState(), Blocks.CALCITE.getDefaultState(),
            Blocks.BUDDING_AMETHYST.getDefaultState(), 15, 60, 0xAA66FF, 8),

    // Dark void worlds
    VOID("Void", Blocks.END_STONE.getDefaultState(), Blocks.OBSIDIAN.getDefaultState(),
            Blocks.PURPUR_BLOCK.getDefaultState(), 25, 90, 0x110033, 6),

    // Ocean worlds (mostly prismarine)
    OCEAN("Ocean", Blocks.PRISMARINE.getDefaultState(), Blocks.PRISMARINE_BRICKS.getDefaultState(),
            Blocks.DARK_PRISMARINE.getDefaultState(), 50, 180, 0x0066AA, 10),

    // New planet types for variety
    JUNGLE("Jungle", Blocks.MUD.getDefaultState(), Blocks.PODZOL.getDefaultState(), Blocks.MOSS_BLOCK.getDefaultState(),
            40, 140, 0x33AA33, 14),

    MESA("Mesa", Blocks.TERRACOTTA.getDefaultState(), Blocks.ORANGE_TERRACOTTA.getDefaultState(),
            Blocks.RED_TERRACOTTA.getDefaultState(), 35, 110, 0xCC6633, 12),

    HONEYCOMB("Honeycomb", Blocks.HONEYCOMB_BLOCK.getDefaultState(), Blocks.HONEY_BLOCK.getDefaultState(),
            Blocks.SLIME_BLOCK.getDefaultState(), 15, 50, 0xFFAA00, 5),

    COPPER("Copper", Blocks.CUT_COPPER.getDefaultState(), Blocks.COPPER_BLOCK.getDefaultState(),
            Blocks.OXIDIZED_COPPER.getDefaultState(), 25, 85, 0xCC8866, 8),

    NETHER("Nether", Blocks.NETHERRACK.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(),
            Blocks.SOUL_SAND.getDefaultState(), 45, 160, 0xAA3311, 10),

    END("End", Blocks.END_STONE.getDefaultState(), Blocks.END_STONE_BRICKS.getDefaultState(),
            Blocks.CHORUS_PLANT.getDefaultState(), 40, 120, 0xDDDDAA, 7),

    DEEPSLATE("Deepslate", Blocks.DEEPSLATE.getDefaultState(), Blocks.COBBLED_DEEPSLATE.getDefaultState(),
            Blocks.POLISHED_DEEPSLATE.getDefaultState(), 50, 180, 0x444455, 12),

    SCULK("Sculk", Blocks.SCULK.getDefaultState(), Blocks.DEEPSLATE.getDefaultState(),
            Blocks.SCULK_CATALYST.getDefaultState(), 20, 70, 0x001122, 4);

    private final String displayName;
    private final BlockState coreMaterial;
    private final BlockState mantleMaterial;
    private final BlockState surfaceMaterial;
    private final int minRadius;
    private final int maxRadius;
    private final int atmosphereColor;
    private final int weight; // For weighted random selection

    PlanetType(String displayName, BlockState core, BlockState mantle, BlockState surface,
            int minRadius, int maxRadius, int atmosphereColor, int weight) {
        this.displayName = displayName;
        this.coreMaterial = core;
        this.mantleMaterial = mantle;
        this.surfaceMaterial = surface;
        this.minRadius = minRadius;
        this.maxRadius = maxRadius;
        this.atmosphereColor = atmosphereColor;
        this.weight = weight;
    }

    public String getDisplayName() {
        return displayName;
    }

    public BlockState getCoreMaterial() {
        return coreMaterial;
    }

    public BlockState getMantleMaterial() {
        return mantleMaterial;
    }

    public BlockState getSurfaceMaterial() {
        return surfaceMaterial;
    }

    public int getMinRadius() {
        return minRadius;
    }

    public int getMaxRadius() {
        return maxRadius;
    }

    public int getAtmosphereColor() {
        return atmosphereColor;
    }

    public int getWeight() {
        return weight;
    }

    /**
     * Select a random planet type using weighted probabilities.
     */
    public static PlanetType getWeightedRandom(Random random) {
        int totalWeight = 0;
        for (PlanetType type : values()) {
            totalWeight += type.weight;
        }

        int value = random.nextInt(totalWeight);
        int cumulative = 0;

        for (PlanetType type : values()) {
            cumulative += type.weight;
            if (value < cumulative) {
                return type;
            }
        }

        return ROCKY; // Fallback
    }
}
