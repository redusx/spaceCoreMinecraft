package com.redus.spacecore.space.planet;

import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Manages the procedural generation of planets using sector-based spatial
 * partitioning.
 * Ensures deterministic planet placement based on world seed.
 */
public final class SectorManager {

    // Sector size in chunks (32 chunks = 512 blocks per sector side)
    public static final int SECTOR_SIZE_CHUNKS = 32;
    public static final int SECTOR_SIZE_BLOCKS = SECTOR_SIZE_CHUNKS * 16; // 512 blocks

    // Planet spawn probability per sector (25% chance - more frequent planets)
    private static final float PLANET_SPAWN_CHANCE = 0.25f;

    // Noise amplitude for surface variation
    private static final float NOISE_AMPLITUDE = 8.0f;

    // Home planet configuration
    private static final int HOME_SECTOR_X = 0;
    private static final int HOME_SECTOR_Y = 0;
    private static final int HOME_SECTOR_Z = 0;

    private SectorManager() {
    } // Utility class

    /**
     * Gets the planet for a specific sector, if one exists.
     * The origin sector (0,0,0) always contains a guaranteed home planet.
     *
     * @param sectorX   Sector X coordinate
     * @param sectorY   Sector Y coordinate
     * @param sectorZ   Sector Z coordinate
     * @param worldSeed World seed for deterministic generation
     * @return Optional containing the planet if one exists in this sector
     */
    public static Optional<Planet> getPlanetForSector(int sectorX, int sectorY, int sectorZ, long worldSeed) {
        // Home planet is always guaranteed at origin sector
        if (sectorX == HOME_SECTOR_X && sectorY == HOME_SECTOR_Y && sectorZ == HOME_SECTOR_Z) {
            return Optional.of(createHomePlanet(worldSeed));
        }

        // Calculate deterministic seed for this sector
        long sectorSeed = calculateSectorSeed(sectorX, sectorY, sectorZ, worldSeed);
        Random random = new Random(sectorSeed);

        // Check if this sector spawns a planet
        if (random.nextFloat() > PLANET_SPAWN_CHANCE) {
            return Optional.empty();
        }

        return Optional.of(createPlanet(sectorX, sectorY, sectorZ, random));
    }

    /**
     * Creates the home planet at the origin sector.
     * This planet is always ROCKY type with a consistent configuration.
     */
    private static Planet createHomePlanet(long worldSeed) {
        Random random = new Random(worldSeed);

        // Home planet is at the center of sector (0,0,0)
        double centerX = SECTOR_SIZE_BLOCKS / 2.0;
        double centerY = 64; // Above minimum Y for visibility
        double centerZ = SECTOR_SIZE_BLOCKS / 2.0;

        double radius = 80; // Fixed comfortable size for home

        return new Planet(
                new Vec3d(centerX, centerY, centerZ),
                radius,
                PlanetType.ROCKY,
                random.nextLong());
    }

    /**
     * Creates a procedurally generated planet for a sector.
     */
    private static Planet createPlanet(int sectorX, int sectorY, int sectorZ, Random random) {
        // Determine planet type (weighted random)
        PlanetType type = PlanetType.getWeightedRandom(random);

        // Generate radius within type's bounds
        double radius = random.nextDouble(type.getMinRadius(), type.getMaxRadius());

        // Calculate sector center in world coordinates
        double sectorCenterX = (sectorX * SECTOR_SIZE_BLOCKS) + (SECTOR_SIZE_BLOCKS / 2.0);
        double sectorCenterY = (sectorY * SECTOR_SIZE_BLOCKS) + (SECTOR_SIZE_BLOCKS / 2.0);
        double sectorCenterZ = (sectorZ * SECTOR_SIZE_BLOCKS) + (SECTOR_SIZE_BLOCKS / 2.0);

        // Offset planet from sector center with bounded randomness
        double maxOffset = (SECTOR_SIZE_BLOCKS / 2.0) - radius - 32; // Leave margin
        maxOffset = Math.max(32, maxOffset); // Minimum offset range

        double planetCenterX = sectorCenterX + random.nextDouble(-maxOffset, maxOffset);
        double planetCenterY = sectorCenterY + random.nextDouble(-maxOffset / 2, maxOffset / 2);
        double planetCenterZ = sectorCenterZ + random.nextDouble(-maxOffset, maxOffset);

        return new Planet(
                new Vec3d(planetCenterX, planetCenterY, planetCenterZ),
                radius,
                type,
                random.nextLong());
    }

    /**
     * Calculate sector seed for deterministic randomness.
     * Uses large prime multipliers to minimize correlation.
     */
    private static long calculateSectorSeed(int sectorX, int sectorY, int sectorZ, long worldSeed) {
        return worldSeed
                + (long) sectorX * 341873128712L
                + (long) sectorY * 132897987541L
                + (long) sectorZ * 1132897987541L;
    }

    /**
     * Calculate planet mass from radius.
     * Mass scales with volume (radius³) for realistic gravity.
     */
    private static double calculateMass(double radius) {
        return Math.pow(radius, 3) * 0.001; // Tuned for gameplay
    }

    /**
     * Find all planets that could potentially intersect with a given chunk.
     * Checks neighboring sectors to handle planets near sector boundaries.
     *
     * @param chunkPos  The chunk position to check
     * @param worldSeed World seed for generation
     * @param minY      Minimum Y of the chunk
     * @param maxY      Maximum Y of the chunk
     * @return List of planets that may intersect this chunk
     */
    public static List<Planet> findPotentialPlanets(ChunkPos chunkPos, long worldSeed, int minY, int maxY) {
        List<Planet> potentialPlanets = new ArrayList<>();

        // Calculate which sector this chunk belongs to
        int sectorX = Math.floorDiv(chunkPos.x, SECTOR_SIZE_CHUNKS);
        int sectorZ = Math.floorDiv(chunkPos.z, SECTOR_SIZE_CHUNKS);

        // Calculate Y sector range
        int minSectorY = Math.floorDiv(minY, SECTOR_SIZE_BLOCKS);
        int maxSectorY = Math.floorDiv(maxY, SECTOR_SIZE_BLOCKS);

        // Check 3x3x3 neighboring sectors for potential planets
        for (int sx = sectorX - 1; sx <= sectorX + 1; sx++) {
            for (int sz = sectorZ - 1; sz <= sectorZ + 1; sz++) {
                for (int sy = minSectorY - 1; sy <= maxSectorY + 1; sy++) {
                    getPlanetForSector(sx, sy, sz, worldSeed).ifPresent(planet -> {
                        if (doesChunkIntersectPlanet(chunkPos, planet)) {
                            potentialPlanets.add(planet);
                        }
                    });
                }
            }
        }

        return potentialPlanets;
    }

    /**
     * Check if a chunk's XZ bounding box could intersect with a planet sphere.
     */
    private static boolean doesChunkIntersectPlanet(ChunkPos chunkPos, Planet planet) {
        // Find closest point on chunk AABB to planet center (XZ only for initial
        // filter)
        double closestX = Math.max(chunkPos.getStartX(),
                Math.min(planet.center().x, chunkPos.getEndX()));
        double closestZ = Math.max(chunkPos.getStartZ(),
                Math.min(planet.center().z, chunkPos.getEndZ()));

        // Calculate 2D distance
        double dx = closestX - planet.center().x;
        double dz = closestZ - planet.center().z;
        double distSqXZ = (dx * dx) + (dz * dz);

        // Extended radius includes noise amplitude for surface variation
        double extendedRadius = planet.radius() + NOISE_AMPLITUDE;

        return distSqXZ < extendedRadius * extendedRadius;
    }

    /**
     * Find all planets within gravity range of a position.
     *
     * @param pos       Position to check
     * @param worldSeed World seed
     * @return List of planets affecting this position with gravity
     */
    public static List<Planet> findPlanetsInGravityRange(Vec3d pos, long worldSeed) {
        List<Planet> nearbyPlanets = new ArrayList<>();

        // Calculate current sector
        int sectorX = (int) Math.floor(pos.x / SECTOR_SIZE_BLOCKS);
        int sectorY = (int) Math.floor(pos.y / SECTOR_SIZE_BLOCKS);
        int sectorZ = (int) Math.floor(pos.z / SECTOR_SIZE_BLOCKS);

        // Check 3x3x3 neighboring sectors
        for (int sx = sectorX - 1; sx <= sectorX + 1; sx++) {
            for (int sy = sectorY - 1; sy <= sectorY + 1; sy++) {
                for (int sz = sectorZ - 1; sz <= sectorZ + 1; sz++) {
                    getPlanetForSector(sx, sy, sz, worldSeed).ifPresent(planet -> {
                        // Check if position is within planet's gravity radius
                        double dist = planet.center().distanceTo(pos);
                        if (dist <= planet.gravityRadius()) {
                            nearbyPlanets.add(planet);
                        }
                    });
                }
            }
        }

        return nearbyPlanets;
    }

    /**
     * Get the spawn position for a new player (on the home planet surface).
     *
     * @param worldSeed World seed
     * @return Spawn position on home planet surface
     */
    public static Vec3d getSpawnPosition(long worldSeed) {
        Planet homePlanet = createHomePlanet(worldSeed);
        // Spawn on top of the planet (+Y direction from center)
        return homePlanet.center().add(0, homePlanet.radius() + 2, 0);
    }
}
