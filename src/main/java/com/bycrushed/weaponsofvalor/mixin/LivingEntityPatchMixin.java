package com.bycrushed.weaponsofvalor.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.world.capabilities.entitypatch.EntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

@Mixin(value = LivingEntityPatch.class, remap = false)
public abstract class LivingEntityPatchMixin {

    @Inject(method = "getArmorNegation", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$noArmorNegation(InteractionHand hand, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(0.0F);
    }

    @Inject(method = "getImpact", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$knockbackAsImpact(InteractionHand hand, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof EntityPatch<?> patch && patch.getOriginal() instanceof LivingEntity living) {
            if (living.getAttributes().hasAttribute(Attributes.ATTACK_KNOCKBACK)) {
                double kb = living.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
                cir.setReturnValue((float) (kb * 2.5F));
                return;
            }
        }
        cir.setReturnValue(0.5F);
    }
}
