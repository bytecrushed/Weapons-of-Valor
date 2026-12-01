package net.yonchi.refm.registry.entries;

import net.yonchi.refm.gameasset.RapierAnimations;
import yesman.epicfight.api.animation.LivingMotion;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.ex_cap.data.Moveset;
import yesman.epicfight.registry.deferred.MovesetRegister;
import yesman.epicfight.registry.deferred.holders.DeferredMoveset;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.guard.GuardSkill.BlockType;

public final class RapierModMovesets {
   public static final MovesetRegister REGISTRY = MovesetRegister.create("weaponsofvalor");
   public static final DeferredMoveset RAPIER = REGISTRY.registerMoveset(
      "rapier",
      () -> Moveset.builder()
            .addComboAttacks(
               new AnimationAccessor[]{
                  RapierAnimations.RAPIER_AUTO1,
                  RapierAnimations.RAPIER_AUTO2,
                  RapierAnimations.RAPIER_AUTO3,
                  RapierAnimations.RAPIER_DASH,
                  RapierAnimations.RAPIER_AIR_SLASH
               }
            )
            .revelationAttack(RapierAnimations.RAPIER_GUARD_PARRY)
            .addInnateSkill((itemStack, patch) -> (Skill)RapierSkills.DEADLYBACKFLIP.get())
            .addLivingMotionsRecursive(RapierAnimations.BIPED_HOLD_RAPIER, new LivingMotion[]{LivingMotions.IDLE, LivingMotions.JUMP, LivingMotions.SWIM})
            .addLivingMotionsRecursive(RapierAnimations.BIPED_WALK_RAPIER, new LivingMotion[]{LivingMotions.WALK, LivingMotions.CHASE})
            .addLivingMotionsRecursive(RapierAnimations.BIPED_SNEAK_RAPIER, new LivingMotion[]{LivingMotions.KNEEL, LivingMotions.SNEAK})
            .addLivingMotionModifier(LivingMotions.BLOCK, RapierAnimations.RAPIER_GUARD)
            .addLivingMotionModifier(LivingMotions.RUN, RapierAnimations.BIPED_RUN_RAPIER)
            .addGuardAnimations(BlockType.GUARD, new AnimationAccessor[]{RapierAnimations.RAPIER_GUARD_HIT})
            .addGuardAnimations(
               BlockType.ADVANCED_GUARD, new AnimationAccessor[]{RapierAnimations.RAPIER_GUARD_DEFLECT1, RapierAnimations.RAPIER_GUARD_DEFLECT2}
            )
   );
   public static final DeferredMoveset ENDER_RAPIER = REGISTRY.registerMoveset(
      "ender_rapier",
      () -> Moveset.builder()
            .parent(RAPIER)
            .setPassiveSkill(RapierSkills.ENDER_PASSIVE)
            .addComboAttacks(
               new AnimationAccessor[]{
                  RapierAnimations.RAPIER_AUTO1,
                  RapierAnimations.RAPIER_AUTO2_ENDER,
                  RapierAnimations.RAPIER_AUTO3_ENDER,
                  RapierAnimations.RAPIER_DASH_ENDER,
                  RapierAnimations.RAPIER_AIR_SLASH_ENDER
               }
            )
            .revelationAttack(RapierAnimations.RAPIER_GUARD_PARRY_ENDER)
            .addInnateSkill((itemStack, patch) -> (Skill)RapierSkills.DEADLYBACKFLIP_ENDER.get())
   );
   public static final DeferredMoveset OCEAN_RAPIER = REGISTRY.registerMoveset(
      "ocean_rapier",
      () -> Moveset.builder()
            .parent(RAPIER)
            .setPassiveSkill(RapierSkills.OCEAN_PASSIVE)
            .addComboAttacks(
               new AnimationAccessor[]{
                  RapierAnimations.RAPIER_AUTO1,
                  RapierAnimations.RAPIER_AUTO2_OCEAN,
                  RapierAnimations.RAPIER_AUTO3_OCEAN,
                  RapierAnimations.RAPIER_DASH_OCEAN,
                  RapierAnimations.RAPIER_AIR_SLASH_OCEAN
               }
            )
            .revelationAttack(RapierAnimations.RAPIER_GUARD_PARRY_OCEAN)
            .addInnateSkill((itemStack, patch) -> (Skill)RapierSkills.DEADLYBACKFLIP_OCEAN.get())
            .addLivingMotionModifier(LivingMotions.SWIM, RapierAnimations.BIPED_SWIM_RAPIER)
   );
   public static final DeferredMoveset WITHER_RAPIER = REGISTRY.registerMoveset(
      "wither_rapier",
      () -> Moveset.builder()
            .parent(RAPIER)
            .setPassiveSkill(RapierSkills.WITHER_PASSIVE)
            .addComboAttacks(
               new AnimationAccessor[]{
                  RapierAnimations.RAPIER_AUTO1,
                  RapierAnimations.RAPIER_AUTO2_WITHER,
                  RapierAnimations.RAPIER_AUTO3_WITHER,
                  RapierAnimations.RAPIER_DASH_WITHER,
                  RapierAnimations.RAPIER_AIR_SLASH_WITHER
               }
            )
            .revelationAttack(RapierAnimations.RAPIER_GUARD_PARRY_WITHER)
            .addInnateSkill((itemStack, patch) -> (Skill)RapierSkills.DEADLYBACKFLIP_WITHER.get())
            .addLivingMotionModifier(LivingMotions.RUN, RapierAnimations.BIPED_RUN_RAPIER_WITHER)
   );
   public static final DeferredMoveset AMETHYST_RAPIER = REGISTRY.registerMoveset(
      "amethyst_rapier",
      () -> Moveset.builder()
            .parent(RAPIER)
            .addComboAttacks(
               new AnimationAccessor[]{
                  RapierAnimations.RAPIER_AUTO1,
                  RapierAnimations.RAPIER_AUTO2_AMETHYST,
                  RapierAnimations.RAPIER_AUTO3_AMETHYST,
                  RapierAnimations.RAPIER_DASH_AMETHYST,
                  RapierAnimations.RAPIER_AIR_SLASH_AMETHYST
               }
            )
            .revelationAttack(RapierAnimations.RAPIER_GUARD_PARRY_AMETHYST)
            .addInnateSkill((itemStack, patch) -> (Skill)RapierSkills.DEADLYBACKFLIP_AMETHYST.get())
   );

   private RapierModMovesets() {
   }
}
