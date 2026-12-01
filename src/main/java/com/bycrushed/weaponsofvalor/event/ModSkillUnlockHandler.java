package com.bycrushed.weaponsofvalor.event;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import yesman.epicfight.network.EpicFightNetworkManager;
import yesman.epicfight.network.server.SPInitSkills;
import yesman.epicfight.registry.entries.EpicFightSkills;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;
import yesman.epicfight.world.capabilities.skill.PlayerSkills;

public class ModSkillUnlockHandler {

    public static void unlockAndEquipDefaults(ServerPlayer player) {
        if (player == null) {
            return;
        }

        ServerPlayerPatch patch = EpicFightCapabilities.getServerPlayerPatch(player);
        if (patch == null) {
            return;
        }

        PlayerSkills playerSkills = patch.getPlayerSkills();
        if (playerSkills == null) {
            return;
        }

        // 1. Learn all learnable skills
        for (DeferredHolder<Skill, ? extends Skill> entry : EpicFightSkills.REGISTRY.getEntries()) {
            Skill skill = entry.get();
            if (skill != null && skill.getCategory() != null && skill.getCategory().learnable()) {
                if (!playerSkills.hasLearned(skill)) {
                    playerSkills.addLearnedSkill(skill);
                }
            }
        }

        // 2. By default equip Roll as Dodge if empty or null
        SkillContainer dodgeContainer = playerSkills.getSkillContainerFor(SkillSlots.DODGE);
        if (dodgeContainer != null && (dodgeContainer.isEmpty() || dodgeContainer.getSkill() == null)) {
            Skill roll = EpicFightSkills.ROLL.get();
            if (roll != null) {
                dodgeContainer.setSkill(roll, true);
            }
        }

        // 3. By default equip Phantom Ascent as Mobility if empty or null
        SkillContainer moverContainer = playerSkills.getSkillContainerFor(SkillSlots.MOVER);
        if (moverContainer != null && (moverContainer.isEmpty() || moverContainer.getSkill() == null)) {
            Skill phantomAscent = EpicFightSkills.PHANTOM_ASCENT.get();
            if (phantomAscent != null) {
                moverContainer.setSkill(phantomAscent, true);
            }
        }

        // 4. By default equip Parry as Guard if empty or null
        SkillContainer guardContainer = playerSkills.getSkillContainerFor(SkillSlots.GUARD);
        if (guardContainer != null && (guardContainer.isEmpty() || guardContainer.getSkill() == null)) {
            Skill parry = EpicFightSkills.PARRYING.get();
            if (parry != null) {
                guardContainer.setSkill(parry, true);
            }
        }

        // 5. Synchronize entire skill state to local player and sync containers to local/remote
        try {
            EpicFightNetworkManager.sendToPlayer(new SPInitSkills(playerSkills), player);
            if (dodgeContainer != null && dodgeContainer.hasSkill()) {
                EpicFightNetworkManager.sendToPlayer(dodgeContainer.createSyncPacketToLocalPlayer(), player);
                EpicFightNetworkManager.sendToAllPlayerTrackingThisEntity(dodgeContainer.createSyncPacketToRemotePlayer(), player);
            }
            if (moverContainer != null && moverContainer.hasSkill()) {
                EpicFightNetworkManager.sendToPlayer(moverContainer.createSyncPacketToLocalPlayer(), player);
                EpicFightNetworkManager.sendToAllPlayerTrackingThisEntity(moverContainer.createSyncPacketToRemotePlayer(), player);
            }
            if (guardContainer != null && guardContainer.hasSkill()) {
                EpicFightNetworkManager.sendToPlayer(guardContainer.createSyncPacketToLocalPlayer(), player);
                EpicFightNetworkManager.sendToAllPlayerTrackingThisEntity(guardContainer.createSyncPacketToRemotePlayer(), player);
            }
        } catch (Throwable ignored) {}
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            unlockAndEquipDefaults(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            unlockAndEquipDefaults(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            unlockAndEquipDefaults(serverPlayer);
        }
    }
}
