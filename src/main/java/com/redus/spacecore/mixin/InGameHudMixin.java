package com.redus.spacecore.mixin;

import com.redus.spacecore.gravity.GravityHandler;
import com.redus.spacecore.space.planet.Planet;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/**
 * Simple debug HUD for space dimension.
 */
@Mixin(InGameHud.class)
public abstract class InGameHudMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(DrawContext context, float tickDelta, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null)
            return;

        if (!GravityHandler.isInSpaceDimension(client.player))
            return;

        int y = 10;
        int x = 10;
        int color = 0xFFFFFF;

        // Show gravity status
        boolean hasGravity = !client.player.hasNoGravity();
        boolean onPlanet = GravityHandler.isOnPlanet(client.player);

        context.drawText(client.textRenderer,
                "Gravity: " + (hasGravity ? "ON" : "OFF (Zero-G)"),
                x, y, hasGravity ? 0x00FF00 : 0xFFFF00, true);
        y += 12;

        context.drawText(client.textRenderer,
                "On Planet: " + (onPlanet ? "YES" : "NO"),
                x, y, onPlanet ? 0x00FF00 : 0xFF6666, true);
        y += 12;

        // Show nearest planet info
        Optional<Planet> planetOpt = GravityHandler.getNearestPlanet(client.player);
        if (planetOpt.isPresent()) {
            Planet planet = planetOpt.get();
            double dist = client.player.getPos().distanceTo(planet.center());

            context.drawText(client.textRenderer,
                    "Planet: " + planet.type().getDisplayName(),
                    x, y, color, true);
            y += 12;

            context.drawText(client.textRenderer,
                    String.format("Distance: %.1f / Radius: %.0f", dist, planet.radius()),
                    x, y, color, true);
        }
    }
}
