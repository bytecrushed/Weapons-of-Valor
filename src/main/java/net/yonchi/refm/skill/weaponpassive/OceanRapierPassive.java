package net.yonchi.refm.skill.weaponpassive;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.yonchi.refm.api.animation.JointTrack;
import yesman.epicfight.api.event.EntityEventListener;
import yesman.epicfight.api.event.EpicFightEventHooks.Player;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.model.armature.HumanoidArmature;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.passive.PassiveSkill;

public class OceanRapierPassive extends PassiveSkill {
   public OceanRapierPassive(SkillBuilder<?> builder) {
      super(builder);
   }

   public void onInitiate(SkillContainer container, EntityEventListener eventListener) {
      super.onInitiate(container, eventListener);
      eventListener.registerEvent(
         Player.TICK_EPICFIGHT_MODE,
         event -> {
            LivingEntity player = (LivingEntity)container.getExecutor().getOriginal();
            if (player != null) {
               if (player.isInWater()) {
                  int duration = 5;
                  int amplifier1 = 1;
                  int amplifier2 = 0;
                  MobEffectInstance dolphinEffect = new MobEffectInstance(MobEffects.DOLPHINS_GRACE, duration, amplifier1, true, false);
                  MobEffectInstance breathingEffect = new MobEffectInstance(MobEffects.CONDUIT_POWER, duration, amplifier2, true, false);
                  player.addEffect(dolphinEffect);
                  player.addEffect(breathingEffect);
                  if (player.isSprinting() && player.isUnderWater()) {
                     Vec3 velocity = player.getDeltaMovement();
                     double speed = Math.sqrt(velocity.x * velocity.x + velocity.y * velocity.y + velocity.z * velocity.z);
                     double speedThreshold = 0.286;
                     if (speed > speedThreshold) {
                        int numParticles = 2;

                        for (int i = 0; i < numParticles; i++) {
                           float x_L = -0.08F;
                           float x_R = 0.08F;
                           float dynamicY = getDynamicYRotation(player.getXRot());
                           float dynamicX = getDynamicXOffset(player.getXRot());
                           Vec3 pos_L = JointTrack.getJointWithTranslation(
                              Minecraft.getInstance().player, player, new Vec3f(x_L, dynamicY, dynamicX), ((HumanoidArmature)Armatures.BIPED.get()).legL
                           );
                           Vec3 pos_R = JointTrack.getJointWithTranslation(
                              Minecraft.getInstance().player, player, new Vec3f(x_R, dynamicY, dynamicX), ((HumanoidArmature)Armatures.BIPED.get()).legR
                           );
                           if (pos_L != null) {
                              Particle particle = Minecraft.getInstance()
                                 .particleEngine
                                 .createParticle(
                                    ParticleTypes.BUBBLE,
                                    pos_L.x,
                                    pos_L.y,
                                    pos_L.z,
                                    player.getDeltaMovement().x,
                                    player.getDeltaMovement().y,
                                    player.getDeltaMovement().z
                                 );
                              if (particle != null) {
                                 particle.scale(0.92F);
                                 particle.setLifetime(12);
                              }
                           }

                           if (pos_R != null) {
                              Particle particle = Minecraft.getInstance()
                                 .particleEngine
                                 .createParticle(
                                    ParticleTypes.BUBBLE,
                                    pos_R.x,
                                    pos_R.y,
                                    pos_R.z,
                                    player.getDeltaMovement().x,
                                    player.getDeltaMovement().y,
                                    player.getDeltaMovement().z
                                 );
                              if (particle != null) {
                                 particle.scale(0.92F);
                                 particle.setLifetime(12);
                              }
                           }
                        }
                     }
                  }
               } else if (player.hasEffect(MobEffects.DOLPHINS_GRACE)) {
                  MobEffectInstance effect = player.getEffect(MobEffects.DOLPHINS_GRACE);
                  if (effect != null && effect.getDuration() < 10) {
                     player.removeEffect(MobEffects.DOLPHINS_GRACE);
                     player.removeEffect(MobEffects.CONDUIT_POWER);
                  }
               }

               if (!player.isInWater() && player.hasEffect(MobEffects.DOLPHINS_GRACE)) {
                  MobEffectInstance effect = player.getEffect(MobEffects.DOLPHINS_GRACE);
                  if (effect != null && effect.getDuration() < 10) {
                     player.removeEffect(MobEffects.DOLPHINS_GRACE);
                     player.removeEffect(MobEffects.CONDUIT_POWER);
                  }
               }
            }
         },
         this
      );
   }

   public void onRemoved(SkillContainer container) {
      super.onRemoved(container);
      LivingEntity player = (LivingEntity)container.getExecutor().getOriginal();
      if (player != null && player.hasEffect(MobEffects.DOLPHINS_GRACE)) {
         MobEffectInstance effect = player.getEffect(MobEffects.DOLPHINS_GRACE);
         if (effect != null && effect.getDuration() < 10) {
            player.removeEffect(MobEffects.DOLPHINS_GRACE);
            player.removeEffect(MobEffects.CONDUIT_POWER);
         }
      }
   }

   public static float getDynamicXOffset(float pitch) {
      float lookingUp = 0.2F;
      float lookingDown = -1.12F;
      float lookingStraight = -0.72F;
      return pitch <= 0.0F ? lookingUp + (pitch + 90.0F) / 90.0F * -0.92F : lookingStraight + pitch / 90.0F * (lookingDown + 0.72F);
   }

   public static float getDynamicYRotation(float pitch) {
      float lookingUp = 0.1F;
      float lookingDown = -0.52F;
      float lookingStraight = 0.52F;
      return pitch <= 0.0F ? lookingUp + (pitch + 90.0F) / 90.0F * 0.42F : lookingStraight + pitch / 90.0F * (lookingDown - 0.52F);
   }
}
