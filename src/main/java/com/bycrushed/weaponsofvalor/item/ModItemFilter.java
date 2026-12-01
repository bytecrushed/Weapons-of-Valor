package com.bycrushed.weaponsofvalor.item;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import yesman.epicfight.registry.entries.EpicFightItems;

import java.util.Set;

public class ModItemFilter {
    public static final Set<Item> VANILLA_ARMOR = Set.of(
            Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS,
            Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS,
            Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS,
            Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS,
            Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS,
            Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS,
            Items.TURTLE_HELMET, Items.WOLF_ARMOR
    );

    public static final Set<Item> VANILLA_SWORDS = Set.of(
            Items.WOODEN_SWORD,
            Items.STONE_SWORD,
            Items.IRON_SWORD,
            Items.GOLDEN_SWORD,
            Items.DIAMOND_SWORD,
            Items.NETHERITE_SWORD
    );

    public static final Set<Item> VANILLA_AXES = Set.of(
            Items.WOODEN_AXE,
            Items.STONE_AXE,
            Items.IRON_AXE,
            Items.GOLDEN_AXE,
            Items.DIAMOND_AXE,
            Items.NETHERITE_AXE
    );

    public static final Set<Item> REMOVED_RANGED = Set.of(
            Items.BOW,
            Items.CROSSBOW,
            Items.SPECTRAL_ARROW,
            Items.TIPPED_ARROW
    );

    public static final Set<ResourceKey<Enchantment>> DISALLOWED_ENCHANTMENTS = Set.of(
            // Armor
            Enchantments.PROTECTION,
            Enchantments.FIRE_PROTECTION,
            Enchantments.FEATHER_FALLING,
            Enchantments.BLAST_PROTECTION,
            Enchantments.PROJECTILE_PROTECTION,
            Enchantments.RESPIRATION,
            Enchantments.AQUA_AFFINITY,
            Enchantments.THORNS,
            Enchantments.DEPTH_STRIDER,
            Enchantments.FROST_WALKER,
            Enchantments.BINDING_CURSE,
            Enchantments.SOUL_SPEED,
            Enchantments.SWIFT_SNEAK,

            // Weapon (melee & ranged)
            Enchantments.SHARPNESS,
            Enchantments.SMITE,
            Enchantments.BANE_OF_ARTHROPODS,
            Enchantments.KNOCKBACK,
            Enchantments.FIRE_ASPECT,
            Enchantments.LOOTING,
            Enchantments.SWEEPING_EDGE,
            Enchantments.POWER,
            Enchantments.PUNCH,
            Enchantments.FLAME,
            Enchantments.INFINITY,
            Enchantments.LOYALTY,
            Enchantments.IMPALING,
            Enchantments.RIPTIDE,
            Enchantments.CHANNELING,
            Enchantments.MULTISHOT,
            Enchantments.QUICK_CHARGE,
            Enchantments.PIERCING,
            Enchantments.DENSITY,
            Enchantments.BREACH,
            Enchantments.WIND_BURST
    );

    public static boolean isRemovedEquipment(Item item) {
        return VANILLA_ARMOR.contains(item) || VANILLA_SWORDS.contains(item) || REMOVED_RANGED.contains(item);
    }

    public static boolean isRemovedEquipment(ItemStack stack) {
        return !stack.isEmpty() && isRemovedEquipment(stack.getItem());
    }

    public static boolean isDisallowedEnchantedBook(ItemStack stack) {
        if (!stack.is(Items.ENCHANTED_BOOK)) {
            return false;
        }

        ItemEnchantments stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
        if (stored == null || stored.isEmpty()) {
            return false;
        }

        for (Holder<Enchantment> holder : stored.keySet()) {
            ResourceKey<Enchantment> key = holder.unwrapKey().orElse(null);
            if (key != null && DISALLOWED_ENCHANTMENTS.contains(key)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isEpicFightItem(Item item) {
        if (item == null) {
            return false;
        }
        net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
        return id != null && id.getNamespace().equals("epicfight");
    }

    public static boolean isEpicFightItem(ItemStack stack) {
        return !stack.isEmpty() && isEpicFightItem(stack.getItem());
    }

    public static boolean isEpicFightSkillBook(ItemStack stack) {
        return !stack.isEmpty() && stack.is(EpicFightItems.SKILLBOOK.get());
    }

    public static boolean isDisallowedOrRemoved(Item item) {
        if (item == null) {
            return false;
        }
        return isRemovedEquipment(item) || isEpicFightItem(item);
    }

    public static boolean isDisallowedOrRemoved(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return isDisallowedOrRemoved(stack.getItem()) || isDisallowedEnchantedBook(stack);
    }
}
