package com.bycrushed.weaponsofvalor.mixin;

import com.bycrushed.weaponsofvalor.item.ModItemFilter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Mixin(CreativeModeTab.class)
public class CreativeModeTabMixin {

    @Inject(method = "getIconItem", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$changeCombatIcon(CallbackInfoReturnable<ItemStack> cir) {
        CreativeModeTab combatTab = BuiltInRegistries.CREATIVE_MODE_TAB.get(CreativeModeTabs.COMBAT);
        if (combatTab != null && combatTab == (Object) this) {
            cir.setReturnValue(new ItemStack(Items.SHIELD));
        }
    }

    @Inject(method = "getDisplayItems", at = @At("RETURN"), cancellable = true)
    private void weaponsofvalor$filterCombatDisplayItems(CallbackInfoReturnable<Collection<ItemStack>> cir) {
        Collection<ItemStack> items = cir.getReturnValue();
        if (items != null) {
            CreativeModeTab combatTab = BuiltInRegistries.CREATIVE_MODE_TAB.get(CreativeModeTabs.COMBAT);
            boolean isCombatTab = (combatTab != null && combatTab == (Object) this);

            boolean hasDisallowed = false;
            for (ItemStack stack : items) {
                if (ModItemFilter.isDisallowedOrRemoved(stack) || (isCombatTab && ModItemFilter.VANILLA_AXES.contains(stack.getItem()))) {
                    hasDisallowed = true;
                    break;
                }
            }
            if (hasDisallowed) {
                List<ItemStack> filtered = new ArrayList<>();
                for (ItemStack stack : items) {
                    if (!ModItemFilter.isDisallowedOrRemoved(stack) && !(isCombatTab && ModItemFilter.VANILLA_AXES.contains(stack.getItem()))) {
                        filtered.add(stack);
                    }
                }
                cir.setReturnValue(filtered);
            }
        }
    }
}
