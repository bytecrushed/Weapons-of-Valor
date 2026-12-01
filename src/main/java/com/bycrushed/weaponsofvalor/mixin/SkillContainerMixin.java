package com.bycrushed.weaponsofvalor.mixin;

import com.bycrushed.weaponsofvalor.combat.InnateSkillCooldownManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.event.types.player.SkillCastEvent;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillSlot;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

@Mixin(value = SkillContainer.class, remap = false)
public abstract class SkillContainerMixin {

    @Shadow
    @Final
    protected SkillSlot slot;

    @Shadow
    protected Skill skill;

    @Shadow
    protected float maxResource;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$innateSkillUsableAtAnyTime(PlayerPatch<?> playerPatch, SkillCastEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (this.slot == SkillSlots.WEAPON_INNATE && this.skill != null) {
            if (!(playerPatch.getOriginal() instanceof Player player)) {
                return;
            }

            // Weapon innate skills are only usable when dedicated weapon hotbar slot 1 is active
            if (player.getInventory().selected != 0) {
                event.setSkillExecutable(false);
                event.setStateExecutable(false);
                event.cancel();
                cir.setReturnValue(false);
                return;
            }

            // If player is currently holding the skill (e.g. charging or releasing a charged innate skill),
            // allow it to proceed to vanilla logic. Otherwise check the 5-second cooldown.
            if (!playerPatch.isHoldingSkill(this.skill)) {
                // Enforce 5-second cooldown
                if (InnateSkillCooldownManager.isOnCooldown(player)) {
                    event.setSkillExecutable(false);
                    event.setStateExecutable(false);
                    event.cancel();
                    cir.setReturnValue(false);
                    return;
                }
            }

            // Do not cancel or return here! Allow vanilla canUse to proceed with:
            // 1. ChargeableSkill checks when holding
            // 2. Setting executable status and firing CAST_SKILL hook
            // 3. Resource and duration predicate checks
        }
    }

    @Inject(method = "requestCasting", at = @At("RETURN"))
    private void weaponsofvalor$onRequestCasting(ServerPlayerPatch playerPatch, CompoundTag arguments, CallbackInfoReturnable<Boolean> cir) {
        if (this.slot == SkillSlots.WEAPON_INNATE && this.skill != null) {
            if (Boolean.TRUE.equals(cir.getReturnValue())) {
                if (playerPatch.getOriginal() instanceof Player player) {
                    InnateSkillCooldownManager.recordUse(player);
                }
            }
        }
    }

    @Inject(method = "getStack", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$innateFullStack(CallbackInfoReturnable<Integer> cir) {
        if (this.slot == SkillSlots.WEAPON_INNATE && this.skill != null) {
            cir.setReturnValue(Math.max(1, this.skill.getMaxStack()));
        }
    }

    @Inject(method = "getResource()F", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$innateFullResource(CallbackInfoReturnable<Float> cir) {
        if (this.slot == SkillSlots.WEAPON_INNATE) {
            cir.setReturnValue(this.maxResource);
        }
    }

    @Inject(method = "isFull", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$innateAlwaysFull(CallbackInfoReturnable<Boolean> cir) {
        if (this.slot == SkillSlots.WEAPON_INNATE) {
            cir.setReturnValue(true);
        }
    }
}
