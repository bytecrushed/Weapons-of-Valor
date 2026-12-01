package com.bycrushed.weaponsofvalor.mixin;

import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillCategories;
import yesman.epicfight.skill.modules.ChargeableSkill;
import yesman.epicfight.skill.modules.HoldableSkill;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

@Mixin(value = PlayerPatch.class, remap = false)
public abstract class PlayerPatchMixin {

    @Shadow
    public abstract float getMaxStamina();

    @Shadow
    public abstract HoldableSkill getHoldingSkill();

    @Inject(method = "hasStamina", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$alwaysHasStamina(float amount, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }

    @Inject(method = "getStamina", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$alwaysMaxStamina(CallbackInfoReturnable<Float> cir) {
        float max = this.getMaxStamina();
        cir.setReturnValue(max > 0 ? max : 100.0F);
    }

    @Inject(method = "setStamina", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$keepMaxStamina(float amount, CallbackInfo ci) {
        float max = this.getMaxStamina();
        float target = max > 0 ? max : 100.0F;
        if (amount < target) {
            ci.cancel();
        }
    }

    @Inject(method = "setStaminaRegenAwaitTicks", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$noStaminaAwait(int ticks, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "consumeForSkill(Lyesman/epicfight/skill/Skill;Lyesman/epicfight/skill/Skill$Resource;FZLnet/minecraft/nbt/CompoundTag;)Z", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$allowInnateSkillConsumeAlways(Skill skill, Skill.Resource resource, float amount, boolean force, CompoundTag tag, CallbackInfoReturnable<Boolean> cir) {
        if (resource == Skill.Resource.WEAPON_CHARGE || (skill != null && skill.getCategory() == SkillCategories.WEAPON_INNATE)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getAccumulatedChargeTicks", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$instantMaxCharge(CallbackInfoReturnable<Integer> cir) {
        if (this.getHoldingSkill() instanceof ChargeableSkill chargeable) {
            cir.setReturnValue(chargeable.getMaxChargingTicks());
        }
    }

    @Inject(method = "getSkillChargingTicks()I", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$instantSkillChargingTicks(CallbackInfoReturnable<Integer> cir) {
        if (this.getHoldingSkill() instanceof ChargeableSkill chargeable) {
            cir.setReturnValue(chargeable.getMaxChargingTicks());
        }
    }
}
