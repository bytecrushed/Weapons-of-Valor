package com.bycrushed.weaponsofvalor.item;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.item.WeaponItem;

public class ModWeaponHelper {

    public static boolean isWeapon(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (item instanceof ArmorItem) return false;
        if (item instanceof ModArmorItem) return false;
        if (item instanceof net.minecraft.world.item.ShieldItem) return false;
        if (item instanceof ModWeaponItem) return true;
        // Normal Minecraft axes should not be treated as weapons
        if (item instanceof AxeItem) return false;
        if (item instanceof WeaponItem) return true;
        if (item instanceof SwordItem) return true;
        if (item instanceof BowItem) return false;
        if (item instanceof CrossbowItem) return false;
        if (item instanceof TridentItem) return true;
        if (item instanceof MaceItem) return true;

        try {
            var cap = EpicFightCapabilities.getItemStackCapability(stack);
            if (cap != null && !cap.isEmpty() && cap.getWeaponCategory() != null && cap.getWeaponCategory() != CapabilityItem.WeaponCategories.NOT_WEAPON) {
                return true;
            }
        } catch (Throwable ignored) {}

        return false;
    }
}
