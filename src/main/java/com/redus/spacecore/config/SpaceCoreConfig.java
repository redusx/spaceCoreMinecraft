package com.redus.spacecore.config;

/**
 * Configuration options for the SpaceCore mod.
 * These values affect planet generation and physics behavior.
 */
public class SpaceCoreConfig {

    // ============== Planet Generation ==============

    /** Size of sectors in chunks (1 sector = SECTOR_SIZE_CHUNKS³ chunks) */
    public static int SECTOR_SIZE_CHUNKS = 32;

    /** Probability of a planet spawning in any given sector (0.0 to 1.0) */
    public static float PLANET_SPAWN_CHANCE = 0.1f;

    /** Base noise amplitude for planet surface variation */
    public static float SURFACE_NOISE_AMPLITUDE = 8.0f;

    /** Detail noise amplitude for secondary terrain features */
    public static float DETAIL_NOISE_AMPLITUDE = 3.0f;

    // ============== Home Planet ==============

    /** Radius of the guaranteed home planet at origin */
    public static double HOME_PLANET_RADIUS = 80.0;

    /** Y coordinate for home planet center */
    public static double HOME_PLANET_Y = 64.0;

    // ============== Gravity Physics ==============

    /** Base gravity strength (matches vanilla's 0.08) */
    public static double BASE_GRAVITY = 0.08;

    /** Additional gravity radius beyond planet surface */
    public static double GRAVITY_RADIUS_EXTENSION = 256.0;

    /** Enables gravity blending when in range of multiple planets */
    public static boolean ENABLE_GRAVITY_BLENDING = true;

    /** Minimum gravity threshold before treating as zero-G */
    public static double MIN_GRAVITY_THRESHOLD = 0.001;

    // ============== Entity Physics ==============

    /** Apply gravity to all entities, not just players */
    public static boolean GRAVITY_AFFECTS_ALL_ENTITIES = true;

    /** Jump velocity strength */
    public static float JUMP_VELOCITY = 0.42f;

    /** Enable spherical fall damage calculation */
    public static boolean SPHERICAL_FALL_DAMAGE = true;

    // ============== Performance ==============

    /** Maximum number of planets to check per tick for gravity */
    public static int MAX_PLANETS_PER_TICK = 27;

    /** Enable debug HUD overlay showing gravity direction */
    public static boolean SHOW_GRAVITY_DEBUG = true;

    // ============== Utility Methods ==============

    /**
     * Get the sector size in blocks.
     */
    public static int getSectorSizeBlocks() {
        return SECTOR_SIZE_CHUNKS * 16;
    }

    /**
     * Reset all config values to defaults.
     */
    public static void resetToDefaults() {
        SECTOR_SIZE_CHUNKS = 32;
        PLANET_SPAWN_CHANCE = 0.1f;
        SURFACE_NOISE_AMPLITUDE = 8.0f;
        DETAIL_NOISE_AMPLITUDE = 3.0f;
        HOME_PLANET_RADIUS = 80.0;
        HOME_PLANET_Y = 64.0;
        BASE_GRAVITY = 0.08;
        GRAVITY_RADIUS_EXTENSION = 256.0;
        ENABLE_GRAVITY_BLENDING = true;
        MIN_GRAVITY_THRESHOLD = 0.001;
        GRAVITY_AFFECTS_ALL_ENTITIES = true;
        JUMP_VELOCITY = 0.42f;
        SPHERICAL_FALL_DAMAGE = true;
        MAX_PLANETS_PER_TICK = 27;
        SHOW_GRAVITY_DEBUG = true;
    }
}
