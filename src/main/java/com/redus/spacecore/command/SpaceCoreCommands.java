package com.redus.spacecore.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.redus.spacecore.space.SpaceDimension;
import com.redus.spacecore.space.planet.Planet;
import com.redus.spacecore.space.planet.SectorManager;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;

import java.util.Optional;

/**
 * Commands for the SpaceCore mod.
 */
public class SpaceCoreCommands {

    /**
     * Register all SpaceCore commands.
     */
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
            CommandRegistryAccess registryAccess,
            CommandManager.RegistrationEnvironment environment) {

        dispatcher.register(CommandManager.literal("space")
                .then(CommandManager.literal("teleport")
                        .requires(source -> source.hasPermissionLevel(2))
                        .executes(SpaceCoreCommands::teleportToSpace))
                .then(CommandManager.literal("home")
                        .requires(source -> source.hasPermissionLevel(2))
                        .executes(SpaceCoreCommands::teleportToHome))
                .then(CommandManager.literal("info")
                        .executes(SpaceCoreCommands::showInfo))
                .then(CommandManager.literal("nearest")
                        .executes(SpaceCoreCommands::showNearestPlanet)));
    }

    /**
     * Teleport player to the space dimension.
     */
    private static int teleportToSpace(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayer();

        if (player == null) {
            source.sendError(Text.literal("This command can only be run by a player."));
            return 0;
        }

        ServerWorld spaceWorld = source.getServer().getWorld(SpaceDimension.WORLD_KEY);

        if (spaceWorld == null) {
            source.sendError(Text.literal("Space dimension not found!")
                    .formatted(Formatting.RED));
            return 0;
        }

        SpaceDimension.teleportToSpace(player, spaceWorld);

        source.sendFeedback(() -> Text.literal("Teleported to space!")
                .formatted(Formatting.GREEN), true);

        return 1;
    }

    /**
     * Teleport player to the home planet in space.
     */
    private static int teleportToHome(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayer();

        if (player == null) {
            source.sendError(Text.literal("This command can only be run by a player."));
            return 0;
        }

        ServerWorld spaceWorld = source.getServer().getWorld(SpaceDimension.WORLD_KEY);

        if (spaceWorld == null) {
            source.sendError(Text.literal("Space dimension not found!")
                    .formatted(Formatting.RED));
            return 0;
        }

        Vec3d homePos = SectorManager.getSpawnPosition(spaceWorld.getSeed());

        player.teleport(spaceWorld, homePos.x, homePos.y, homePos.z,
                player.getYaw(), player.getPitch());

        source.sendFeedback(() -> Text.literal("Teleported to home planet!")
                .formatted(Formatting.GREEN), true);

        return 1;
    }

    /**
     * Show information about current position and gravity.
     */
    private static int showInfo(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayer();

        if (player == null) {
            source.sendError(Text.literal("This command can only be run by a player."));
            return 0;
        }

        Vec3d pos = player.getPos();
        boolean isInSpace = SpaceDimension.isSpaceDimension(player.getWorld());

        source.sendFeedback(() -> Text.literal("=== SpaceCore Info ===")
                .formatted(Formatting.GOLD), false);
        source.sendFeedback(() -> Text.literal("Position: " +
                String.format("%.1f, %.1f, %.1f", pos.x, pos.y, pos.z))
                .formatted(Formatting.WHITE), false);
        source.sendFeedback(() -> Text.literal("In Space: " + (isInSpace ? "Yes" : "No"))
                .formatted(isInSpace ? Formatting.GREEN : Formatting.GRAY), false);

        if (isInSpace) {
            int sectorX = (int) Math.floor(pos.x / SectorManager.SECTOR_SIZE_BLOCKS);
            int sectorY = (int) Math.floor(pos.y / SectorManager.SECTOR_SIZE_BLOCKS);
            int sectorZ = (int) Math.floor(pos.z / SectorManager.SECTOR_SIZE_BLOCKS);

            source.sendFeedback(() -> Text.literal("Sector: " +
                    sectorX + ", " + sectorY + ", " + sectorZ)
                    .formatted(Formatting.AQUA), false);
        }

        return 1;
    }

    /**
     * Show information about the nearest planet.
     */
    private static int showNearestPlanet(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayer();

        if (player == null) {
            source.sendError(Text.literal("This command can only be run by a player."));
            return 0;
        }

        if (!SpaceDimension.isSpaceDimension(player.getWorld())) {
            source.sendError(Text.literal("You must be in the space dimension!")
                    .formatted(Formatting.RED));
            return 0;
        }

        ServerWorld world = (ServerWorld) player.getWorld();
        Vec3d playerPos = player.getPos();

        var planets = SectorManager.findPlanetsInGravityRange(playerPos, world.getSeed());

        if (planets.isEmpty()) {
            source.sendFeedback(() -> Text.literal("No planets in gravity range.")
                    .formatted(Formatting.YELLOW), false);
            return 1;
        }

        Optional<Planet> nearest = planets.stream()
                .min((a, b) -> Double.compare(
                        a.center().squaredDistanceTo(playerPos),
                        b.center().squaredDistanceTo(playerPos)));

        if (nearest.isPresent()) {
            Planet planet = nearest.get();
            double distance = planet.center().distanceTo(playerPos);

            source.sendFeedback(() -> Text.literal("=== Nearest Planet ===")
                    .formatted(Formatting.GOLD), false);
            source.sendFeedback(() -> Text.literal("Type: " + planet.type().name())
                    .formatted(Formatting.GREEN), false);
            source.sendFeedback(() -> Text.literal("Radius: " +
                    String.format("%.1f", planet.radius()) + " blocks")
                    .formatted(Formatting.WHITE), false);
            source.sendFeedback(() -> Text.literal("Distance: " +
                    String.format("%.1f", distance) + " blocks")
                    .formatted(Formatting.AQUA), false);
            source.sendFeedback(() -> Text.literal("Center: " +
                    String.format("%.0f, %.0f, %.0f",
                            planet.center().x, planet.center().y, planet.center().z))
                    .formatted(Formatting.GRAY), false);
        }

        return 1;
    }
}
