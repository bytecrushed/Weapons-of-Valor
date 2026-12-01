package com.bycrushed.weaponsofvalor.item;

import com.bycrushed.weaponsofvalor.WeaponsofValor;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WeaponsofValor.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> WEAPONS_TAB =
            CREATIVE_MODE_TABS.register("weapons_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.weaponsofvalor.weapons"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> {
                        var holder = ModItems.get("greatsword");
                        return holder != null ? holder.get().getDefaultInstance() : net.minecraft.world.item.ItemStack.EMPTY;
                    })
                    .displayItems((parameters, output) -> {
                        for (WeaponDefinition def : WeaponDefinition.ROSTER) {
                            var itemHolder = ModItems.get(def.id());
                            if (itemHolder != null) {
                                output.accept(itemHolder.get());
                            }
                        }
                    })
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ARMOR_TAB =
            CREATIVE_MODE_TABS.register("armor_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.weaponsofvalor.armor"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> {
                        var chest = ModItems.getArmor("cultist_warrior_chestplate");
                        return chest != null ? chest.get().getDefaultInstance() : net.minecraft.world.item.ItemStack.EMPTY;
                    })
                    .displayItems((parameters, output) -> {
                        for (ModArmorDefinition def : ModArmorDefinition.ROSTER) {
                            for (ArmorItem.Type type : ModArmorItem.ARMOR_TYPES) {
                                var holder = ModItems.getArmor(def.id(), type);
                                if (holder != null) {
                                    output.accept(holder.get());
                                }
                            }
                        }
                    })
                    .build());

    private static final Map<WeaponClass, DeferredHolder<CreativeModeTab, CreativeModeTab>> CLASS_TABS_MAP = new LinkedHashMap<>();

    static {
        for (WeaponClass wc : WeaponClass.values()) {
            CLASS_TABS_MAP.put(wc, WEAPONS_TAB);
        }
    }

    public static final Map<WeaponClass, DeferredHolder<CreativeModeTab, CreativeModeTab>> CLASS_TABS =
            Collections.unmodifiableMap(CLASS_TABS_MAP);

    public static DeferredHolder<CreativeModeTab, CreativeModeTab> getTab(WeaponClass weaponClass) {
        return WEAPONS_TAB;
    }
}
