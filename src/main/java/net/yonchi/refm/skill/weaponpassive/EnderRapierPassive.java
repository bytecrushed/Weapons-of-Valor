package net.yonchi.refm.skill.weaponpassive;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import yesman.epicfight.api.event.EntityEventListener;
import yesman.epicfight.api.event.EpicFightEventHooks.Entity;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.passive.PassiveSkill;

public class EnderRapierPassive extends PassiveSkill {
   private long lastTeleportTime = 0L;
   private static final long COOLDOWN_TIME = 3600L;

   public EnderRapierPassive(SkillBuilder<?> builder) {
      super(builder);
   }

   public void onInitiate(SkillContainer container, EntityEventListener eventListener) {
      super.onInitiate(container, eventListener);
      eventListener.registerEvent(Entity.HIT_BY_PROJECTILE, event -> {
         LivingEntity target = (LivingEntity)container.getExecutor().getOriginal();
         if (target != null && target.isAlive()) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - this.lastTeleportTime >= 3600L) {
               event.cancel();
               if (!target.level().isClientSide) {
                  this.teleportToSafeLocation(target);
               }
            }
         }
      }, this);
   }

   private void teleportToSafeLocation(LivingEntity entity) {
      this.lastTeleportTime = System.currentTimeMillis();
      Random random = new Random();
      int attempts = 24;

      for (int i = 0; i < attempts; i++) {
         float yaw = entity.getYHeadRot();
         float adjustedYaw = yaw + 90.0F;
         if (adjustedYaw > 180.0F) {
            adjustedYaw -= 360.0F;
         }

         if (adjustedYaw < -180.0F) {
            adjustedYaw += 360.0F;
         }

         double distance = 1.5 + random.nextDouble();
         double offsetX = Math.cos(Math.toRadians((double)adjustedYaw)) * distance;
         double offsetZ = Math.sin(Math.toRadians((double)adjustedYaw)) * distance;
         double newX = entity.getX() + offsetX;
         double newZ = entity.getZ() + offsetZ;
         int newY = (int)Math.floor(entity.getY());
         BlockPos pos = new BlockPos((int)Math.floor(newX), newY, (int)Math.floor(newZ));

         while (pos.getY() > entity.level().getMinBuildHeight() && !entity.level().getBlockState(pos).isAir()) {
            pos = pos.below();
         }

         BlockPos above = pos.above();
         if (entity.level().getBlockState(pos).isAir() && entity.level().getBlockState(above).isAir()) {
            this.spawnPortalParticles(entity, entity.level().random);
            entity.teleportTo(newX, (double)pos.getY(), newZ);
            this.spawnPortalParticles(entity, entity.level().random);
            entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.FOX_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.2F);
            return;
         }
      }
   }

   private void spawnPortalParticles(net.minecraft.world.entity.Entity entity, RandomSource random) {
      if (entity.level() instanceof ServerLevel serverLevel) {
         double horizontalRadius = 1.2;

         for (int i = 0; i < 69; i++) {
            double xOffset = (random.nextDouble() - 0.4) * horizontalRadius;
            double yOffset = (random.nextDouble() - random.nextDouble()) * 1.4;
            double zOffset = (random.nextDouble() - 0.4) * horizontalRadius;
            serverLevel.sendParticles(ParticleTypes.PORTAL, entity.getX() + xOffset, entity.getY() + yOffset, entity.getZ() + zOffset, 1, 0.0, 0.2, 0.0, 0.0);
         }
      }
   }
}
