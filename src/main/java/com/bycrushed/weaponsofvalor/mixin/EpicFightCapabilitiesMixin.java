package com.bycrushed.weaponsofvalor.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.item.CapabilityItem;

import java.util.Optional;

@Mixin(value = EpicFightCapabilities.class, remap = false)
public class EpicFightCapabilitiesMixin {

    @Inject(method = "getItemCapability", at = @At("HEAD"), cancellable = true)
    private static void weaponsofvalor$noShieldItemCapability(ItemStack stack, CallbackInfoReturnable<Optional<CapabilityItem>> cir) {
        if (stack != null && stack.getItem() instanceof ShieldItem) {
            cir.setReturnValue(Optional.empty());
        }
    }

    @Inject(method = "getItemStackCapability", at = @At("HEAD"), cancellable = true)
    private static void weaponsofvalor$noShieldItemStackCapability(ItemStack stack, CallbackInfoReturnable<CapabilityItem> cir) {
        if (stack != null && stack.getItem() instanceof ShieldItem) {
            cir.setReturnValue(CapabilityItem.EMPTY);
        }
    }
}
