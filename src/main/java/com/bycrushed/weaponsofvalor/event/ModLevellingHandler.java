package com.bycrushed.weaponsofvalor.event;

import com.bycrushed.weaponsofvalor.item.ModArmorItem;
import com.bycrushed.weaponsofvalor.item.ModDataComponents;
import com.bycrushed.weaponsofvalor.item.ModWeaponItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import javax.annotation.Nullable;

public class ModLevellingHandler {

    public static int getLevel(ItemStack stack) {
        if (stack.isEmpty()) {
            return 1;
        }
        return stack.getOrDefault(ModDataComponents.ITEM_LEVEL.get(), 1);
    }

    public static void setLevel(ItemStack stack, int level) {
        if (stack.isEmpty()) {
            return;
        }
        int clamped = Math.min(99, Math.max(1, level));
        stack.set(ModDataComponents.ITEM_LEVEL.get(), clamped);
    }

    public static int getBonus(int level) {
        return Math.min(99, Math.max(0, level - 1));
    }

    public static int getBonus(ItemStack stack) {
        return getBonus(getLevel(stack));
    }

    public static double getAttackSpeedBonus(int level) {
        return getBonus(level) * 0.1;
    }

    public static double getAttackSpeedBonus(ItemStack stack) {
        return getAttackSpeedBonus(getLevel(stack));
    }

    public static String getPrefix(int level) {
        return "";
    }

    public static String getPrefix(ItemStack stack) {
        return getPrefix(getLevel(stack));
    }

    public static ChatFormatting getPrefixColor(int level) {
        return ChatFormatting.WHITE;
    }

    public static MutableComponent formatItemName(ItemStack stack, Component baseName) {
        return baseName.copy();
    }

    public static boolean isModEquipment(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.getItem() instanceof ModWeaponItem || stack.getItem() instanceof ModArmorItem;
    }

    public static boolean canMerge(ItemStack a, ItemStack b) {
        if (!isModEquipment(a) || !isModEquipment(b)) {
            return false;
        }
        if (a.getItem() != b.getItem()) {
            return false;
        }
        return getLevel(a) < 99 || getLevel(b) < 99;
    }

    public static boolean mergeMenuSlots(AbstractContainerMenu menu, @Nullable Player player, @Nullable Level level) {
        boolean merged = false;
        int slotCount = menu.slots.size();

        for (int i = 0; i < slotCount; i++) {
            Slot slotA = menu.getSlot(i);
            ItemStack target = slotA.getItem();
            if (!isModEquipment(target) || getLevel(target) >= 99) {
                continue;
            }

            for (int j = i + 1; j < slotCount; j++) {
                Slot slotB = menu.getSlot(j);
                ItemStack source = slotB.getItem();

                if (canMerge(target, source)) {
                    int levelA = getLevel(target);
                    int levelB = getLevel(source);
                    int newLevel = Math.min(99, levelA == levelB ? levelA + 1 : Math.max(levelA, levelB));
                    setLevel(target, newLevel);
                    source.shrink(1);
                    if (source.isEmpty()) {
                        slotB.set(ItemStack.EMPTY);
                    }
                    slotA.setChanged();
                    slotB.setChanged();
                    merged = true;

                    if (player != null && level != null && !level.isClientSide()) {
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.55f, 1.2f);
                    }

                    if (getLevel(target) >= 99) {
                        break;
                    }
                }
            }
        }

        if (merged) {
            menu.broadcastChanges();
        }
        return merged;
    }

    public static boolean mergeContainer(Container container, @Nullable Player player, @Nullable Level level) {
        boolean merged = false;
        int size = container.getContainerSize();

        for (int i = 0; i < size; i++) {
            ItemStack target = container.getItem(i);
            if (!isModEquipment(target) || getLevel(target) >= 99) {
                continue;
            }

            for (int j = i + 1; j < size; j++) {
                ItemStack source = container.getItem(j);
                if (canMerge(target, source)) {
                    int levelA = getLevel(target);
                    int levelB = getLevel(source);
                    int newLevel = Math.min(99, levelA == levelB ? levelA + 1 : Math.max(levelA, levelB));
                    setLevel(target, newLevel);
                    source.shrink(1);
                    if (source.isEmpty()) {
                        container.setItem(j, ItemStack.EMPTY);
                    }
                    container.setChanged();
                    merged = true;

                    if (player != null && level != null && !level.isClientSide()) {
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.55f, 1.2f);
                    }

                    if (getLevel(target) >= 99) {
                        break;
                    }
                }
            }
        }
        return merged;
    }

    @SubscribeEvent
    public static void onItemCrafted(net.neoforged.neoforge.event.entity.player.PlayerEvent.ItemCraftedEvent event) {
        ItemStack stack = event.getCrafting();
        if (isModEquipment(stack) && getLevel(stack) > 1) {
            Player player = event.getEntity();
            if (player != null && !player.level().isClientSide()) {
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.6f, 1.2f);
            }
        }
    }
}
