package com.bycrushed.weaponsofvalor.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.animation.types.DodgeAnimation;
import yesman.epicfight.api.animation.types.DynamicAnimation;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

@Mixin(value = StaticAnimation.class, remap = false)
public abstract class StaticAnimationMixin {

    @Inject(method = "getPlaySpeed", at = @At("RETURN"), cancellable = true)
    private void weaponsofvalor$speedUpRollAnimation(LivingEntityPatch<?> entitypatch, DynamicAnimation animation, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof DodgeAnimation) {
            // Speed up roll animation playback by ~30% for a snappier, faster dodge
            cir.setReturnValue(cir.getReturnValueF() * 1.30F);
        }
    }
}
