package net.yonchi.refm.world.capabilities.item;

import com.google.common.collect.ImmutableList;
import java.util.List;
import yesman.epicfight.world.capabilities.item.WeaponCategory;
import yesman.epicfight.world.capabilities.item.CapabilityItem.WeaponCategories;

public enum RapierWeaponCategories implements WeaponCategory {
   THRUSTING_SWORD(WeaponCategories.LONGSWORD),
   RAPIER(THRUSTING_SWORD),
   ENDER_RAPIER(RAPIER),
   WITHER_RAPIER(RAPIER),
   OCEAN_RAPIER(RAPIER),
   AMETHYST_RAPIER(RAPIER);

   final List<WeaponCategory> parents;
   final int id = WeaponCategory.ENUM_MANAGER.assign(this);

   private RapierWeaponCategories() {
      this.parents = ImmutableList.of();
   }

   private RapierWeaponCategories(WeaponCategory... parents) {
      this.parents = ImmutableList.copyOf(parents);
   }

   public List<WeaponCategory> getParents() {
      return this.parents;
   }

   public int universalOrdinal() {
      return this.id;
   }
}
