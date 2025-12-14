package com.redus.spacecore.space;

import com.redus.spacecore.SpaceCore;
import com.redus.spacecore.space.planet.SectorManager;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionOptions;

/**
 * Manages the space dimension registration and utilities.
 */
public class SpaceDimension {

    public static final RegistryKey<DimensionOptions> DIMENSION_KEY = RegistryKey.of(
            RegistryKeys.DIMENSION,
            new Identifier(SpaceCore.MOD_ID, "space"));

    public static RegistryKey<World> WORLD_KEY = RegistryKey.of(
            RegistryKeys.WORLD,
            DIMENSION_KEY.getValue());

    /**
     * Register the space dimension and chunk generator.
     */
    public static void register() {
        Registry.register(
                Registries.CHUNK_GENERATOR,
                new Identifier(SpaceCore.MOD_ID, "space_generator"),
                SpaceChunkGenerator.CODEC);

        WORLD_KEY = RegistryKey.of(
                RegistryKeys.WORLD,
                new Identifier(SpaceCore.MOD_ID, "space"));

        SpaceCore.LOGGER.info("Space dimension registered");
    }

    /**
     * Teleport a player to the space dimension at the spawn point.
     *
     * @param player     The player to teleport
     * @param spaceWorld The space dimension world
     */
    public static void teleportToSpace(ServerPlayerEntity player, ServerWorld spaceWorld) {
        long worldSeed = spaceWorld.getSeed();
        Vec3d spawnPos = SectorManager.getSpawnPosition(worldSeed);

        // Teleport player to surface of home planet
        player.teleport(
                spaceWorld,
                spawnPos.x,
                spawnPos.y,
                spawnPos.z,
                player.getYaw(),
                player.getPitch());

        SpaceCore.LOGGER.info("Teleported {} to space at {}",
                player.getName().getString(), spawnPos);
    }

    /**
     * Get the spawn position in the space dimension.
     *
     * @param spaceWorld The space dimension world
     * @return Block position on home planet surface
     */
    public static BlockPos getSpawnPosition(ServerWorld spaceWorld) {
        Vec3d pos = SectorManager.getSpawnPosition(spaceWorld.getSeed());
        return new BlockPos((int) pos.x, (int) pos.y, (int) pos.z);
    }

    /**
     * Check if a world is the space dimension.
     *
     * @param world The world to check
     * @return true if this is the space dimension
     */
    public static boolean isSpaceDimension(World world) {
        return world.getRegistryKey() == WORLD_KEY;
    }
}
