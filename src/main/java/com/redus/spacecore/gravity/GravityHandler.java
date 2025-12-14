package com.redus.spacecore.gravity;

import com.redus.spacecore.space.SpaceDimension;
import com.redus.spacecore.space.planet.Planet;
import com.redus.spacecore.space.planet.SectorManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Simplified gravity handler:
 * - Zero-G in open space (setNoGravity = true)
 * - Normal vanilla gravity when on a planet (setNoGravity = false)
 */
public final class GravityHandler {

    // Distance from planet surface to consider "on planet"
    private static final double ON_PLANET_THRESHOLD = 5.0;

    private GravityHandler() {
    }

    /**
     * Process gravity for an entity each tick.
     * Simple logic: on planet = normal gravity, in space = zero-G
     */
    public static void processTick(LivingEntity entity) {
        if (!isInSpaceDimension(entity)) {
            // Not in space dimension - use vanilla gravity
            if (entity.hasNoGravity()) {
                entity.setNoGravity(false);
            }
            return;
        }

        // Check if on a planet
        boolean onPlanet = isOnPlanet(entity);

        if (onPlanet) {
            // On planet surface - use normal vanilla gravity
            if (entity.hasNoGravity()) {
                entity.setNoGravity(false);
            }
        } else {
            // In open space - zero gravity
            if (!entity.hasNoGravity()) {
                entity.setNoGravity(true);
            }
            entity.fallDistance = 0;
        }
    }

    /**
     * Check if entity is on or near a planet's surface.
     */
    public static boolean isOnPlanet(Entity entity) {
        Optional<Planet> planetOpt = getNearestPlanet(entity);

        if (planetOpt.isEmpty()) {
            return false;
        }

        Planet planet = planetOpt.get();
        double distance = entity.getPos().distanceTo(planet.center());

        // On planet if within threshold distance from surface
        // (inside planet or slightly above surface)
        return distance <= planet.radius() + ON_PLANET_THRESHOLD;
    }

    /**
     * Find the nearest planet to an entity.
     */
    public static Optional<Planet> getNearestPlanet(Entity entity) {
        long seed = getWorldSeed(entity);
        Vec3d pos = entity.getPos();

        List<Planet> planets = SectorManager.findPlanetsInGravityRange(pos, seed);

        return planets.stream()
                .min(Comparator.comparingDouble(p -> p.center().squaredDistanceTo(pos)));
    }

    /**
     * Check if entity is in the space dimension.
     */
    public static boolean isInSpaceDimension(Entity entity) {
        return entity.getWorld().getRegistryKey() == SpaceDimension.WORLD_KEY;
    }

    private static long getWorldSeed(Entity entity) {
        if (entity.getWorld() instanceof ServerWorld sw) {
            return sw.getSeed();
        }
        return 0L;
    }
}
