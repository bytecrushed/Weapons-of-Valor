package com.bycrushed.weaponsofvalor.item;

import com.bycrushed.weaponsofvalor.WeaponsofValor;
import net.minecraft.world.item.ArmorItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(WeaponsofValor.MODID);

    private static final Map<String, DeferredItem<ModWeaponItem>> WEAPONS_MAP = new LinkedHashMap<>();
    private static final Map<String, DeferredItem<ModArmorItem>> ARMORS_MAP = new LinkedHashMap<>();

    static {
        for (WeaponDefinition def : WeaponDefinition.ROSTER) {
            DeferredItem<ModWeaponItem> item = ITEMS.register(def.id(), () -> new ModWeaponItem(def));
            WEAPONS_MAP.put(def.id(), item);
        }

        for (ModArmorDefinition def : ModArmorDefinition.ROSTER) {
            for (ArmorItem.Type type : ModArmorItem.ARMOR_TYPES) {
                String itemId = def.id() + "_" + type.getName();
                DeferredItem<ModArmorItem> item = ITEMS.register(itemId, () -> new ModArmorItem(def, type));
                ARMORS_MAP.put(itemId, item);
            }
        }
    }

    public static final Map<String, DeferredItem<ModWeaponItem>> WEAPONS = Collections.unmodifiableMap(WEAPONS_MAP);
    public static final Map<String, DeferredItem<ModArmorItem>> ARMORS = Collections.unmodifiableMap(ARMORS_MAP);

    public static DeferredItem<ModWeaponItem> get(String id) {
        return WEAPONS.get(id);
    }

    public static DeferredItem<ModArmorItem> getArmor(String id) {
        return ARMORS.get(id);
    }

    public static DeferredItem<ModArmorItem> getArmor(String setId, ArmorItem.Type type) {
        return ARMORS.get(setId + "_" + type.getName());
    }
}
