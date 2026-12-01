package com.bycrushed.weaponsofvalor.item;

import com.bycrushed.weaponsofvalor.WeaponsofValor;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, WeaponsofValor.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ITEM_LEVEL =
            DATA_COMPONENTS.registerComponentType("item_level", builder ->
                    builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
}
