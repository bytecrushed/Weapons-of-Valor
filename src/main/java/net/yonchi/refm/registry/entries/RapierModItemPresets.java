package net.yonchi.refm.registry.entries;

import net.yonchi.refm.gameasset.RapierColliderPreset;
import net.yonchi.refm.world.capabilities.item.RapierWeaponCategories;
import yesman.epicfight.api.ex_cap.provider.ProviderConditional;
import yesman.epicfight.registry.deferred.ItemPresetRegister;
import yesman.epicfight.registry.deferred.holders.DeferredWeapon;
import yesman.epicfight.world.capabilities.item.WeaponCapability;
import yesman.epicfight.world.capabilities.item.CapabilityItem.Styles;
import yesman.epicfight.world.capabilities.item.WeaponCapability.Builder;

public final class RapierModItemPresets {
   public static final ItemPresetRegister REGISTRY = ItemPresetRegister.create("weaponsofvalor");
   public static final DeferredWeapon RAPIER = REGISTRY.registerWeapon(
      "rapier_base",
      () -> ((Builder)((Builder)WeaponCapability.builder().category(RapierWeaponCategories.THRUSTING_SWORD))
               .addConditionals(new yesman.epicfight.api.ex_cap.provider.ProviderConditional.Builder[]{ProviderConditional.createDefault(Styles.OCHS, false)})
               .collider(RapierColliderPreset.RAPIER))
            .swingSound(RapierSounds.RAPIER_STAB)
            .hitSound(RapierSounds.RAPIER_HIT)
            .canBePlacedOffhand(true)
            .addMoveset(Styles.OCHS, RapierModMovesets.RAPIER)
   );
   public static final DeferredWeapon WOV_THRUSTING_SWORD = REGISTRY.registerWeapon(
      "thrusting_sword",
      () -> ((Builder)WeaponCapability.builder().parent(RAPIER))
   );
   public static final DeferredWeapon WOV_RAPIER = REGISTRY.registerWeapon(
      "rapier",
      () -> ((Builder)WeaponCapability.builder().parent(RAPIER))
   );
   public static final DeferredWeapon ENDER_RAPIER = REGISTRY.registerWeapon(
      "ender_rapier",
      () -> ((Builder)WeaponCapability.builder().parent(RAPIER))
            .swingSound(RapierSounds.RAPIER_STAB)
            .hitSound(RapierSounds.RAPIER_HIT)
            .addMoveset(Styles.OCHS, RapierModMovesets.ENDER_RAPIER)
   );
   public static final DeferredWeapon OCEAN_RAPIER = REGISTRY.registerWeapon(
      "ocean_rapier",
      () -> ((Builder)WeaponCapability.builder().parent(RAPIER))
            .swingSound(RapierSounds.RAPIER_STAB)
            .hitSound(RapierSounds.RAPIER_HIT)
            .addMoveset(Styles.OCHS, RapierModMovesets.OCEAN_RAPIER)
   );
   public static final DeferredWeapon WITHER_RAPIER = REGISTRY.registerWeapon(
      "wither_rapier",
      () -> ((Builder)WeaponCapability.builder().parent(RAPIER))
            .swingSound(RapierSounds.RAPIER_STAB)
            .hitSound(RapierSounds.RAPIER_HIT)
            .addMoveset(Styles.OCHS, RapierModMovesets.WITHER_RAPIER)
   );
   public static final DeferredWeapon AMETHYST_RAPIER = REGISTRY.registerWeapon(
      "amethyst_rapier",
      () -> ((Builder)WeaponCapability.builder().parent(RAPIER))
            .swingSound(RapierSounds.RAPIER_STAB)
            .hitSound(RapierSounds.RAPIER_HIT)
            .addMoveset(Styles.OCHS, RapierModMovesets.AMETHYST_RAPIER)
   );

   private RapierModItemPresets() {
   }
}
