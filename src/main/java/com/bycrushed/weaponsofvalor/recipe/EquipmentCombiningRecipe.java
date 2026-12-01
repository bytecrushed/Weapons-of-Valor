package com.bycrushed.weaponsofvalor.recipe;

import com.bycrushed.weaponsofvalor.event.ModLevellingHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class EquipmentCombiningRecipe extends CustomRecipe {

    public EquipmentCombiningRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack first = ItemStack.EMPTY;
        ItemStack second = ItemStack.EMPTY;
        int count = 0;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                count++;
                if (count == 1) {
                    first = stack;
                } else if (count == 2) {
                    second = stack;
                } else {
                    return false;
                }
            }
        }

        if (count != 2) {
            return false;
        }

        if (!ModLevellingHandler.isModEquipment(first) || !ModLevellingHandler.isModEquipment(second)) {
            return false;
        }

        if (first.getItem() != second.getItem()) {
            return false;
        }

        int levelA = ModLevellingHandler.getLevel(first);
        int levelB = ModLevellingHandler.getLevel(second);

        return levelA < 99 || levelB < 99;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack first = ItemStack.EMPTY;
        ItemStack second = ItemStack.EMPTY;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                if (first.isEmpty()) {
                    first = stack;
                } else if (second.isEmpty()) {
                    second = stack;
                }
            }
        }

        if (first.isEmpty() || second.isEmpty()) {
            return ItemStack.EMPTY;
        }

        int levelA = ModLevellingHandler.getLevel(first);
        int levelB = ModLevellingHandler.getLevel(second);
        ItemStack higher = (levelA >= levelB) ? first : second;
        ItemStack result = higher.copy();
        result.setCount(1);
        int newLevel = Math.min(99, levelA == levelB ? levelA + 1 : Math.max(levelA, levelB));
        ModLevellingHandler.setLevel(result, newLevel);

        int maxDmg = result.getMaxDamage();
        if (maxDmg > 0) {
            int remA = first.getMaxDamage() - first.getDamageValue();
            int remB = second.getMaxDamage() - second.getDamageValue();
            int bonusRepair = (int) (maxDmg * 0.05);
            int newRem = Math.min(maxDmg, remA + remB + bonusRepair);
            result.setDamageValue(Math.max(0, maxDmg - newRem));
        }

        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.EQUIPMENT_COMBINING.get();
    }
}
