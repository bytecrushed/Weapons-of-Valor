package com.bycrushed.weaponsofvalor.event;

import com.bycrushed.weaponsofvalor.client.thirdperson.ModThirdPersonClient;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

public class ModFightModeHandler {

    public static void init() {
        // Permanently prevent switching to vanilla mode so skills (dodge, mover) are always available
        EpicFightEventHooks.Player.TOGGLE_MODE.registerEvent(event -> {
            if (event.getPlayerMode() == PlayerPatch.PlayerMode.VANILLA) {
                event.cancel();
            }
        });

        // Cancel combo attacks when outside slot 1
        EpicFightEventHooks.Player.COMBO_ATTACK.registerEvent(event -> {
            Player player = event.getPlayerPatch().getOriginal();
            if (player.getInventory().selected != 0) {
                event.cancel();
            }
        });

        // Cancel weapon innate and guard skills outside slot 1 (Dodge and Mover skills remain available!)
        EpicFightEventHooks.Player.CAST_SKILL.registerEvent(event -> {
            Player player = event.getPlayerPatch().getOriginal();
            if (player.getInventory().selected != 0) {
                var slot = event.getSkillContainer().getSlot();
                if (slot == yesman.epicfight.skill.SkillSlots.WEAPON_INNATE || slot == yesman.epicfight.skill.SkillSlots.GUARD) {
                    event.cancel();
                }
            }
        });
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            enforceCorrectMode(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof Player player) {
            com.bycrushed.weaponsofvalor.combat.InnateSkillCooldownManager.reset(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            enforceCorrectMode(serverPlayer);
            com.bycrushed.weaponsofvalor.combat.InnateSkillCooldownManager.reset(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            enforceCorrectMode(serverPlayer);
            enforceDedicatedWeaponSlot(serverPlayer);
        }
    }

    private static void enforceDedicatedWeaponSlot(Player player) {
        boolean inventoryChanged = false;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (com.bycrushed.weaponsofvalor.item.ModItemFilter.isDisallowedOrRemoved(stack)) {
                player.getInventory().setItem(i, ItemStack.EMPTY);
                inventoryChanged = true;
            }
        }

        if (inventoryChanged) {
            player.inventoryMenu.broadcastChanges();
        }

        ItemStack slot0 = player.getInventory().getItem(0);
        if (!slot0.isEmpty() && !com.bycrushed.weaponsofvalor.item.ModWeaponHelper.isWeapon(slot0)) {
            int emptySlot = -1;
            for (int i = 1; i < 36; i++) {
                if (player.getInventory().getItem(i).isEmpty()) {
                    emptySlot = i;
                    break;
                }
            }
            if (emptySlot != -1) {
                player.getInventory().setItem(emptySlot, slot0.copy());
                player.getInventory().setItem(0, ItemStack.EMPTY);
            } else {
                player.drop(slot0.copy(), false);
                player.getInventory().setItem(0, ItemStack.EMPTY);
            }
            player.inventoryMenu.broadcastChanges();
        }
    }

    private static void enforceCorrectMode(ServerPlayer serverPlayer) {
        try {
            ServerPlayerPatch patch = EpicFightCapabilities.getServerPlayerPatch(serverPlayer);
            if (patch != null && !patch.isEpicFightMode()) {
                patch.toEpicFightMode(true);
            }
        } catch (Throwable ignored) {}
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.getInventory().selected != 0 && (com.bycrushed.weaponsofvalor.item.ModWeaponHelper.isWeapon(player.getMainHandItem()) || com.bycrushed.weaponsofvalor.item.ModWeaponHelper.isWeapon(player.getOffhandItem()))) {
            event.setCanceled(true);
            player.displayClientMessage(Component.literal("§eRight-click (RMB) to equip weapon to slot 1"), true);
        }
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Player player) {
            if (player.getInventory().selected != 0 && (com.bycrushed.weaponsofvalor.item.ModWeaponHelper.isWeapon(player.getMainHandItem()) || com.bycrushed.weaponsofvalor.item.ModWeaponHelper.isWeapon(player.getOffhandItem()))) {
                event.setCanceled(true);
                player.displayClientMessage(Component.literal("§eRight-click (RMB) to equip weapon to slot 1"), true);
            }
        }
    }
}
