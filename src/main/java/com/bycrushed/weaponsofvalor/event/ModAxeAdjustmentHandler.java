package com.bycrushed.weaponsofvalor.event;

import com.bycrushed.weaponsofvalor.item.ModItemFilter;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
public class ModAxeAdjustmentHandler {

    /**
     * Lowers vanilla axes' attack damage to match utility tool levels.
     */
    @SubscribeEvent
    public static void onItemAttributeModifier(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        Item item = stack.getItem();

        if (!ModItemFilter.VANILLA_AXES.contains(item)) {
            return;
        }

        double bonusDamage;
        if (item == Items.WOODEN_AXE || item == Items.GOLDEN_AXE) {
            bonusDamage = 2.0; // Total 3.0 (was 7.0)
        } else if (item == Items.STONE_AXE) {
            bonusDamage = 3.0; // Total 4.0 (was 9.0)
        } else if (item == Items.IRON_AXE) {
            bonusDamage = 4.0; // Total 5.0 (was 9.0)
        } else if (item == Items.DIAMOND_AXE) {
            bonusDamage = 5.0; // Total 6.0 (was 9.0)
        } else if (item == Items.NETHERITE_AXE) {
            bonusDamage = 6.0; // Total 7.0 (was 10.0)
        } else {
            return;
        }

        event.replaceModifier(
                Attributes.ATTACK_DAMAGE,
                new AttributeModifier(
                        Item.BASE_ATTACK_DAMAGE_ID,
                        bonusDamage,
                        AttributeModifier.Operation.ADD_VALUE
                ),
                EquipmentSlotGroup.MAINHAND
        );
    }
}
