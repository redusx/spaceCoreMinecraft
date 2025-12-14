package com.redus.spacecore;

import com.redus.spacecore.command.SpaceCoreCommands;
import com.redus.spacecore.space.SpaceDimension;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * SpaceCore - A space exploration mod with procedural planets.
 * 
 * Features:
 * - Procedural planets with 16 unique types
 * - Zero gravity in open space
 * - Normal gravity on planet surfaces
 * - Always night sky
 */
public class SpaceCore implements ModInitializer {

	public static final String MOD_ID = "spacecore";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing SpaceCore...");

		// Register the space dimension and chunk generator
		SpaceDimension.register();

		// Register commands
		CommandRegistrationCallback.EVENT.register(SpaceCoreCommands::register);

		LOGGER.info("SpaceCore initialized!");
		LOGGER.info("Use /space teleport to enter the space dimension");
	}
}
