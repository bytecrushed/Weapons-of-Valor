package net.yonchi.refm.world.capabilities.item;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import yesman.epicfight.world.capabilities.item.WeaponCategory;
import yesman.epicfight.world.capabilities.item.CapabilityItem.Builder;
import yesman.epicfight.world.capabilities.item.CapabilityItem.WeaponCategories;

public class WeaponCategoryMapper {
   private static final Map<RapierWeaponCategories, WeaponCategory> categoryMap = new HashMap<>();

   public static Builder apply(Item item, RapierWeaponCategories category) {
      WeaponCategory mappedCategory = categoryMap.getOrDefault(category, category);

      try {
         Method applyMethod = mappedCategory.getClass().getMethod("apply", Item.class);
         return (Builder)applyMethod.invoke(mappedCategory, item);
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   static {
      categoryMap.put(RapierWeaponCategories.RAPIER, WeaponCategories.SWORD);
      categoryMap.put(RapierWeaponCategories.ENDER_RAPIER, WeaponCategories.SWORD);
      categoryMap.put(RapierWeaponCategories.OCEAN_RAPIER, WeaponCategories.SWORD);
      categoryMap.put(RapierWeaponCategories.WITHER_RAPIER, WeaponCategories.SWORD);
      categoryMap.put(RapierWeaponCategories.AMETHYST_RAPIER, WeaponCategories.SWORD);
   }
}
