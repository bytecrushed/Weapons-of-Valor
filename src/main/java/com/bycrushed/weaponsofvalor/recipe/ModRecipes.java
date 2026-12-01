package com.bycrushed.weaponsofvalor.recipe;

import com.bycrushed.weaponsofvalor.WeaponsofValor;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, WeaponsofValor.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<EquipmentCombiningRecipe>> EQUIPMENT_COMBINING =
            RECIPE_SERIALIZERS.register("crafting_special_equipment_combining", () -> new SimpleCraftingRecipeSerializer<>(EquipmentCombiningRecipe::new));
}
