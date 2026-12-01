package com.bycrushed.weaponsofvalor.mixin;

import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.animation.types.ActionAnimation;
import yesman.epicfight.api.animation.types.DodgeAnimation;
import yesman.epicfight.api.animation.types.DynamicAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

@Mixin(value = ActionAnimation.class, remap = false)
public abstract class ActionAnimationMixin {

    @Inject(method = "getCoordVector", at = @At("RETURN"), cancellable = true)
    private void weaponsofvalor$boostRollDistance(LivingEntityPatch<?> entitypatch, AssetAccessor<? extends DynamicAnimation> animation, CallbackInfoReturnable<Vec3> cir) {
        if ((Object) this instanceof DodgeAnimation) {
            Vec3 ret = cir.getReturnValue();
            if (ret != null) {
                // Increase roll displacement by 65% so the dodge covers significantly more distance
                cir.setReturnValue(ret.scale(1.65));
            }
        }
    }
}
