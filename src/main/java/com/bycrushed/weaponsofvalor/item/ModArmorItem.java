package com.bycrushed.weaponsofvalor.item;

import com.bycrushed.weaponsofvalor.WeaponsofValor;
import com.bycrushed.weaponsofvalor.client.model.ModArmorModel;
import com.bycrushed.weaponsofvalor.client.renderer.ModArmorRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

import java.util.List;
import java.util.function.Consumer;

public class ModArmorItem extends ArmorItem implements GeoItem {
    public static final List<ArmorItem.Type> ARMOR_TYPES = List.of(
            ArmorItem.Type.HELMET,
            ArmorItem.Type.CHESTPLATE,
            ArmorItem.Type.LEGGINGS,
            ArmorItem.Type.BOOTS
    );

    private final AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);
    private final ModArmorDefinition definition;
    private final ItemAttributeModifiers customModifiers;
    private final double health;
    private final double speedPenalty;

    public ModArmorItem(ModArmorDefinition definition, ArmorItem.Type type) {
        super(ArmorMaterials.NETHERITE, type, createProperties(definition, type));
        this.definition = definition;
        this.health = definition.getHealth(type);
        this.speedPenalty = definition.getSpeedPenalty(type);
        this.customModifiers = buildModifiers(definition, type, 0);
    }

    private static Item.Properties createProperties(ModArmorDefinition definition, ArmorItem.Type type) {
        return new Item.Properties()
                .stacksTo(1)
                .attributes(buildModifiers(definition, type, 0));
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
    public net.minecraft.network.chat.Component getName(ItemStack stack) {
        return com.bycrushed.weaponsofvalor.event.ModLevellingHandler.formatItemName(stack, super.getName(stack));
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        int bonus = com.bycrushed.weaponsofvalor.event.ModLevellingHandler.getBonus(stack);
        return buildModifiers(definition, getType(), bonus);
    }

    private static ItemAttributeModifiers buildModifiers(ModArmorDefinition definition, ArmorItem.Type type, int bonus) {
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(type.getSlot());
        String slotName = type.getName();
        String idPrefix = definition.id() + "_" + slotName;

        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        double healthVal = definition.getHealth(type) + (bonus * 0.5);
        if (healthVal > 0.0) {
            builder.add(
                    Attributes.MAX_HEALTH,
                    new AttributeModifier(
                            ResourceLocation.fromNamespaceAndPath(WeaponsofValor.MODID, "health_" + idPrefix),
                            healthVal,
                            AttributeModifier.Operation.ADD_VALUE
                    ),
                    slotGroup
            );
        }

        double speedPenalty = definition.getSpeedPenalty(type);
        if (speedPenalty != 0.0) {
            builder.add(
                    Attributes.MOVEMENT_SPEED,
                    new AttributeModifier(
                            ResourceLocation.fromNamespaceAndPath(WeaponsofValor.MODID, "speed_" + idPrefix),
                            speedPenalty,
                            AttributeModifier.Operation.ADD_VALUE
                    ),
                    slotGroup
            );
        }

        return builder.build();
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        return this.customModifiers != null ? this.customModifiers : super.getDefaultAttributeModifiers();
    }

    @Override
    public int getDefense() {
        return 0;
    }

    @Override
    public float getToughness() {
        return 0.0f;
    }

    public double getHealth() {
        return this.health;
    }

    public double getSpeedPenalty() {
        return this.speedPenalty;
    }

    public ModArmorDefinition getDefinition() {
        return this.definition;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GeoArmorRenderer<?> renderer;

            @Override
            public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(@Nullable T livingEntity, ItemStack itemStack, @Nullable EquipmentSlot equipmentSlot, @Nullable HumanoidModel<T> original) {
                if (this.renderer == null) {
                    this.renderer = new ModArmorRenderer<>(new ModArmorModel<>(
                            "geo/" + definition.getGeoPath() + ".geo.json",
                            definition.getTexturePath()
                    ));
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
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
