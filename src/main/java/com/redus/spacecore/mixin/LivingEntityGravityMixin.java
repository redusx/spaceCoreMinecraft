package com.redus.spacecore.mixin;

import com.redus.spacecore.gravity.GravityHandler;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Apply zero-G / normal gravity to all living entities in space.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityGravityMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;

        // Skip players (handled by PlayerEntityMixin)
        if (self instanceof PlayerEntity) {
            return;
        }

        if (!self.getWorld().isClient()) {
            GravityHandler.processTick(self);
        }
    }
}
