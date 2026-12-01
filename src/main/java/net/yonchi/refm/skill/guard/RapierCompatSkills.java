package net.yonchi.refm.skill.guard;


import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.fml.ModList;
import net.yonchi.refm.gameasset.RapierAnimations;
import net.yonchi.refm.world.capabilities.item.RapierWeaponCategories;
import yesman.epicfight.api.client.event.types.registry.RegisterWeaponCategoryIconEvent;
import yesman.epicfight.api.event.types.registry.SkillBuilderModificationEvent;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.main.EpicFightSharedConstants;
import yesman.epicfight.registry.entries.EpicFightSkills;
import yesman.epicfight.skill.passive.EmergencyEscapeSkill.Builder;
import yesman.epicfight.world.capabilities.item.WeaponCategory;

public class RapierCompatSkills {
   public static void onEmergencyEscapeSkillCreation(SkillBuilderModificationEvent event) {
      if (event.getRegistryName().equals(EpicFightSkills.EMERGENCY_ESCAPE.getId()) && event.getSkillBuilder() instanceof Builder builder) {
         builder.addAvailableWeaponCategory(new WeaponCategory[]{RapierWeaponCategories.RAPIER})
            .addAvailableWeaponCategory(new WeaponCategory[]{RapierWeaponCategories.ENDER_RAPIER})
            .addAvailableWeaponCategory(new WeaponCategory[]{RapierWeaponCategories.OCEAN_RAPIER})
            .addAvailableWeaponCategory(new WeaponCategory[]{RapierWeaponCategories.WITHER_RAPIER});
         System.out.println("[RapierCompatSkills] Emergency escape has been implemented");
         if (EpicFightSharedConstants.isPhysicalClient() && ModList.get().isLoaded("irons_spellbooks")) {
            builder.addAvailableWeaponCategory(new WeaponCategory[]{RapierWeaponCategories.AMETHYST_RAPIER});
            System.out.println("[RapierCompatSkills] Amethyst EmergencyEscape has been implemented");
         }
      }
   }

   public static void onSwordMasterSkillCreation(SkillBuilderModificationEvent event) {
      if (event.getRegistryName().equals(EpicFightSkills.SWORD_MASTER.getId())
         && event.getSkillBuilder() instanceof yesman.epicfight.skill.passive.SwordmasterSkill.Builder builder) {
         builder.addAvailableWeaponCategory(new WeaponCategory[]{RapierWeaponCategories.RAPIER})
            .addAvailableWeaponCategory(new WeaponCategory[]{RapierWeaponCategories.ENDER_RAPIER})
            .addAvailableWeaponCategory(new WeaponCategory[]{RapierWeaponCategories.OCEAN_RAPIER})
            .addAvailableWeaponCategory(new WeaponCategory[]{RapierWeaponCategories.WITHER_RAPIER});
         System.out.println("[RapierCompatSkills] SwordMaster has been implemented");
         if (EpicFightSharedConstants.isPhysicalClient() && ModList.get().isLoaded("irons_spellbooks")) {
            builder.addAvailableWeaponCategory(new WeaponCategory[]{RapierWeaponCategories.AMETHYST_RAPIER});
            System.out.println("[RapierCompatSkills] Amethyst SwordMaster has been implemented");
         }
      }
   }

   public static void onEFNParrySkillCreation(SkillBuilderModificationEvent event) {
      if (event.getRegistryName().equals(ResourceLocation.fromNamespaceAndPath("efn", "efn_parry"))) {
         yesman.epicfight.skill.guard.GuardSkill.Builder builder = (yesman.epicfight.skill.guard.GuardSkill.Builder)event.getSkillBuilder();
         builder.addGuardMotion(RapierWeaponCategories.RAPIER, (item, player) -> RapierAnimations.RAPIER_GUARD_HIT)
            .addGuardMotion(RapierWeaponCategories.ENDER_RAPIER, (item, player) -> RapierAnimations.RAPIER_GUARD_HIT)
            .addGuardMotion(RapierWeaponCategories.OCEAN_RAPIER, (item, player) -> RapierAnimations.RAPIER_GUARD_HIT)
            .addGuardMotion(RapierWeaponCategories.WITHER_RAPIER, (item, player) -> RapierAnimations.RAPIER_GUARD_HIT)
            .addGuardBreakMotion(RapierWeaponCategories.RAPIER, (item, player) -> Animations.BIPED_COMMON_NEUTRALIZED)
            .addGuardBreakMotion(RapierWeaponCategories.ENDER_RAPIER, (item, player) -> Animations.BIPED_COMMON_NEUTRALIZED)
            .addGuardBreakMotion(RapierWeaponCategories.OCEAN_RAPIER, (item, player) -> Animations.BIPED_COMMON_NEUTRALIZED)
            .addGuardBreakMotion(RapierWeaponCategories.WITHER_RAPIER, (item, player) -> Animations.BIPED_COMMON_NEUTRALIZED)
            .addAdvancedGuardMotion(
               RapierWeaponCategories.RAPIER, (item, player) -> List.of(RapierAnimations.RAPIER_GUARD_DEFLECT1, RapierAnimations.RAPIER_GUARD_DEFLECT2)
            )
            .addAdvancedGuardMotion(
               RapierWeaponCategories.ENDER_RAPIER, (item, player) -> List.of(RapierAnimations.RAPIER_GUARD_DEFLECT1, RapierAnimations.RAPIER_GUARD_DEFLECT2)
            )
            .addAdvancedGuardMotion(
               RapierWeaponCategories.OCEAN_RAPIER, (item, player) -> List.of(RapierAnimations.RAPIER_GUARD_DEFLECT1, RapierAnimations.RAPIER_GUARD_DEFLECT2)
            )
            .addAdvancedGuardMotion(
               RapierWeaponCategories.WITHER_RAPIER, (item, player) -> List.of(RapierAnimations.RAPIER_GUARD_DEFLECT1, RapierAnimations.RAPIER_GUARD_DEFLECT2)
            );
         System.out.println("[RapierCompatSkills] Enhanced Parry animations has been implemented");
         if (EpicFightSharedConstants.isPhysicalClient() && ModList.get().isLoaded("irons_spellbooks")) {
            builder.addGuardMotion(RapierWeaponCategories.AMETHYST_RAPIER, (item, player) -> RapierAnimations.RAPIER_GUARD_HIT)
               .addGuardBreakMotion(RapierWeaponCategories.AMETHYST_RAPIER, (item, player) -> Animations.BIPED_COMMON_NEUTRALIZED)
               .addAdvancedGuardMotion(
                  RapierWeaponCategories.AMETHYST_RAPIER,
                  (item, player) -> List.of(RapierAnimations.RAPIER_GUARD_DEFLECT1, RapierAnimations.RAPIER_GUARD_DEFLECT2)
               );
            System.out.println("[RapierCompatSkills] Amethyst Enhanced Parry animations has been implemented");
         }
      }
   }

   public static void onWeaponCategoryIconCreation(RegisterWeaponCategoryIconEvent icon) {
      var rapierHolder = com.bycrushed.weaponsofvalor.item.ModItems.get("rapier");
      ItemStack rapierStack = rapierHolder != null ? new ItemStack(rapierHolder.get()) : new ItemStack(net.minecraft.world.item.Items.IRON_SWORD);
      icon.registerCategory(RapierWeaponCategories.THRUSTING_SWORD, rapierStack);
      icon.registerCategory(RapierWeaponCategories.RAPIER, rapierStack);
      icon.registerCategory(RapierWeaponCategories.ENDER_RAPIER, rapierStack);
      icon.registerCategory(RapierWeaponCategories.OCEAN_RAPIER, rapierStack);
      icon.registerCategory(RapierWeaponCategories.WITHER_RAPIER, rapierStack);
      System.out.println("[RapierCompatSkills] Skill icons has been implemented");
      if (EpicFightSharedConstants.isPhysicalClient() && ModList.get().isLoaded("irons_spellbooks")) {
         var amethystItem = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "amethyst_rapier"));
         if (amethystItem != null && amethystItem != net.minecraft.world.item.Items.AIR) {
            icon.registerCategory(RapierWeaponCategories.AMETHYST_RAPIER, new ItemStack(amethystItem));
            System.out.println("[RapierCompatSkills] Amethyst Skill icons has been implemented");
         }
      }
   }
}
