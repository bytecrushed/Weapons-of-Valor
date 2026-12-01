package com.bycrushed.weaponsofvalor.mixin;

import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.mover.PhantomAscentSkill;

@Mixin(value = PhantomAscentSkill.class, remap = false)
public abstract class PhantomAscentSkillMixin {

    @Shadow
    private double jumpPower;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void weaponsofvalor$onInit(SkillBuilder<?> builder, CallbackInfo ci) {
        this.jumpPower = 0.73;
    }

    @Inject(method = "loadDatapackParameters", at = @At("TAIL"))
    private void weaponsofvalor$onLoadDatapackParameters(CompoundTag tag, CallbackInfo ci) {
        if (!tag.contains("jump_power") || this.jumpPower < 0.73) {
            this.jumpPower = 0.73;
        }
    }
}
