package net.yonchi.refm;

import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources.PathResourcesSupplier;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.Pack.ResourcesSupplier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.yonchi.refm.gameasset.RapierAnimations;
import net.yonchi.refm.registry.RapierModRegistries;
import net.yonchi.refm.skill.guard.RapierCompatSkills;
import net.yonchi.refm.world.capabilities.item.RapierWeaponCategories;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import yesman.epicfight.api.event.EpicFightEventHooks.Registry;
import yesman.epicfight.main.EpicFightSharedConstants;
import yesman.epicfight.world.capabilities.item.WeaponCategory;

public class RapierForEpicfight {
   public static final String MOD_ID = "weaponsofvalor";
   public static final Logger LOGGER = LogManager.getLogger("weaponsofvalor");

   public static ResourceLocation identifier(String name) {
      return ResourceLocation.fromNamespaceAndPath("weaponsofvalor", name);
   }

   public static void init(IEventBus bus) {
      WeaponCategory.ENUM_MANAGER.registerEnumCls("weaponsofvalor", RapierWeaponCategories.class);
      RapierModRegistries.REGISTRIES.forEach(value -> value.register(bus));
      bus.addListener(RapierAnimations::registerAnimations);
      Registry.MODIFY_SKILL_BUILDER.registerEvent(RapierCompatSkills::onEmergencyEscapeSkillCreation, 1);
      Registry.MODIFY_SKILL_BUILDER.registerEvent(RapierCompatSkills::onSwordMasterSkillCreation, 1);
      if (EpicFightSharedConstants.isPhysicalClient() && ModList.get().isLoaded("efn")) {
         Registry.MODIFY_SKILL_BUILDER.registerEvent(RapierCompatSkills::onEFNParrySkillCreation, 2);
      }

      yesman.epicfight.api.client.event.EpicFightClientEventHooks.Registry.WEAPON_CATEGORY_ICON
         .registerEvent(RapierCompatSkills::onWeaponCategoryIconCreation, 1);
   }
}
