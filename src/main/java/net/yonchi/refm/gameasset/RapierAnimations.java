package net.yonchi.refm.gameasset;

import java.util.Random;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.yonchi.refm.api.animation.JointTrack;
import net.yonchi.refm.registry.entries.RapierSounds;
import yesman.epicfight.api.animation.AnimationClip;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.AnimationManager.AnimationBuilder;
import yesman.epicfight.api.animation.AnimationManager.AnimationRegistryEvent;
import yesman.epicfight.api.animation.property.AnimationEvent;
import yesman.epicfight.api.animation.property.MoveCoordFunctions;
import yesman.epicfight.api.animation.property.AnimationEvent.E0;
import yesman.epicfight.api.animation.property.AnimationEvent.InPeriodEvent;
import yesman.epicfight.api.animation.property.AnimationEvent.InTimeEvent;
import yesman.epicfight.api.animation.property.AnimationEvent.Side;
import yesman.epicfight.api.animation.property.AnimationProperty.ActionAnimationProperty;
import yesman.epicfight.api.animation.property.AnimationProperty.AttackAnimationProperty;
import yesman.epicfight.api.animation.property.AnimationProperty.AttackPhaseProperty;
import yesman.epicfight.api.animation.property.AnimationProperty.StaticAnimationProperty;
import yesman.epicfight.api.animation.types.AirSlashAnimation;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.animation.types.ComboAttackAnimation;
import yesman.epicfight.api.animation.types.DashAttackAnimation;
import yesman.epicfight.api.animation.types.DirectStaticAnimation;
import yesman.epicfight.api.animation.types.EntityState;
import yesman.epicfight.api.animation.types.GuardAnimation;
import yesman.epicfight.api.animation.types.MovementAnimation;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.animation.types.AttackAnimation.Phase;
import yesman.epicfight.api.utils.TimePairList;
import yesman.epicfight.api.utils.HitEntityList.Priority;
import yesman.epicfight.api.utils.math.ValueModifier;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.model.armature.HumanoidArmature;
import yesman.epicfight.registry.entries.EpicFightMobEffects;
import yesman.epicfight.registry.entries.EpicFightParticles;
import yesman.epicfight.registry.entries.EpicFightSounds;
import yesman.epicfight.world.damagesource.EpicFightDamageTypeTags;
import yesman.epicfight.world.damagesource.StunType;

public class RapierAnimations {
   public static DirectStaticAnimation EMPTY_ANIMATION = new DirectStaticAnimation() {
      public void loadAnimation() {
      }

      public AnimationClip getAnimationClip() {
         return AnimationClip.EMPTY_CLIP;
      }
   };
   public static AnimationAccessor<AirSlashAnimation> RAPIER_AIR_SLASH;
   public static AnimationAccessor<AirSlashAnimation> RAPIER_AIR_SLASH_ENDER;
   public static AnimationAccessor<AirSlashAnimation> RAPIER_AIR_SLASH_OCEAN;
   public static AnimationAccessor<AirSlashAnimation> RAPIER_AIR_SLASH_WITHER;
   public static AnimationAccessor<DashAttackAnimation> RAPIER_DASH;
   public static AnimationAccessor<DashAttackAnimation> RAPIER_DASH_ENDER;
   public static AnimationAccessor<DashAttackAnimation> RAPIER_DASH_OCEAN;
   public static AnimationAccessor<DashAttackAnimation> RAPIER_DASH_WITHER;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_AUTO1;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_AUTO2;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_AUTO2_ENDER;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_AUTO2_OCEAN;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_AUTO2_WITHER;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_AUTO3;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_AUTO3_ENDER;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_AUTO3_OCEAN;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_AUTO3_WITHER;
   public static AnimationAccessor<StaticAnimation> RAPIER_GUARD;
   public static AnimationAccessor<GuardAnimation> RAPIER_GUARD_HIT;
   public static AnimationAccessor<GuardAnimation> RAPIER_GUARD_DEFLECT1;
   public static AnimationAccessor<GuardAnimation> RAPIER_GUARD_DEFLECT2;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_GUARD_PARRY;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_GUARD_PARRY_ENDER;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_GUARD_PARRY_OCEAN;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_GUARD_PARRY_WITHER;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_GUARD_PARRY_AMETHYST;
   public static AnimationAccessor<StaticAnimation> BIPED_HOLD_RAPIER;
   public static AnimationAccessor<StaticAnimation> BIPED_SNEAK_RAPIER;
   public static AnimationAccessor<MovementAnimation> BIPED_WALK_RAPIER;
   public static AnimationAccessor<MovementAnimation> BIPED_RUN_RAPIER;
   public static AnimationAccessor<MovementAnimation> BIPED_RUN_RAPIER_WITHER;
   public static AnimationAccessor<MovementAnimation> BIPED_SWIM_RAPIER;
   public static AnimationAccessor<AttackAnimation> DEADLYBACKFLIP_FIRST;
   public static AnimationAccessor<AttackAnimation> DEADLYBACKFLIP_FAIL;
   public static AnimationAccessor<AttackAnimation> DEADLYBACKFLIP_SECOND;
   public static AnimationAccessor<AttackAnimation> DEADLYBACKFLIP_SECOND_ENDER;
   public static AnimationAccessor<AttackAnimation> DEADLYBACKFLIP_SECOND_OCEAN;
   public static AnimationAccessor<AttackAnimation> DEADLYBACKFLIP_SECOND_WITHER;
   public static AnimationAccessor<AirSlashAnimation> RAPIER_AIR_SLASH_AMETHYST;
   public static AnimationAccessor<DashAttackAnimation> RAPIER_DASH_AMETHYST;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_AUTO2_AMETHYST;
   public static AnimationAccessor<ComboAttackAnimation> RAPIER_AUTO3_AMETHYST;
   public static AnimationAccessor<AttackAnimation> DEADLYBACKFLIP_SECOND_AMETHYST;

   @SubscribeEvent
   public static void registerAnimations(AnimationRegistryEvent event) {
      event.newBuilder("weaponsofvalor", RapierAnimations::build);
   }

   public static void build(AnimationBuilder builder) {
      BIPED_HOLD_RAPIER = builder.nextAccessor("biped/living/hold_rapier", accessor -> new StaticAnimation(true, accessor, Armatures.BIPED));
      BIPED_SNEAK_RAPIER = builder.nextAccessor("biped/living/sneak_rapier", accessor -> new StaticAnimation(true, accessor, Armatures.BIPED));
      BIPED_WALK_RAPIER = builder.nextAccessor("biped/living/walk_rapier", accessor -> new MovementAnimation(true, accessor, Armatures.BIPED));
      BIPED_RUN_RAPIER = builder.nextAccessor("biped/living/run_rapier", accessor -> new MovementAnimation(true, accessor, Armatures.BIPED));
      BIPED_RUN_RAPIER_WITHER = builder.nextAccessor(
         "biped/living/run_rapier_wither", accessor -> new MovementAnimation(0.26F, true, accessor, Armatures.BIPED)
      );
      BIPED_SWIM_RAPIER = builder.nextAccessor("biped/living/swim_rapier", accessor -> new MovementAnimation(0.5F, true, accessor, Armatures.BIPED));
      RAPIER_AIR_SLASH = builder.nextAccessor(
         "biped/combat/rapier_airslash",
         accessor -> (AirSlashAnimation)new AirSlashAnimation(
                  0.12F, 0.2F, 0.5F, 0.5F, null, ((HumanoidArmature)Armatures.BIPED.get()).toolR, accessor, Armatures.BIPED
               )
               .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.SHORT)
               .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(4.0F))
               .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.FINISHER))
               .addProperty(AttackPhaseProperty.SWING_SOUND, (SoundEvent)RapierSounds.RAPIER_JUMP.get())
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.3F)
               .addProperty(ActionAnimationProperty.MOVE_VERTICAL, false)
      );
      RAPIER_AIR_SLASH_ENDER = builder.nextAccessor(
         "biped/combat/rapier_airslash_ender",
         accessor -> (AirSlashAnimation)new AirSlashAnimation(
                  0.18F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{
                     new Phase(0.0F, 0.2F, 0.44F, 0.64F, 0.78F, 0.78F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.SHORT)
                        .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.FINISHER)),
                     new Phase(0.78F, 0.2F, 0.78F, 1.1F, 1.6F, 1.5F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.FINISHER))
                  }
               )
               .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.6F))
               .addProperty(AttackPhaseProperty.SWING_SOUND, (SoundEvent)RapierSounds.RAPIER_JUMP.get())
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.3F)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
               .addProperty(ActionAnimationProperty.MOVE_VERTICAL, true)
               .addEvents(
                  new AnimationEvent[]{
                     InTimeEvent.create(0.24F, RapierAnimations.ReusableEvents.ENDER_PARTICLES, Side.CLIENT),
                     InTimeEvent.create(0.27F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT),
                     InTimeEvent.create(0.66F, RapierAnimations.ReusableEvents.ENDER_PARTICLES, Side.CLIENT),
                     InTimeEvent.create(0.69F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT)
                  }
               )
      );
      RAPIER_AIR_SLASH_OCEAN = builder.nextAccessor(
         "biped/combat/rapier_airslash_ocean",
         accessor -> (AirSlashAnimation)new AirSlashAnimation(
                  0.12F, 0.38F, 0.56F, 0.56F, null, ((HumanoidArmature)Armatures.BIPED.get()).toolR, accessor, Armatures.BIPED
               )
               .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.SHORT)
               .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(4.0F))
               .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.FINISHER))
               .addProperty(AttackPhaseProperty.SWING_SOUND, (SoundEvent)RapierSounds.RAPIER_JUMP.get())
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.3F)
               .addProperty(ActionAnimationProperty.MOVE_VERTICAL, false)
               .addEvents(
                  new AnimationEvent[]{
                     InPeriodEvent.create(0.1F, 0.56F, RapierAnimations.ReusableEvents.OCEAN_PARTICLES, Side.CLIENT),
                     InPeriodEvent.create(0.38F, 0.5F, RapierAnimations.ReusableEvents.OCEAN_PARTICLES_WEAPON, Side.CLIENT)
                  }
               )
      );
      RAPIER_AIR_SLASH_WITHER = builder.nextAccessor(
         "biped/combat/rapier_airslash_wither",
         accessor -> (AirSlashAnimation)new AirSlashAnimation(
                  0.12F, 0.3F, 0.49F, 0.51F, null, ((HumanoidArmature)Armatures.BIPED.get()).toolR, accessor, Armatures.BIPED
               )
               .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.SHORT)
               .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(4.0F))
               .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.FINISHER))
               .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.WITHER_SHOOT)
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.8F)
               .addProperty(ActionAnimationProperty.MOVE_VERTICAL, false)
               .addEvents(new AnimationEvent[]{InPeriodEvent.create(0.09F, 0.48F, RapierAnimations.ReusableEvents.WITHER_PARTICLES_TINY, Side.CLIENT)})
      );
      RAPIER_DASH = builder.nextAccessor(
         "biped/combat/rapier_dash",
         accessor -> (DashAttackAnimation)new DashAttackAnimation(
                  0.15F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{new Phase(0.0F, 0.42F, 0.69F, 0.8F, 1.0F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, RapierColliderPreset.RAPIER_DASH)}
               )
               .addProperty(AttackPhaseProperty.SWING_SOUND, (SoundEvent)RapierSounds.RAPIER_SWING.get())
               .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(1.0F))
               .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.1F)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
               .addProperty(ActionAnimationProperty.AFFECT_SPEED, true)
               .addProperty(StaticAnimationProperty.FIXED_HEAD_ROTATION, false)
      );
      RAPIER_DASH_ENDER = builder.nextAccessor(
         "biped/combat/rapier_dash_ender",
         accessor -> (DashAttackAnimation)new DashAttackAnimation(
                  0.15F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{new Phase(0.0F, 0.5F, 0.78F, 1.0F, 1.0F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, RapierColliderPreset.RAPIER_DASH)}
               )
               .addProperty(AttackPhaseProperty.SWING_SOUND, (SoundEvent)RapierSounds.RAPIER_SWING.get())
               .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(1.0F))
               .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
               .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
               .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
               .addProperty(ActionAnimationProperty.COORD_SET_BEGIN, MoveCoordFunctions.TRACE_TARGET_DISTANCE)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
               .addEvents(
                  new AnimationEvent[]{
                     InTimeEvent.create(0.33F, RapierAnimations.ReusableEvents.ENDER_PARTICLES, Side.CLIENT),
                     InTimeEvent.create(0.36F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT)
                  }
               )
               .addState(EntityState.MOVEMENT_LOCKED, true)
      );
      RAPIER_DASH_OCEAN = builder.nextAccessor(
         "biped/combat/rapier_dash_ocean",
         accessor -> (DashAttackAnimation)new DashAttackAnimation(
                  0.15F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{new Phase(0.0F, 0.2F, 0.78F, 1.2F, 1.2F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, RapierColliderPreset.RAPIER_DASH)}
               )
               .addProperty(AttackPhaseProperty.SWING_SOUND, (SoundEvent)RapierSounds.RAPIER_OCEAN_WAVE.get())
               .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(1.0F))
               .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(4.0F))
               .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
               .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
               .addProperty(ActionAnimationProperty.AFFECT_SPEED, true)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
               .addEvents(new AnimationEvent[]{InPeriodEvent.create(0.2F, 0.6F, RapierAnimations.ReusableEvents.OCEAN_PARTICLES, Side.CLIENT)})
               .addEvents(
                  new AnimationEvent[]{
                     InPeriodEvent.create(
                        0.18F,
                        0.82F,
                        (entitypatch, self, params) -> {
                           ((LivingEntity)entitypatch.getOriginal()).isInWater();
                           if (entitypatch.getOriginal() instanceof Player) {
                              Player player = (Player)entitypatch.getOriginal();
                              int numParticles = 2;

                              for (int i = 0; i < numParticles; i++) {
                                 Vec3 pos = JointTrack.getJointWithTranslation(
                                    Minecraft.getInstance().player, player, new Vec3f(0.0F, 0.0F, 0.0F), ((HumanoidArmature)Armatures.BIPED.get()).torso
                                 );
                                 if (pos != null) {
                                    Random random = new Random();
                                    double angle = random.nextDouble() * Math.PI * 2.0;
                                    double phi = Math.acos(2.0 * random.nextDouble() - 1.0);
                                    double speed = 0.82;
                                    double vx = speed * Math.sin(phi) * Math.cos(angle);
                                    double vy = speed * Math.sin(phi) * Math.sin(angle);
                                    double vz = Math.cos(phi) * speed;
                                    Particle particle = Minecraft.getInstance()
                                       .particleEngine
                                       .createParticle(ParticleTypes.BUBBLE, pos.x, pos.y, pos.z, vx, vy, vz);
                                    if (particle != null) {
                                       particle.scale(0.92F);
                                       particle.setLifetime(9);
                                    }
                                 }
                              }
                           }
                        },
                        Side.CLIENT
                     )
                  }
               )
               .addProperty(StaticAnimationProperty.FIXED_HEAD_ROTATION, false)
      );
      RAPIER_DASH_WITHER = builder.nextAccessor(
         "biped/combat/rapier_dash_wither",
         accessor -> (DashAttackAnimation)new DashAttackAnimation(
                  0.15F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{new Phase(0.0F, 0.56F, 0.72F, 0.96F, 1.0F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)}
               )
               .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.WITHER_HURT)
               .addProperty(AttackPhaseProperty.HIT_SOUND, (SoundEvent)RapierSounds.RAPIER_HIT.get())
               .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(1.0F))
               .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(2.0F))
               .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
               .addProperty(ActionAnimationProperty.COORD_SET_BEGIN, MoveCoordFunctions.TRACE_TARGET_LOCATION_ROTATION)
               .addProperty(ActionAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(new float[]{0.15F, 0.22F}))
               .addProperty(ActionAnimationProperty.AFFECT_SPEED, true)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
               .addEvents(
                  new AnimationEvent[]{
                     InPeriodEvent.create(0.09F, 0.78F, RapierAnimations.ReusableEvents.WITHER_PARTICLES_TINY, Side.CLIENT),
                     InTimeEvent.create(0.18F, RapierAnimations.ReusableEvents.WITHER_PARTICLES_INSTANT, Side.CLIENT),
                     InTimeEvent.create(0.36F, RapierAnimations.ReusableEvents.WITHER_PARTICLES_INSTANT, Side.CLIENT)
                  }
               )
      );
      RAPIER_AUTO1 = builder.nextAccessor(
         "biped/combat/rapier_auto1",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.12F, 0.3F, 0.5F, 0.72F, 0.52F, null, ((HumanoidArmature)Armatures.BIPED.get()).toolR, accessor, Armatures.BIPED
               )
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.8F)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
      );
      RAPIER_AUTO2 = builder.nextAccessor(
         "biped/combat/rapier_auto2",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.12F, 0.3F, 0.38F, 0.48F, 0.54F, null, ((HumanoidArmature)Armatures.BIPED.get()).toolR, accessor, Armatures.BIPED
               )
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.8F)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
      );
      RAPIER_AUTO2_ENDER = builder.nextAccessor(
         "biped/combat/rapier_auto2_ender",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.18F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{
                     new Phase(0.0F, 0.3F, 0.38F, 0.56F, 0.6F, 0.6F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE),
                     new Phase(0.6F, 0.6F, 0.72F, 0.92F, 0.95F, 1.0F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.6F))
                  }
               )
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.9F)
               .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(new float[]{0.12F, 0.48F}))
               .addEvents(
                  new AnimationEvent[]{
                     InTimeEvent.create(0.6F, RapierAnimations.ReusableEvents.ENDER_PARTICLES, Side.CLIENT),
                     InTimeEvent.create(0.08F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT),
                     InTimeEvent.create(0.5F, RapierAnimations.ReusableEvents.ENDER_PARTICLES, Side.CLIENT),
                     InTimeEvent.create(0.52F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT)
                  }
               )
      );
      RAPIER_AUTO2_OCEAN = builder.nextAccessor(
         "biped/combat/rapier_auto2_ocean",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.18F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{
                     new Phase(0.0F, 0.3F, 0.28F, 0.54F, 0.6F, 0.6F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE),
                     new Phase(0.6F, 0.6F, 0.68F, 0.82F, 0.82F, 0.86F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.6F))
                  }
               )
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.9F)
               .addEvents(new AnimationEvent[]{InPeriodEvent.create(0.2F, 0.86F, RapierAnimations.ReusableEvents.OCEAN_PARTICLES_WEAPON, Side.CLIENT)})
      );
      RAPIER_AUTO2_WITHER = builder.nextAccessor(
         "biped/combat/rapier_auto2_wither",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.12F, 0.3F, 0.46F, 0.66F, 0.66F, null, ((HumanoidArmature)Armatures.BIPED.get()).toolR, accessor, Armatures.BIPED
               )
               .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.WITHER_SHOOT)
               .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2F))
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.9F)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
               .addEvents(new AnimationEvent[]{InPeriodEvent.create(0.48F, 0.64F, RapierAnimations.ReusableEvents.WITHER_PARTICLES_TINY, Side.CLIENT)})
      );
      RAPIER_AUTO3 = builder.nextAccessor(
         "biped/combat/rapier_auto3",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.18F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{
                     new Phase(0.0F, 0.3F, 0.25F, 0.42F, 0.5F, 0.5F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE),
                     new Phase(0.5F, 0.6F, 0.58F, 0.8F, 0.82F, 0.82F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.75F))
                  }
               )
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.1F)
      );
      RAPIER_AUTO3_ENDER = builder.nextAccessor(
         "biped/combat/rapier_auto3_ender",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.18F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{
                     new Phase(0.0F, 0.3F, 0.25F, 0.42F, 0.5F, 0.5F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE),
                     new Phase(0.5F, 0.6F, 0.58F, 0.8F, 0.82F, 0.82F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.75F))
                  }
               )
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.1F)
               .addEvents(
                  new AnimationEvent[]{
                     InTimeEvent.create(0.08F, RapierAnimations.ReusableEvents.ENDER_PARTICLES, Side.CLIENT),
                     InTimeEvent.create(0.11F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT),
                     InTimeEvent.create(0.36F, RapierAnimations.ReusableEvents.ENDER_PARTICLES, Side.CLIENT),
                     InTimeEvent.create(0.39F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT)
                  }
               )
      );
      RAPIER_AUTO3_OCEAN = builder.nextAccessor(
         "biped/combat/rapier_auto3_ocean",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.18F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{
                     new Phase(0.0F, 0.3F, 0.28F, 0.52F, 0.6F, 0.6F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE),
                     new Phase(0.6F, 0.6F, 0.86F, 1.1F, 1.1F, 1.1F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.75F))
                  }
               )
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.1F)
               .addEvents(new AnimationEvent[]{InPeriodEvent.create(0.24F, 1.2F, RapierAnimations.ReusableEvents.OCEAN_PARTICLES_WEAPON, Side.CLIENT)})
      );
      RAPIER_AUTO3_WITHER = builder.nextAccessor(
         "biped/combat/rapier_auto3_wither",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.18F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{
                     new Phase(0.0F, 0.3F, 0.33F, 0.46F, 0.48F, 0.5F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.33F))
                        .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.WITHER_SHOOT)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE),
                     new Phase(0.5F, 0.6F, 0.66F, 0.72F, 0.72F, 1.0F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.66F))
                        .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.WITHER_SHOOT)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.SHORT)
                  }
               )
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.1F)
               .addEvents(
                  new AnimationEvent[]{
                     InPeriodEvent.create(0.32F, 0.48F, RapierAnimations.ReusableEvents.WITHER_PARTICLES_TINY, Side.CLIENT),
                     InPeriodEvent.create(0.52F, 0.72F, RapierAnimations.ReusableEvents.WITHER_PARTICLES_TINY, Side.CLIENT)
                  }
               )
      );
      RAPIER_GUARD = builder.nextAccessor("biped/skill/guard_rapier", accessor -> new StaticAnimation(0.25F, true, accessor, Armatures.BIPED));
      RAPIER_GUARD_HIT = builder.nextAccessor("biped/skill/guard_rapier_hit", accessor -> new GuardAnimation(0.03F, accessor, Armatures.BIPED));
      RAPIER_GUARD_DEFLECT1 = builder.nextAccessor("biped/skill/guard_rapier_deflect1", accessor -> new GuardAnimation(0.02F, accessor, Armatures.BIPED));
      RAPIER_GUARD_DEFLECT2 = builder.nextAccessor("biped/skill/guard_rapier_deflect2", accessor -> new GuardAnimation(0.02F, accessor, Armatures.BIPED));
      RAPIER_GUARD_PARRY = builder.nextAccessor(
         "biped/skill/guard_rapier_parry",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.12F, 0.42F, 0.56F, 0.6F, null, ((HumanoidArmature)Armatures.BIPED.get()).toolR, accessor, Armatures.BIPED
               )
               .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.6F))
               .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(99.0F))
               .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(3.0F))
               .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
               .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE)
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.0F)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
               .addState(EntityState.MOVEMENT_LOCKED, true)
      );
      RAPIER_GUARD_PARRY_ENDER = builder.nextAccessor(
         "biped/skill/guard_rapier_parry_ender",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.12F, 0.56F, 0.76F, 0.78F, null, ((HumanoidArmature)Armatures.BIPED.get()).toolR, accessor, Armatures.BIPED
               )
               .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.8F))
               .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(99.0F))
               .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(3.0F))
               .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
               .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE)
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.0F)
               .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
               .addProperty(ActionAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(new float[]{0.2F, 1.0F}))
               .addEvents(
                  new AnimationEvent[]{
                     InTimeEvent.create(0.28F, RapierAnimations.ReusableEvents.ENDER_PARTICLES, Side.CLIENT),
                     InTimeEvent.create(0.31F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT)
                  }
               )
               .addState(EntityState.TURNING_LOCKED, true)
               .addState(EntityState.MOVEMENT_LOCKED, true)
      );
      RAPIER_GUARD_PARRY_OCEAN = builder.nextAccessor(
         "biped/skill/guard_rapier_parry_ocean",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.18F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{
                     new Phase(0.0F, 0.3F, 0.28F, 0.32F, 0.35F, 0.4F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.33F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(99.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE)
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE),
                     new Phase(0.4F, 0.3F, 0.42F, 0.48F, 0.56F, 0.6F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.33F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(99.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.SHORT),
                     new Phase(0.6F, 0.3F, 0.66F, 0.84F, 0.92F, 1.0F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.33F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(99.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE)
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE),
                     new Phase(1.0F, 0.3F, 1.1F, 1.24F, 1.3F, 1.32F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.33F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(99.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE),
                     new Phase(1.32F, 0.3F, 1.38F, 1.5F, 1.5F, 1.52F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.66F))
                        .addProperty(AttackPhaseProperty.HIT_SOUND, SoundEvents.PLAYER_SPLASH_HIGH_SPEED)
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(99.0F))
                        .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(3.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE)
                  }
               )
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.8F)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
               .addEvents(
                  new AnimationEvent[]{
                     InPeriodEvent.create(0.32F, 1.2F, RapierAnimations.ReusableEvents.OCEAN_PARTICLES_TINY, Side.CLIENT),
                     InPeriodEvent.create(0.26F, 1.36F, RapierAnimations.ReusableEvents.OCEAN_PARTICLES_WEAPON, Side.CLIENT)
                  }
               )
               .addState(EntityState.MOVEMENT_LOCKED, true)
      );
      RAPIER_GUARD_PARRY_WITHER = builder.nextAccessor(
         "biped/skill/guard_rapier_parry_wither",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.18F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{
                     new Phase(0.0F, 0.3F, 0.25F, 0.3F, 0.35F, 0.4F, ((HumanoidArmature)Armatures.BIPED.get()).rootJoint, RapierColliderPreset.SCREAM)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.3F))
                        .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.setter(33.0F))
                        .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.WITHER_DEATH)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, SoundEvents.EMPTY)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.SHORT)
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE),
                     new Phase(0.4F, 0.3F, 0.5F, 0.65F, 0.7F, 0.75F, ((HumanoidArmature)Armatures.BIPED.get()).rootJoint, RapierColliderPreset.SCREAM)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.3F))
                        .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.setter(33.0F))
                        .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.EMPTY)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, SoundEvents.EMPTY)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE)
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE),
                     new Phase(0.75F, 0.3F, 0.9F, 1.0F, 1.05F, 1.1F, ((HumanoidArmature)Armatures.BIPED.get()).rootJoint, RapierColliderPreset.SCREAM)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.3F))
                        .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.setter(33.0F))
                        .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.EMPTY)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, SoundEvents.EMPTY)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE)
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE),
                     new Phase(1.1F, 0.3F, 1.25F, 1.4F, 1.45F, 1.5F, ((HumanoidArmature)Armatures.BIPED.get()).rootJoint, RapierColliderPreset.SCREAM)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.9F))
                        .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.setter(33.0F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(99.0F))
                        .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(3.0F))
                        .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.EMPTY)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, SoundEvents.WITHER_HURT)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE)
                  }
               )
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.0F)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
               .addEvents(
                  new AnimationEvent[]{
                     InTimeEvent.create(
                        0.12F,
                        (entitypatch, param2, param3) -> ((LivingEntity)entitypatch.getOriginal())
                              .addEffect(
                                 new MobEffectInstance(
                                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder((MobEffect)EpicFightMobEffects.STUN_IMMUNITY.get()), 38, 0, true, false, false
                                 )
                              ),
                        Side.SERVER
                     ),
                     InPeriodEvent.create(0.24F, 1.44F, RapierAnimations.ReusableEvents.WITHER_PARTICLES_BIG, Side.CLIENT),
                     InPeriodEvent.create(0.24F, 0.72F, RapierAnimations.ReusableEvents.WITHER_PARTICLES, Side.CLIENT),
                     InPeriodEvent.create(0.48F, 1.68F, RapierAnimations.ReusableEvents.WITHER_PARTICLES_TINY, Side.CLIENT),
                     InTimeEvent.create(0.26F, (entitypatch, param2, param3) -> {
                        ((LivingEntity)entitypatch.getOriginal()).addEffect(new MobEffectInstance(MobEffects.DARKNESS, 48, 1, true, false, false));
                        ((LivingEntity)entitypatch.getOriginal()).addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 42, 2, true, false, false));
                     }, Side.SERVER)
                  }
               )
               .addState(EntityState.MOVEMENT_LOCKED, true)
      );
      DEADLYBACKFLIP_FAIL = builder.nextAccessor(
         "biped/skill/rapier_backflip_fail",
         accessor -> (AttackAnimation)new AttackAnimation(
                  0.0F, 0.0F, 0.0F, 0.0F, 0.28F, RapierColliderPreset.KICK, ((HumanoidArmature)Armatures.BIPED.get()).rootJoint, accessor, Armatures.BIPED
               )
               .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.EMPTY)
               .addProperty(AttackPhaseProperty.HIT_SOUND, SoundEvents.EMPTY)
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.6F)
               .addProperty(AttackAnimationProperty.AFFECT_SPEED, true)
               .addProperty(AttackAnimationProperty.ATTACK_SPEED_FACTOR, 0.0F)
               .addProperty(ActionAnimationProperty.COORD_START_KEYFRAME_INDEX, 1)
               .addState(EntityState.SKILL_EXECUTABLE, false)
               .addState(EntityState.TURNING_LOCKED, false)
      );
      DEADLYBACKFLIP_FIRST = builder.nextAccessor(
         "biped/skill/rapier_backflip_first",
         accessor -> (AttackAnimation)new AttackAnimation(
                  0.1F, 0.2F, 0.32F, 0.96F, 1.0F, RapierColliderPreset.KICK, ((HumanoidArmature)Armatures.BIPED.get()).rootJoint, accessor, Armatures.BIPED
               )
               .addProperty(AttackPhaseProperty.HIT_PRIORITY, Priority.TARGET)
               .addProperty(AttackPhaseProperty.SWING_SOUND, (SoundEvent)EpicFightSounds.WHOOSH_BIG.get())
               .addProperty(AttackPhaseProperty.HIT_SOUND, (SoundEvent)EpicFightSounds.BLUNT_HIT.get())
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.4F)
               .addProperty(AttackAnimationProperty.AFFECT_SPEED, true)
               .addProperty(AttackAnimationProperty.ATTACK_SPEED_FACTOR, 0.0F)
               .addProperty(AttackAnimationProperty.REACH, 0.0F)
               .addProperty(ActionAnimationProperty.DEST_LOCATION_PROVIDER, MoveCoordFunctions.ATTACK_TARGET_LOCATION)
               .addProperty(ActionAnimationProperty.COORD_SET_BEGIN, null)
               .addProperty(ActionAnimationProperty.COORD_SET_TICK, MoveCoordFunctions.TRACE_TARGET_DISTANCE)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
               .addProperty(ActionAnimationProperty.MOVE_VERTICAL, true)
               .addEvents(new AnimationEvent[]{InPeriodEvent.create(0.0F, 0.4F, (entitypatch, self, params) -> {
                  ((LivingEntity)entitypatch.getOriginal()).resetFallDistance();
                  if (entitypatch.getOriginal() instanceof Player) {
                     Player player = (Player)entitypatch.getOriginal();
                     player.yCloak = 0.0;
                     player.yCloakO = 0.0;
                  }
               }, Side.BOTH)})
               .addState(EntityState.TURNING_LOCKED, true)
               .addState(EntityState.MOVEMENT_LOCKED, true)
      );
      DEADLYBACKFLIP_SECOND = builder.nextAccessor(
         "biped/skill/rapier_backflip_second",
         accessor -> (AttackAnimation)new AttackAnimation(
                  0.2F, 0.2F, 1.36F, 1.82F, 1.92F, null, ((HumanoidArmature)Armatures.BIPED.get()).toolR, accessor, Armatures.BIPED
               )
               .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
               .addProperty(AttackPhaseProperty.HIT_SOUND, (SoundEvent)RapierSounds.RAPIER_SKILL.get())
               .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.0F)
               .addProperty(AttackAnimationProperty.ATTACK_SPEED_FACTOR, 0.3F)
               .addProperty(ActionAnimationProperty.COORD_SET_TICK, MoveCoordFunctions.TRACE_TARGET_LOCATION_ROTATION)
               .addProperty(ActionAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(new float[]{0.0F, 0.5F}))
               .addProperty(ActionAnimationProperty.MOVE_VERTICAL, true)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
               .addState(EntityState.MOVEMENT_LOCKED, true)
      );
      DEADLYBACKFLIP_SECOND_ENDER = builder.nextAccessor(
         "biped/skill/rapier_backflip_second_ender",
         accessor -> (AttackAnimation)new AttackAnimation(
                  0.2F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{
                     new Phase(0.0F, 0.2F, 1.06F, 1.32F, 1.4F, 1.4F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.FALL)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, (SoundEvent)RapierSounds.RAPIER_HIT.get()),
                     new Phase(1.4F, 0.2F, 1.52F, 1.8F, 1.92F, 1.92F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, (SoundEvent)RapierSounds.RAPIER_HIT.get()),
                     new Phase(1.92F, 0.2F, 2.0F, 2.3F, 2.4F, 2.4F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, RapierColliderPreset.RAPIER_DASH)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, (SoundEvent)RapierSounds.RAPIER_SKILL.get())
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                  }
               )
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.1F)
               .addProperty(AttackAnimationProperty.ATTACK_SPEED_FACTOR, 0.4F)
               .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
               .addProperty(ActionAnimationProperty.COORD_SET_BEGIN, MoveCoordFunctions.TRACE_TARGET_LOCATION_ROTATION)
               .addProperty(ActionAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(new float[]{0.1F, 2.2F}))
               .addProperty(ActionAnimationProperty.MOVE_VERTICAL, true)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
               .addEvents(
                  new AnimationEvent[]{
                     InTimeEvent.create(0.44F, RapierAnimations.ReusableEvents.ENDER_PARTICLES, Side.CLIENT),
                     InTimeEvent.create(0.47F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT),
                     InTimeEvent.create(1.24F, RapierAnimations.ReusableEvents.ENDER_PARTICLES, Side.CLIENT),
                     InTimeEvent.create(1.27F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT),
                     InTimeEvent.create(1.66F, RapierAnimations.ReusableEvents.ENDER_PARTICLES, Side.CLIENT),
                     InTimeEvent.create(1.69F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT),
                     InTimeEvent.create(2.16F, RapierAnimations.ReusableEvents.ENDER_PARTICLES, Side.CLIENT),
                     InTimeEvent.create(2.19F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT),
                     InPeriodEvent.create(0.4F, 2.0F, (entitypatch, self, params) -> {
                        ((LivingEntity)entitypatch.getOriginal()).resetFallDistance();
                        if (entitypatch.getOriginal() instanceof Player) {
                           Player player = (Player)entitypatch.getOriginal();
                           player.yCloak = 0.0;
                           player.yCloakO = 0.0;
                        }
                     }, Side.BOTH)
                  }
               )
               .addState(EntityState.MOVEMENT_LOCKED, true)
      );
      DEADLYBACKFLIP_SECOND_OCEAN = builder.nextAccessor(
         "biped/skill/rapier_backflip_second_ocean",
         accessor -> (AttackAnimation)new AttackAnimation(
                  0.2F, 0.2F, 0.86F, 1.28F, 1.32F, null, ((HumanoidArmature)Armatures.BIPED.get()).toolR, accessor, Armatures.BIPED
               )
               .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
               .addProperty(AttackPhaseProperty.HIT_SOUND, (SoundEvent)RapierSounds.RAPIER_OCEAN_WAVE.get())
               .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.0F)
               .addProperty(AttackAnimationProperty.ATTACK_SPEED_FACTOR, 0.4F)
               .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
               .addProperty(ActionAnimationProperty.COORD_SET_TICK, MoveCoordFunctions.TRACE_TARGET_LOCATION_ROTATION)
               .addProperty(ActionAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(new float[]{0.1F, 1.2F}))
               .addProperty(ActionAnimationProperty.MOVE_VERTICAL, true)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
               .addEvents(
                  new AnimationEvent[]{
                     InTimeEvent.create(0.24F, RapierAnimations.ReusableEvents.OCEAN_PARTICLES_SOUND, Side.CLIENT),
                     InPeriodEvent.create(0.24F, 0.8F, RapierAnimations.ReusableEvents.OCEAN_PARTICLES, Side.CLIENT),
                     InPeriodEvent.create(0.78F, 1.2F, RapierAnimations.ReusableEvents.OCEAN_PARTICLES_TINY, Side.CLIENT),
                     InPeriodEvent.create(0.0F, 1.2F, (entitypatch, self, params) -> {
                        ((LivingEntity)entitypatch.getOriginal()).resetFallDistance();
                        if (entitypatch.getOriginal() instanceof Player) {
                           Player player = (Player)entitypatch.getOriginal();
                           player.yCloak = 0.0;
                           player.yCloakO = 0.0;
                        }
                     }, Side.BOTH)
                  }
               )
               .addState(EntityState.MOVEMENT_LOCKED, true)
      );
      DEADLYBACKFLIP_SECOND_WITHER = builder.nextAccessor(
         "biped/skill/rapier_backflip_second_wither",
         accessor -> (AttackAnimation)new AttackAnimation(
                  0.2F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{
                     new Phase(0.0F, 0.2F, 1.86F, 2.1F, 2.12F, 2.12F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE)
                        .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.WITHER_HURT)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, SoundEvents.WITHER_SHOOT),
                     new Phase(2.12F, 0.2F, 2.12F, 2.22F, 2.24F, 2.24F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.SHORT)
                        .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.WITHER_SHOOT),
                     new Phase(2.24F, 0.2F, 2.24F, 2.34F, 2.36F, 2.36F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE)
                        .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.WITHER_SHOOT),
                     new Phase(2.36F, 0.2F, 2.36F, 2.46F, 2.48F, 2.48F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE)
                        .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.WITHER_SHOOT),
                     new Phase(2.48F, 0.2F, 2.86F, 3.1F, 3.2F, 3.2F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, (SoundEvent)RapierSounds.RAPIER_SKILL.get())
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.WITHER_SPAWN)
                  }
               )
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.0F)
               .addProperty(AttackAnimationProperty.ATTACK_SPEED_FACTOR, 0.4F)
               .addProperty(ActionAnimationProperty.COORD_SET_BEGIN, MoveCoordFunctions.TRACE_TARGET_LOCATION_ROTATION)
               .addProperty(ActionAnimationProperty.MOVE_VERTICAL, true)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
               .addEvents(
                  new AnimationEvent[]{
                     InTimeEvent.create(0.66F, RapierAnimations.ReusableEvents.WITHER_PARTICLES_SOUND, Side.CLIENT),
                     InPeriodEvent.create(0.69F, 0.82F, RapierAnimations.ReusableEvents.WITHER_PARTICLES, Side.CLIENT),
                     InPeriodEvent.create(1.26F, 1.48F, RapierAnimations.ReusableEvents.WITHER_PARTICLES, Side.CLIENT),
                     InPeriodEvent.create(1.6F, 2.4F, RapierAnimations.ReusableEvents.WITHER_PARTICLES_TINY, Side.CLIENT),
                     InPeriodEvent.create(2.6F, 2.8F, RapierAnimations.ReusableEvents.WITHER_PARTICLES, Side.CLIENT),
                     InTimeEvent.create(
                        0.24F,
                        (entitypatch, param2, param3) -> ((LivingEntity)entitypatch.getOriginal())
                              .addEffect(new MobEffectInstance(MobEffects.DARKNESS, 69, 0, true, false, false)),
                        Side.SERVER
                     )
                  }
               )
               .addState(EntityState.MOVEMENT_LOCKED, true)
      );
      RAPIER_AIR_SLASH_AMETHYST = builder.nextAccessor(
         "biped/combat/rapier_airslash_amethyst",
         accessor -> (AirSlashAnimation)new AirSlashAnimation(
                  0.1F, 0.38F, 0.56F, 0.56F, null, ((HumanoidArmature)Armatures.BIPED.get()).toolR, accessor, Armatures.BIPED
               )
               .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.SHORT)
               .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.FINISHER))
               .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.AMETHYST_BLOCK_FALL)
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.3F)
               .addProperty(ActionAnimationProperty.MOVE_VERTICAL, false)
               .addEvents(new AnimationEvent[]{InPeriodEvent.create(0.12F, 0.48F, RapierAnimations.ReusableEvents.ENCHANT_PARTICLES, Side.BOTH)})
      );
      RAPIER_DASH_AMETHYST = builder.nextAccessor(
         "biped/combat/rapier_dash_amethyst",
         accessor -> (DashAttackAnimation)new DashAttackAnimation(
                  0.15F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{new Phase(0.0F, 0.5F, 0.78F, 1.0F, 1.0F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)}
               )
               .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.AMETHYST_CLUSTER_FALL)
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
               .addProperty(ActionAnimationProperty.COORD_SET_TICK, MoveCoordFunctions.TRACE_TARGET_LOCATION_ROTATION)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
               .addEvents(new AnimationEvent[]{InTimeEvent.create(0.26F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT)})
               .addEvents(
                  new AnimationEvent[]{
                     InPeriodEvent.create(0.16F, 0.48F, RapierAnimations.ReusableEvents.ENCHANT_PARTICLES, Side.BOTH),
                     InPeriodEvent.create(0.56F, 0.8F, (entitypatch, self, params) -> {
                        if (!entitypatch.isLogicalClient()) {
                           Entity entity = entitypatch.getOriginal();
                           ((ServerLevel)entity.level())
                              .sendParticles(ParticleTypes.WAX_OFF, entity.xo, entity.yo + 1.0, entity.zo, 10, 0.45, 0.45, 0.45, 0.05);
                        }
                     }, Side.BOTH)
                  }
               )
               .addState(EntityState.MOVEMENT_LOCKED, true)
      );
      RAPIER_AUTO2_AMETHYST = builder.nextAccessor(
         "biped/combat/rapier_auto2_amethyst",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.18F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{
                     new Phase(0.0F, 0.3F, 0.33F, 0.46F, 0.48F, 0.5F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.35F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE),
                     new Phase(0.5F, 0.6F, 0.66F, 0.72F, 0.72F, 1.0F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.68F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.SHORT)
                  }
               )
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.1F)
               .addEvents(
                  new AnimationEvent[]{
                     InPeriodEvent.create(0.18F, 0.24F, RapierAnimations.ReusableEvents.ENCHANT_PARTICLES, Side.BOTH),
                     InPeriodEvent.create(0.28F, 0.36F, RapierAnimations.ReusableEvents.ENCHANT_PARTICLES, Side.BOTH)
                  }
               )
      );
      RAPIER_AUTO3_AMETHYST = builder.nextAccessor(
         "biped/combat/rapier_auto3_amethyst",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.18F,
                  accessor,
                  Armatures.BIPED,
                  new Phase[]{
                     new Phase(0.0F, 0.3F, 0.25F, 0.42F, 0.5F, 0.5F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.35F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NONE),
                     new Phase(0.5F, 0.6F, 0.58F, 0.8F, 0.82F, 0.82F, ((HumanoidArmature)Armatures.BIPED.get()).toolR, null)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.7F))
                  }
               )
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.1F)
               .addEvents(
                  new AnimationEvent[]{
                     InTimeEvent.create(0.085F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT),
                     InTimeEvent.create(0.36F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT)
                  }
               )
               .addEvents(
                  new AnimationEvent[]{
                     InPeriodEvent.create(0.24F, 0.28F, RapierAnimations.ReusableEvents.ENCHANT_PARTICLES, Side.BOTH),
                     InPeriodEvent.create(0.32F, 0.42F, RapierAnimations.ReusableEvents.ENCHANT_PARTICLES, Side.BOTH)
                  }
               )
      );
      DEADLYBACKFLIP_SECOND_AMETHYST = builder.nextAccessor(
         "biped/skill/rapier_backflip_second_amethyst",
         accessor -> (AttackAnimation)new AttackAnimation(
                  0.2F, 0.2F, 0.86F, 1.28F, 1.32F, null, ((HumanoidArmature)Armatures.BIPED.get()).toolR, accessor, Armatures.BIPED
               )
               .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
               .addProperty(AttackPhaseProperty.HIT_SOUND, (SoundEvent)RapierSounds.RAPIER_HIT.get())
               .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.0F)
               .addProperty(AttackAnimationProperty.ATTACK_SPEED_FACTOR, 0.4F)
               .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
               .addProperty(ActionAnimationProperty.COORD_SET_TICK, MoveCoordFunctions.TRACE_TARGET_LOCATION_ROTATION)
               .addProperty(ActionAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(new float[]{0.1F, 1.2F}))
               .addProperty(ActionAnimationProperty.MOVE_VERTICAL, true)
               .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
               .addEvents(new AnimationEvent[]{InTimeEvent.create(0.24F, RapierAnimations.ReusableEvents.OCEAN_PARTICLES_SOUND, Side.CLIENT)})
               .addEvents(
                  new AnimationEvent[]{
                     InPeriodEvent.create(0.24F, 1.28F, RapierAnimations.ReusableEvents.ENCHANT_PARTICLES, Side.BOTH),
                     InPeriodEvent.create(0.56F, 0.8F, (entitypatch, self, params) -> {
                        if (!entitypatch.isLogicalClient()) {
                           Entity entity = entitypatch.getOriginal();
                           ((ServerLevel)entity.level())
                              .sendParticles(ParticleTypes.WAX_OFF, entity.xo, entity.yo + 1.0, entity.zo, 10, 0.45, 0.45, 0.45, 0.05);
                        }
                     }, Side.BOTH),
                     InPeriodEvent.create(0.0F, 1.2F, (entitypatch, self, params) -> {
                        ((LivingEntity)entitypatch.getOriginal()).resetFallDistance();
                        if (entitypatch.getOriginal() instanceof Player player) {
                           player.yCloak = 0.0;
                           player.yCloakO = 0.0;
                        }
                     }, Side.BOTH)
                  }
               )
               .addState(EntityState.MOVEMENT_LOCKED, true)
      );
      RAPIER_GUARD_PARRY_AMETHYST = builder.nextAccessor(
         "biped/skill/guard_rapier_parry_amethyst",
         accessor -> (ComboAttackAnimation)new ComboAttackAnimation(
                  0.12F, 0.56F, 0.76F, 0.78F, null, ((HumanoidArmature)Armatures.BIPED.get()).toolR, accessor, Armatures.BIPED
               )
               .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.setter(3.8F))
               .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(99.0F))
               .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(3.0F))
               .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
               .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE)
               .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.0F)
               .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
               .addState(EntityState.MOVEMENT_LOCKED, true)
               .addState(EntityState.TURNING_LOCKED, true)
               .addEvents(new AnimationEvent[]{InTimeEvent.create(0.31F, RapierAnimations.ReusableEvents.ENDER_IMAGE, Side.CLIENT)})
               .addEvents(
                  new AnimationEvent[]{
                     InPeriodEvent.create(0.24F, 0.8F, RapierAnimations.ReusableEvents.ENCHANT_PARTICLES, Side.BOTH),
                     InPeriodEvent.create(0.4F, 0.96F, (entitypatch, self, params) -> {
                        if (!entitypatch.isLogicalClient()) {
                           Entity entity = entitypatch.getOriginal();
                           ((ServerLevel)entity.level())
                              .sendParticles(ParticleTypes.WAX_OFF, entity.xo, entity.yo + 1.0, entity.zo, 10, 0.45, 0.45, 0.45, 0.05);
                        }
                     }, Side.BOTH)
                  }
               )
      );
   }

   public static class ReusableEvents {
      public static final E0 ENCHANT_PARTICLES = (entitypatch, self, params) -> {
         if (!entitypatch.isLogicalClient()) {
            Entity entity = entitypatch.getOriginal();
            ((ServerLevel)entity.level()).sendParticles(ParticleTypes.ENCHANT, entity.xo, entity.yo + 1.0, entity.zo, 10, 0.45, 0.45, 0.45, 0.05);
         }
      };
      private static final E0 ENDER_PARTICLES = (entitypatch, self, params) -> {
         Entity entity = entitypatch.getOriginal();
         RandomSource random = ((LivingEntity)entitypatch.getOriginal()).getRandom();
         ClientLevel clientLevel = Minecraft.getInstance().level;
         if (clientLevel != null) {
            double horizontalRadius = 1.2;

            for (int i = 0; i < 69; i++) {
               double xOffset = (random.nextDouble() - 0.4) * horizontalRadius;
               double yOffset = (random.nextDouble() - random.nextDouble()) * 1.4;
               double zOffset = (random.nextDouble() - 0.4) * horizontalRadius;
               clientLevel.addParticle(ParticleTypes.PORTAL, entity.getX() + xOffset, entity.getY() + yOffset, entity.getZ() + zOffset, 0.0, 0.6, 0.0);
            }
         }
      };
      private static final E0 ENDER_IMAGE = (entitypatch, self, params) -> {
         Entity entity = entitypatch.getOriginal();
         entity.level()
            .addParticle(
               (ParticleOptions)EpicFightParticles.WHITE_AFTERIMAGE.get(),
               entity.getX(),
               entity.getY(),
               entity.getZ(),
               Double.longBitsToDouble((long)entity.getId()),
               0.0,
               0.0
            );
         entity.playSound(SoundEvents.FOX_TELEPORT, 1.0F, 1.2F);
      };
      private static final E0 OCEAN_PARTICLES = (entitypatch, self, params) -> {
         RandomSource random = RandomSource.create();
         Entity entity = entitypatch.getOriginal();
         double sphereRadius = 0.69;
         double yStretchFactor = 1.42;

         for (int i = 0; i < 6; i++) {
            double theta = random.nextDouble() * 2.0 * Math.PI;
            double phi = Math.acos(2.0 * random.nextDouble() - 1.0);
            double xOffset = sphereRadius * Math.sin(phi) * Math.cos(theta);
            double yOffset = sphereRadius * Math.sin(phi) * Math.sin(theta) * yStretchFactor + 0.5;
            double zOffset = sphereRadius * Math.cos(phi);
            double vxOffset = xOffset * -0.1;
            double vyOffset = yOffset * -0.1;
            double vzOffset = zOffset * -0.1;
            Particle particle1 = Minecraft.getInstance()
               .particleEngine
               .createParticle(
                  ParticleTypes.RAIN, entity.getX() + xOffset, entity.getY() + yOffset + 0.3, entity.getZ() + zOffset, vxOffset, vyOffset, vzOffset
               );
            if (particle1 != null) {
               particle1.scale(1.46F);
               particle1.setLifetime(5);
            }
         }
      };
      private static final E0 OCEAN_PARTICLES_TINY = (entitypatch, self, params) -> {
         RandomSource random = RandomSource.create();
         Entity entity = entitypatch.getOriginal();
         double horizontalRadius = 1.2;

         for (int i = 0; i < 4; i++) {
            double xOffset = (random.nextDouble() - 0.5) * horizontalRadius;
            double yOffset = (random.nextDouble() - random.nextDouble()) * 1.5;
            double zOffset = (random.nextDouble() - 0.5) * horizontalRadius;
            Particle particle1 = Minecraft.getInstance()
               .particleEngine
               .createParticle(ParticleTypes.FALLING_WATER, entity.getX() + xOffset, entity.getY() + yOffset, entity.getZ() + zOffset, 0.0, 0.5, 0.0);
            if (particle1 != null) {
               particle1.scale(1.12F);
               particle1.setLifetime(7);
            }
         }
      };
      private static final E0 OCEAN_PARTICLES_WEAPON = (entitypatch, self, params) -> {
         Entity entity = entitypatch.getOriginal();
         int numParticles = 5;

         for (int i = 0; i < numParticles; i++) {
            Vec3 wep = JointTrack.getJointWithTranslation(
               Minecraft.getInstance().player, entity, new Vec3f(0.0F, 0.0F, -0.8F), ((HumanoidArmature)Armatures.BIPED.get()).toolR
            );
            if (wep != null) {
               Vec3 direction = ((LivingEntity)entitypatch.getOriginal()).getLookAngle().normalize();
               double t = (double)i / (double)numParticles;
               Vec3 point = wep.add(direction.scale(t * 2.0));
               Particle particle1 = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.BUBBLE, point.x, point.y, point.z, 0.0, 0.0, 0.0);
               Particle particle2 = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.BUBBLE_POP, point.x, point.y, point.z, 0.0, 0.0, 0.0);
               if (particle1 != null & particle2 != null) {
                  particle1.scale(0.86F);
                  particle1.setLifetime(12);
                  particle2.scale(0.86F);
                  particle2.setLifetime(8);
               }
            }
         }
      };
      private static final E0 OCEAN_PARTICLES_SOUND = (entitypatch, self, params) -> {
         Entity entity = entitypatch.getOriginal();
         entity.playSound((SoundEvent)RapierSounds.RAPIER_OCEAN_JUMP.get());
      };
      private static final E0 WITHER_PARTICLES = (entitypatch, self, params) -> {
         Entity entity = entitypatch.getOriginal();
         RandomSource random = ((LivingEntity)entitypatch.getOriginal()).getRandom();
         double sphereRadius = 0.66;

         for (int i = 0; i < 8; i++) {
            double theta = random.nextDouble() * 2.0 * Math.PI;
            double phi = Math.acos(2.0 * random.nextDouble() - 1.0);
            double xOffset = sphereRadius * Math.sin(phi) * Math.cos(theta);
            double yOffset = sphereRadius * Math.sin(phi) * Math.sin(theta);
            double zOffset = sphereRadius * Math.cos(phi);
            double vxOffset = xOffset * 0.2;
            double vyOffset = yOffset * 0.2;
            double vzOffset = zOffset * 0.2;
            Particle particle1 = Minecraft.getInstance()
               .particleEngine
               .createParticle(
                  ParticleTypes.LARGE_SMOKE, entity.getX() + xOffset, entity.getY() + yOffset + 0.6, entity.getZ() + zOffset, vxOffset, vyOffset, vzOffset
               );
            if (particle1 != null) {
               particle1.scale(1.12F);
               particle1.setLifetime(13);
            }
         }
      };
      private static final E0 WITHER_PARTICLES_TINY = (entitypatch, self, params) -> {
         Entity entity = entitypatch.getOriginal();
         RandomSource random = ((LivingEntity)entitypatch.getOriginal()).getRandom();
         double horizontalRadius = 1.2;

         for (int i = 0; i < 20; i++) {
            double hxOffset = (random.nextDouble() - 0.6) * horizontalRadius;
            double hyOffset = (random.nextDouble() - random.nextDouble()) * 1.8;
            double hzOffset = (random.nextDouble() - 0.6) * horizontalRadius;
            double vxOffset = random.nextDouble() * 0.12 - 0.06;
            double vyOffset = 0.066;
            double vzOffset = random.nextDouble() * 0.12 - 0.06;
            Particle particle1 = Minecraft.getInstance()
               .particleEngine
               .createParticle(ParticleTypes.SMOKE, entity.getX() + hxOffset, entity.getY() + hyOffset, entity.getZ() + hzOffset, vxOffset, vyOffset, vzOffset);
            if (particle1 != null) {
               particle1.setLifetime(8);
            }
         }
      };
      private static final E0 WITHER_PARTICLES_BIG = (entitypatch, self, params) -> {
         Entity entity = entitypatch.getOriginal();
         RandomSource random = ((LivingEntity)entitypatch.getOriginal()).getRandom();
         double sphereRadius = 2.0;

         for (int i = 0; i < 18; i++) {
            double theta = random.nextDouble() * 2.0 * Math.PI;
            double phi = Math.acos(2.0 * random.nextDouble() - 1.0);
            double xOffset = sphereRadius * Math.sin(phi) * Math.cos(theta);
            double yOffset = sphereRadius * Math.sin(phi) * Math.sin(theta);
            double zOffset = sphereRadius * Math.cos(phi);
            double vxOffset = xOffset * 0.2;
            double vyOffset = yOffset * 0.2;
            double vzOffset = zOffset * 0.2;
            Particle particle1 = Minecraft.getInstance()
               .particleEngine
               .createParticle(
                  ParticleTypes.LARGE_SMOKE, entity.getX() + xOffset, entity.getY() + yOffset, entity.getZ() + zOffset, vxOffset, vyOffset, vzOffset
               );
            if (particle1 != null) {
               particle1.scale(0.66F);
               particle1.setLifetime(16);
            }
         }
      };
      private static final E0 WITHER_PARTICLES_INSTANT = (entitypatch, self, params) -> {
         Entity entity = entitypatch.getOriginal();
         RandomSource random = ((LivingEntity)entitypatch.getOriginal()).getRandom();
         ClientLevel clientLevel = Minecraft.getInstance().level;
         if (clientLevel != null) {
            double sphereRadius = 0.66;

            for (int i = 0; i < 18; i++) {
               double theta = random.nextDouble() * 2.0 * Math.PI;
               double phi = Math.acos(2.0 * random.nextDouble() - 1.0);
               double xOffset = sphereRadius * Math.sin(phi) * Math.cos(theta);
               double yOffset = sphereRadius * Math.sin(phi) * Math.sin(theta);
               double zOffset = sphereRadius * Math.cos(phi);
               double vxOffset = xOffset * 0.2;
               double vyOffset = yOffset * 0.2;
               double vzOffset = zOffset * 0.2;
               clientLevel.addParticle(
                  ParticleTypes.LARGE_SMOKE, entity.getX() + xOffset, entity.getY() + yOffset + 0.6, entity.getZ() + zOffset, vxOffset, vyOffset, vzOffset
               );
            }
         }
      };
      private static final E0 WITHER_PARTICLES_SOUND = (entitypatch, self, params) -> {
         Entity entity = entitypatch.getOriginal();
         entity.playSound(SoundEvents.WITHER_AMBIENT);
      };
   }
}
