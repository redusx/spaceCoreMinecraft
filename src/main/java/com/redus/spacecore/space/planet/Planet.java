package com.redus.spacecore.space.planet;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.Vec3d;

/**
 * Immutable data container for a planet's properties.
 *
 * @param center The absolute world coordinates of the center
 * @param radius The radius of the planet in blocks
 * @param type   The type of planet (determines materials)
 * @param seed   A unique seed for this planet
 */
public record Planet(
        Vec3d center,
        double radius,
        PlanetType type,
        long seed) {

    /**
     * The radius of the planet's core (innermost layer).
     * Core is 30% of total radius.
     */
    public double getCoreRadius() {
        return radius * 0.3;
    }

    /**
     * The radius of the planet's mantle (middle layer).
     * Mantle extends from core to 85% of radius.
     */
    public double getMantleRadius() {
        return radius * 0.85;
    }

    /**
     * Get the surface material for this planet.
     */
    public BlockState surfaceMaterial() {
        return type.getSurfaceMaterial();
    }

    /**
     * Get the mantle material for this planet.
     */
    public BlockState mantleMaterial() {
        return type.getMantleMaterial();
    }

    /**
     * Get the core material for this planet.
     */
    public BlockState coreMaterial() {
        return type.getCoreMaterial();
    }

    /**
     * Get the material at a specific distance from center.
     */
    public BlockState getMaterialAtDepth(double distanceFromCenter) {
        if (distanceFromCenter <= getCoreRadius()) {
            return coreMaterial();
        } else if (distanceFromCenter <= getMantleRadius()) {
            return mantleMaterial();
        } else {
            return surfaceMaterial();
        }
    }

    /**
     * Calculate surface position directly "above" a point.
     */
    public Vec3d getSurfacePosition(Vec3d pos) {
        Vec3d direction = pos.subtract(center).normalize();
        return center.add(direction.multiply(radius));
    }

    /**
     * Check if a position is on or inside the planet.
     */
    public boolean isOnPlanet(Vec3d pos) {
        return center.squaredDistanceTo(pos) <= radius * radius;
    }

    /**
     * Get the gravity radius (for backward compatibility with SectorManager).
     * This is just used for finding nearby planets.
     */
    public double gravityRadius() {
        return radius + 100; // Search radius for finding planets
    }
}
