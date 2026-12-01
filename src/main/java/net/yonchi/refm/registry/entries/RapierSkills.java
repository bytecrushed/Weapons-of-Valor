package net.yonchi.refm.registry.entries;

import java.util.Set;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.yonchi.refm.skill.weaponinnate.DeadlyBackflipSkill;
import net.yonchi.refm.skill.weaponinnate.DeadlyBackflipSkill_Amethyst;
import net.yonchi.refm.skill.weaponinnate.DeadlyBackflipSkill_Ender;
import net.yonchi.refm.skill.weaponinnate.DeadlyBackflipSkill_Ocean;
import net.yonchi.refm.skill.weaponinnate.DeadlyBackflipSkill_Wither;
import net.yonchi.refm.skill.weaponpassive.EnderRapierPassive;
import net.yonchi.refm.skill.weaponpassive.OceanRapierPassive;
import net.yonchi.refm.skill.weaponpassive.WitherRapierPassive;
import yesman.epicfight.api.animation.property.AnimationProperty.AttackPhaseProperty;
import yesman.epicfight.api.utils.math.ValueModifier;
import yesman.epicfight.registry.EpicFightRegistries.Keys;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillCategories;
import yesman.epicfight.skill.Skill.ActivateType;
import yesman.epicfight.skill.weaponinnate.WeaponInnateSkill;
import yesman.epicfight.skill.weaponinnate.WeaponInnateSkill.Builder;
import yesman.epicfight.world.damagesource.EpicFightDamageTypeTags;
import yesman.epicfight.world.damagesource.ExtraDamageInstance;
import yesman.epicfight.world.damagesource.StunType;

public final class RapierSkills {
   public static final DeferredRegister<Skill> REGISTRY = DeferredRegister.create(Keys.SKILL, "weaponsofvalor");
   public static final DeferredHolder<Skill, DeadlyBackflipSkill> DEADLYBACKFLIP = REGISTRY.register(
      "deadlybackflip",
      key -> (DeadlyBackflipSkill)((Builder)WeaponInnateSkill.createWeaponInnateBuilder(DeadlyBackflipSkill::new).setCategory(SkillCategories.WEAPON_INNATE))
            .newProperty()
            .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.setter(1.0F))
            .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(6.0F))
            .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.setter(1.0F))
            .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
            .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(100.0F))
            .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE, EpicFightDamageTypeTags.GUARD_PUNCTURE))
            .newProperty()
            .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
            .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.adder(12.0F))
            .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
            .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(8.0F))
            .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT.create(new float[0])))
            .addProperty(
               AttackPhaseProperty.SOURCE_TAG,
               Set.of(EpicFightDamageTypeTags.WEAPON_INNATE, EpicFightDamageTypeTags.GUARD_PUNCTURE, EpicFightDamageTypeTags.FINISHER)
            )
            .build(key)
   );
   public static final DeferredHolder<Skill, DeadlyBackflipSkill_Ender> DEADLYBACKFLIP_ENDER = REGISTRY.register(
      "deadlybackflip_ender",
      key -> (DeadlyBackflipSkill_Ender)((Builder)WeaponInnateSkill.createWeaponInnateBuilder(DeadlyBackflipSkill_Ender::new)
               .setCategory(SkillCategories.WEAPON_INNATE))
            .newProperty()
            .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.setter(1.0F))
            .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(6.0F))
            .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.setter(1.0F))
            .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
            .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(100.0F))
            .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE, EpicFightDamageTypeTags.GUARD_PUNCTURE))
            .newProperty()
            .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(4.0F))
            .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.adder(-3.0F))
            .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE, EpicFightDamageTypeTags.FINISHER))
            .newProperty()
            .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
            .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.adder(1.0F))
            .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
            .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(32.0F))
            .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT.create(new float[0])))
            .addProperty(
               AttackPhaseProperty.SOURCE_TAG,
               Set.of(EpicFightDamageTypeTags.WEAPON_INNATE, EpicFightDamageTypeTags.BYPASS_DODGE, EpicFightDamageTypeTags.FINISHER)
            )
            .build(key)
   );
   public static final DeferredHolder<Skill, DeadlyBackflipSkill_Ocean> DEADLYBACKFLIP_OCEAN = REGISTRY.register(
      "deadlybackflip_ocean",
      key -> (DeadlyBackflipSkill_Ocean)((Builder)WeaponInnateSkill.createWeaponInnateBuilder(DeadlyBackflipSkill_Ocean::new)
               .setCategory(SkillCategories.WEAPON_INNATE))
            .newProperty()
            .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.setter(1.0F))
            .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(6.0F))
            .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.setter(1.0F))
            .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
            .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(100.0F))
            .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE, EpicFightDamageTypeTags.GUARD_PUNCTURE))
            .newProperty()
            .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
            .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.adder(12.0F))
            .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
            .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(42.0F))
            .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT.create(new float[0])))
            .addProperty(
               AttackPhaseProperty.SOURCE_TAG,
               Set.of(EpicFightDamageTypeTags.WEAPON_INNATE, EpicFightDamageTypeTags.GUARD_PUNCTURE, EpicFightDamageTypeTags.FINISHER)
            )
            .build(key)
   );
   public static final DeferredHolder<Skill, DeadlyBackflipSkill_Wither> DEADLYBACKFLIP_WITHER = REGISTRY.register(
      "deadlybackflip_wither",
      key -> (DeadlyBackflipSkill_Wither)((Builder)WeaponInnateSkill.createWeaponInnateBuilder(DeadlyBackflipSkill_Wither::new)
               .setCategory(SkillCategories.WEAPON_INNATE))
            .newProperty()
            .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.setter(1.0F))
            .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(6.0F))
            .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.setter(1.0F))
            .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
            .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(100.0F))
            .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE, EpicFightDamageTypeTags.GUARD_PUNCTURE))
            .newProperty()
            .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
            .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.adder(-6.0F))
            .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.SHORT)
            .addProperty(
               AttackPhaseProperty.SOURCE_TAG,
               Set.of(EpicFightDamageTypeTags.WEAPON_INNATE, EpicFightDamageTypeTags.BYPASS_DODGE, EpicFightDamageTypeTags.FINISHER)
            )
            .newProperty()
            .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
            .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.adder(0.0F))
            .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(36.0F))
            .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
            .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT.create(new float[0])))
            .addProperty(
               AttackPhaseProperty.SOURCE_TAG,
               Set.of(EpicFightDamageTypeTags.WEAPON_INNATE, EpicFightDamageTypeTags.BYPASS_DODGE, EpicFightDamageTypeTags.FINISHER)
            )
            .build(key)
   );
   public static final DeferredHolder<Skill, DeadlyBackflipSkill_Amethyst> DEADLYBACKFLIP_AMETHYST = REGISTRY.register(
      "deadlybackflip_amethyst",
      key -> (DeadlyBackflipSkill_Amethyst)((Builder)WeaponInnateSkill.createWeaponInnateBuilder(DeadlyBackflipSkill_Amethyst::new)
               .setCategory(SkillCategories.WEAPON_INNATE))
            .newProperty()
            .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.setter(1.0F))
            .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(6.0F))
            .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.setter(1.0F))
            .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
            .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(100.0F))
            .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE, EpicFightDamageTypeTags.GUARD_PUNCTURE))
            .newProperty()
            .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
            .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.adder(12.0F))
            .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NEUTRALIZE)
            .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(32.0F))
            .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT.create(new float[0])))
            .addProperty(
               AttackPhaseProperty.SOURCE_TAG,
               Set.of(EpicFightDamageTypeTags.WEAPON_INNATE, EpicFightDamageTypeTags.GUARD_PUNCTURE, EpicFightDamageTypeTags.FINISHER)
            )
            .build(key)
   );
   public static final DeferredHolder<Skill, EnderRapierPassive> ENDER_PASSIVE = REGISTRY.register(
      "ender_passive",
      key -> (EnderRapierPassive)EnderRapierPassive.createBuilder(EnderRapierPassive::new)
            .setCategory(SkillCategories.WEAPON_PASSIVE)
            .setActivateType(ActivateType.TOGGLE)
            .build(key)
   );
   public static final DeferredHolder<Skill, OceanRapierPassive> OCEAN_PASSIVE = REGISTRY.register(
      "ocean_passive",
      key -> (OceanRapierPassive)OceanRapierPassive.createBuilder(OceanRapierPassive::new)
            .setCategory(SkillCategories.WEAPON_PASSIVE)
            .setActivateType(ActivateType.DURATION_INFINITE)
            .build(key)
   );
   public static final DeferredHolder<Skill, WitherRapierPassive> WITHER_PASSIVE = REGISTRY.register(
      "wither_passive",
      key -> (WitherRapierPassive)WitherRapierPassive.createBuilder(WitherRapierPassive::new)
            .setCategory(SkillCategories.WEAPON_PASSIVE)
            .setActivateType(ActivateType.ONE_SHOT)
            .build(key)
   );

   private RapierSkills() {
   }
}
