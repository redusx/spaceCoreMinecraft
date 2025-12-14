package com.redus.spacecore.space;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.redus.spacecore.space.planet.FastNoiseLite;
import com.redus.spacecore.space.planet.Planet;
import com.redus.spacecore.space.planet.SectorManager;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.noise.NoiseConfig;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Custom chunk generator for the space dimension.
 * Generates empty void except where chunks intersect with procedural planets.
 */
public class SpaceChunkGenerator extends ChunkGenerator {

    public static final Codec<SpaceChunkGenerator> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource))
            .apply(instance, instance.stable(SpaceChunkGenerator::new)));

    // Surface noise configuration
    private static final float SURFACE_NOISE_AMPLITUDE = 8.0f;
    private static final float SURFACE_NOISE_FREQUENCY = 0.05f;

    // Additional detail noise for varied terrain
    private static final float DETAIL_NOISE_AMPLITUDE = 3.0f;
    private static final float DETAIL_NOISE_FREQUENCY = 0.15f;

    public SpaceChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> getCodec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<Chunk> populateNoise(Executor executor, Blender blender,
            NoiseConfig noiseConfig, StructureAccessor structureAccessor, Chunk chunk) {
        // No vanilla noise population - we handle everything in buildSurface
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void buildSurface(ChunkRegion region, StructureAccessor structures,
            NoiseConfig noiseConfig, Chunk chunk) {
        long worldSeed = region.getSeed();
        ChunkPos chunkPos = chunk.getPos();

        // Find all planets that may intersect this chunk
        List<Planet> intersectingPlanets = SectorManager.findPotentialPlanets(
                chunkPos, worldSeed, chunk.getBottomY(), chunk.getTopY());

        // Fast path: empty chunk if no planets nearby
        if (intersectingPlanets.isEmpty()) {
            return;
        }

        // Create noise generators for each planet (cached per chunk)
        Map<Planet, NoiseSet> planetNoises = new HashMap<>();
        for (Planet planet : intersectingPlanets) {
            planetNoises.put(planet, createNoiseSet(planet));
        }

        // Generate blocks for each position
        BlockPos.Mutable mutablePos = new BlockPos.Mutable();

        for (int y = chunk.getBottomY(); y < chunk.getTopY(); y++) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    int worldX = chunkPos.getStartX() + x;
                    int worldZ = chunkPos.getStartZ() + z;

                    // Check each planet for intersection
                    for (Planet planet : intersectingPlanets) {
                        BlockState block = getBlockForPosition(
                                worldX, y, worldZ, planet, planetNoises.get(planet));

                        if (block != null) {
                            mutablePos.set(x, y, z);
                            chunk.setBlockState(mutablePos, block, false);
                            break; // First planet wins
                        }
                    }
                }
            }
        }
    }

    /**
     * Determine what block should be at a specific world position relative to a
     * planet.
     * Returns null if the position is outside the planet.
     */
    private BlockState getBlockForPosition(int worldX, int worldY, int worldZ,
            Planet planet, NoiseSet noises) {

        // Calculate distance from planet center
        double dx = worldX - planet.center().x;
        double dy = worldY - planet.center().y;
        double dz = worldZ - planet.center().z;
        double distanceFromCenter = Math.sqrt(dx * dx + dy * dy + dz * dz);

        // Apply surface noise to create terrain variation
        float surfaceNoise = noises.surfaceNoise.GetNoise(worldX, worldY, worldZ) * SURFACE_NOISE_AMPLITUDE;
        float detailNoise = noises.detailNoise.GetNoise(worldX, worldY, worldZ) * DETAIL_NOISE_AMPLITUDE;
        double totalNoise = surfaceNoise + detailNoise;

        double modifiedRadius = planet.radius() + totalNoise;

        // Check if inside planet
        if (distanceFromCenter > modifiedRadius) {
            return null; // Outside planet - leave as air
        }

        // Determine material based on depth (using non-modified radius for layer
        // calculation)
        return getLayeredMaterial(distanceFromCenter, planet, modifiedRadius);
    }

    /**
     * Get the block material based on depth within the planet.
     * Creates three distinct layers: core, mantle, and surface.
     */
    private BlockState getLayeredMaterial(double distanceFromCenter, Planet planet, double surfaceRadius) {
        // Calculate layer boundaries (relative to actual surface)
        double coreRadius = planet.getCoreRadius();
        double mantleRadius = planet.getMantleRadius();

        // Surface layer (outermost 15%)
        double surfaceDepth = surfaceRadius - distanceFromCenter;
        if (surfaceDepth < planet.radius() * 0.15) {
            return planet.surfaceMaterial();
        }

        // Core (innermost 30%)
        if (distanceFromCenter <= coreRadius) {
            return planet.coreMaterial();
        }

        // Mantle (middle layer)
        return planet.mantleMaterial();
    }

    /**
     * Create a set of noise generators for a planet.
     */
    private NoiseSet createNoiseSet(Planet planet) {
        FastNoiseLite surfaceNoise = new FastNoiseLite((int) planet.seed());
        surfaceNoise.SetNoiseType(FastNoiseLite.NoiseType.Perlin);
        surfaceNoise.SetFrequency(SURFACE_NOISE_FREQUENCY);
        surfaceNoise.SetFractalType(FastNoiseLite.FractalType.FBm);
        surfaceNoise.SetFractalOctaves(3);

        FastNoiseLite detailNoise = new FastNoiseLite((int) (planet.seed() + 12345));
        detailNoise.SetNoiseType(FastNoiseLite.NoiseType.OpenSimplex2);
        detailNoise.SetFrequency(DETAIL_NOISE_FREQUENCY);

        return new NoiseSet(surfaceNoise, detailNoise);
    }

    /**
     * Container for multiple noise generators used per planet.
     */
    private record NoiseSet(FastNoiseLite surfaceNoise, FastNoiseLite detailNoise) {
    }

    @Override
    public void carve(ChunkRegion chunkRegion, long seed, NoiseConfig noiseConfig,
            net.minecraft.world.biome.source.BiomeAccess biomeAccess,
            StructureAccessor structureAccessor, Chunk chunk, GenerationStep.Carver carverStep) {
        // No cave carving in space planets (for now)
    }

    @Override
    public void populateEntities(ChunkRegion region) {
        // No natural entity spawning in space
    }

    @Override
    public VerticalBlockSample getColumnSample(int x, int z, HeightLimitView world, NoiseConfig noiseConfig) {
        // Return empty column sample - planets are spherical, not columnar
        return new VerticalBlockSample(world.getBottomY(), new BlockState[0]);
    }

    @Override
    public int getHeight(int x, int z, Heightmap.Type heightmap, HeightLimitView world, NoiseConfig noiseConfig) {
        // Height queries don't make sense for spherical planets
        return world.getBottomY();
    }

    @Override
    public void getDebugHudText(List<String> text, NoiseConfig noiseConfig, BlockPos pos) {
        // Could add debug info here
    }

    @Override
    public int getWorldHeight() {
        return 384;
    }

    @Override
    public int getSeaLevel() {
        return -64; // No sea level in space
    }

    @Override
    public int getMinimumY() {
        return -64;
    }
}
