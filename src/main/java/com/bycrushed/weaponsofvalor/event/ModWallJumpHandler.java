package com.bycrushed.weaponsofvalor.event;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import yesman.epicfight.registry.entries.EpicFightSkillDataKeys;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.skill.mover.PhantomAscentSkill;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

public class ModWallJumpHandler {

    @SubscribeEvent
    public static void onPlayerTickPre(PlayerTickEvent.Pre event) {
        processWallJump(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerTickPost(PlayerTickEvent.Post event) {
        processWallJump(event.getEntity());
    }

    public static void processWallJump(Player player) {
        if (player == null || player.onGround() || player.isPassenger()) {
            return;
        }

        if (isTouchingWall(player)) {
            try {
                PlayerPatch<?> patch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
                if (patch != null) {
                    SkillContainer moverContainer = patch.getSkill(SkillSlots.MOVER);
                    if (moverContainer != null && moverContainer.getSkill() instanceof PhantomAscentSkill) {
                        Integer jumpCount = moverContainer.getDataManager().getDataValue(EpicFightSkillDataKeys.JUMP_COUNT);
                        if (jumpCount != null && jumpCount > 0) {
                            moverContainer.getDataManager().setData(EpicFightSkillDataKeys.JUMP_COUNT, 1);
                        }
                        if (moverContainer.getStack() < 1) {
                            moverContainer.setStack(1);
                            moverContainer.setResource(moverContainer.getMaxResource());
                        }
                        player.fallDistance = 0.0F;
                        moverContainer.getDataManager().setData(EpicFightSkillDataKeys.PROTECT_NEXT_FALL, Boolean.TRUE);
                    }
                }
            } catch (Throwable ignored) {}
        }
    }

    public static boolean isTouchingWall(Player player) {
        if (player.horizontalCollision) {
            return true;
        }
        Level level = player.level();
        if (level == null) {
            return false;
        }
        AABB box = player.getBoundingBox().inflate(0.08, -0.05, 0.08);
        return !level.noCollision(player, box);
    }
}
