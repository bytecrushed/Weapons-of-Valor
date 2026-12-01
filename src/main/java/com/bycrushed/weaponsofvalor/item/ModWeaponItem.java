package com.bycrushed.weaponsofvalor.item;

import com.bycrushed.weaponsofvalor.WeaponsofValor;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import yesman.epicfight.world.item.WeaponItem;

import java.util.List;

public class ModWeaponItem extends WeaponItem {
    private final WeaponDefinition definition;

    public ModWeaponItem(WeaponDefinition definition) {
        super(createProperties(definition));
        this.definition = definition;
    }

    private static Item.Properties createProperties(WeaponDefinition definition) {
        Item.Properties properties = new Item.Properties().stacksTo(1);

        // Base attack damage modifier (player base is 1.0, so bonus is damage - 1.0)
        double attackDamageBonus = Math.max(0.0, definition.damage() - 1.0);
        // Base attack speed modifier (player base is 4.0, so speed modifier is speed - 4.0)
        double attackSpeedBonus = definition.speed() - 4.0;

        ItemAttributeModifiers.Builder modifiers = ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(
                                BASE_ATTACK_DAMAGE_ID,
                                attackDamageBonus,
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(
                                BASE_ATTACK_SPEED_ID,
                                attackSpeedBonus,
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND
                );

        if (definition.knockback() > 0.0) {
            modifiers.add(
                    Attributes.ATTACK_KNOCKBACK,
                    new AttributeModifier(
                            ResourceLocation.fromNamespaceAndPath(WeaponsofValor.MODID, "weapon_knockback_" + definition.id()),
                            definition.knockback(),
                            AttributeModifier.Operation.ADD_VALUE
                    ),
                    EquipmentSlotGroup.MAINHAND
            );
        }

        if (Math.abs(definition.healthModifier()) > 0.0001) {
            modifiers.add(
                    Attributes.MAX_HEALTH,
                    new AttributeModifier(
                            ResourceLocation.fromNamespaceAndPath(WeaponsofValor.MODID, "weapon_health_" + definition.id()),
                            definition.healthModifier(),
                            AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    ),
                    EquipmentSlotGroup.MAINHAND
            );
        }

        return properties.attributes(modifiers.build());
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return 0;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return definition.isSpecial() || super.isFoil(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        return com.bycrushed.weaponsofvalor.event.ModLevellingHandler.formatItemName(stack, super.getName(stack));
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        int levelBonus = com.bycrushed.weaponsofvalor.event.ModLevellingHandler.getBonus(stack);
        double speedBonus = com.bycrushed.weaponsofvalor.event.ModLevellingHandler.getAttackSpeedBonus(stack);

        double attackDamageBonus = Math.max(0.0, definition.damage() + levelBonus - 1.0);
        double attackSpeedBonus = definition.speed() + speedBonus - 4.0;

        ItemAttributeModifiers.Builder modifiers = ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(
                                BASE_ATTACK_DAMAGE_ID,
                                attackDamageBonus,
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(
                                BASE_ATTACK_SPEED_ID,
                                attackSpeedBonus,
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND
                );

        if (definition.knockback() > 0.0) {
            modifiers.add(
                    Attributes.ATTACK_KNOCKBACK,
                    new AttributeModifier(
                            ResourceLocation.fromNamespaceAndPath(WeaponsofValor.MODID, "weapon_knockback_" + definition.id()),
                            definition.knockback(),
                            AttributeModifier.Operation.ADD_VALUE
                    ),
                    EquipmentSlotGroup.MAINHAND
            );
        }

        if (Math.abs(definition.healthModifier()) > 0.0001) {
            modifiers.add(
                    Attributes.MAX_HEALTH,
                    new AttributeModifier(
                            ResourceLocation.fromNamespaceAndPath(WeaponsofValor.MODID, "weapon_health_" + definition.id()),
                            definition.healthModifier(),
                            AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    ),
                    EquipmentSlotGroup.MAINHAND
            );
        }

        return modifiers.build();
    }

    public WeaponDefinition getDefinition() {
        return definition;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, net.minecraft.world.entity.LivingEntity target, net.minecraft.world.entity.LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        applyOnHitEffect(target);
        return result;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, net.minecraft.world.entity.LivingEntity target, net.minecraft.world.entity.LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        applyOnHitEffect(target);
    }

    public void applyOnHitEffect(net.minecraft.world.entity.LivingEntity target) {
        if (target == null || target.level().isClientSide()) {
            return;
        }

        // Spawn multi-layered on-hit splash particles for special weapons
        com.bycrushed.weaponsofvalor.client.particle.ModWeaponParticleHandler.spawnOnHitSplash(target, definition);

        switch (definition.onHitEffect()) {
            case INFERNAL -> target.igniteForSeconds(5.0f);
            case GLACIAL -> {
                target.setTicksFrozen(target.getTicksRequiredToFreeze() + 140);
                target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
            }
            case VENOMOUS -> target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 120, 1));
            default -> {}
        }
    }


    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public int getEnchantmentValue() {
        return 0;
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return 0;
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) {
        return false;
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) {
        return false;
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return false;
    }
}
