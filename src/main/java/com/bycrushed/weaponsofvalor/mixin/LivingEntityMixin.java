package com.bycrushed.weaponsofvalor.mixin;

import com.bycrushed.weaponsofvalor.event.ModSprintSpeedHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "setSprinting", at = @At("TAIL"))
    private void weaponsofvalor$onSetSprinting(boolean sprinting, CallbackInfo ci) {
        if ((Object) this instanceof Player player) {
            ModSprintSpeedHandler.updateSprintBoost(player);
        }
    }

    @Inject(method = "getJumpPower(F)F", at = @At("RETURN"), cancellable = true)
    private void weaponsofvalor$boostPlayerJumpPower(float multiplier, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof Player) {
            cir.setReturnValue(cir.getReturnValueF() + 0.165F * multiplier);
        }
    }

    @ModifyVariable(method = "calculateFallDamage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float weaponsofvalor$doubleHeightForFallDamage(float fallDistance) {
        return fallDistance * 0.5F;
    }
}
