package com.bycrushed.weaponsofvalor.loot;

import com.bycrushed.weaponsofvalor.WeaponsofValor;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, WeaponsofValor.MODID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<ModRemoveItemsLootModifier>> REMOVE_VANILLA_EQUIPMENT =
            LOOT_MODIFIER_SERIALIZERS.register("remove_vanilla_equipment", ModRemoveItemsLootModifier.CODEC::get);
}
