package com.bycrushed.weaponsofvalor.event;

import com.bycrushed.weaponsofvalor.item.ModWeaponHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class ModDoorInteractionHandler {

    public static boolean isDoorBlock(Block block) {
        return block instanceof DoorBlock || block instanceof TrapDoorBlock || block instanceof FenceGateBlock;
    }

    public static boolean canOpenDoor(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof DoorBlock door) {
            return door.type().canOpenByHand();
        }
        if (block instanceof TrapDoorBlock) {
            return block != Blocks.IRON_TRAPDOOR;
        }
        if (block instanceof FenceGateBlock) {
            return true;
        }
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);

        if (isDoorBlock(state.getBlock()) && canOpenDoor(state)) {
            Player player = event.getEntity();
            ItemStack held = player.getItemInHand(event.getHand());
            ItemStack main = player.getMainHandItem();
            if (ModWeaponHelper.isWeapon(held) || ModWeaponHelper.isWeapon(main)) {
                event.setUseBlock(TriState.TRUE);
                event.setUseItem(TriState.FALSE);
            }
        }
    }
}
