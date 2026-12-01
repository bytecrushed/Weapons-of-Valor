package com.bycrushed.weaponsofvalor.event;

import com.bycrushed.weaponsofvalor.item.ModWeaponHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class ModWeaponEquipHandler {

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND || player.getInventory().selected == 0) {
            return;
        }

        if (trySwapWeaponToSlot1(player)) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND || player.getInventory().selected == 0) {
            return;
        }

        ItemStack held = player.getMainHandItem();
        if (!ModWeaponHelper.isWeapon(held)) {
            return;
        }

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);

        // Allow interacting with containers, doors, buttons, and levers when not crouching
        if (!player.isCrouching()) {
            if (state.getMenuProvider(level, pos) != null
                    || state.is(BlockTags.DOORS)
                    || state.is(BlockTags.TRAPDOORS)
                    || state.is(BlockTags.BUTTONS)
                    || state.getBlock() instanceof net.minecraft.world.level.block.LeverBlock) {
                return;
            }
        }

        if (trySwapWeaponToSlot1(player)) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND || player.getInventory().selected == 0) {
            return;
        }

        ItemStack held = player.getMainHandItem();
        if (!ModWeaponHelper.isWeapon(held)) {
            return;
        }

        // Allow interacting with villagers, tamable animals, or vehicles when not crouching
        if (!player.isCrouching()) {
            if (event.getTarget() instanceof net.minecraft.world.entity.npc.Villager
                    || event.getTarget() instanceof net.minecraft.world.entity.TamableAnimal
                    || event.getTarget() instanceof net.minecraft.world.entity.vehicle.VehicleEntity) {
                return;
            }
        }

        if (trySwapWeaponToSlot1(player)) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    public static boolean trySwapWeaponToSlot1(Player player) {
        int selected = player.getInventory().selected;
        if (selected == 0) {
            return false;
        }

        ItemStack heldWeapon = player.getMainHandItem();
        if (heldWeapon.getItem() instanceof net.minecraft.world.item.ArmorItem || !ModWeaponHelper.isWeapon(heldWeapon)) {
            return false;
        }

        ItemStack slot0 = player.getInventory().getItem(0);

        player.getInventory().setItem(0, heldWeapon.copy());
        player.getInventory().setItem(selected, slot0.copy());

        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.inventoryMenu.broadcastChanges();
        }

        player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ARMOR_EQUIP_IRON.value(),
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );

        player.displayClientMessage(
                Component.literal("§aEquipped " + heldWeapon.getHoverName().getString() + " to Slot 1"),
                true
        );

        return true;
    }
}
