package com.bycrushed.weaponsofvalor.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.provider.CommonItemCapabilityProvider;

@Mixin(value = CommonItemCapabilityProvider.class, remap = false)
public class CommonItemCapabilityProviderMixin {

    @Inject(method = "getCapability(Lnet/minecraft/world/item/ItemStack;Ljava/lang/Void;)Lyesman/epicfight/world/capabilities/item/CapabilityItem;", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$noShieldCapability(ItemStack stack, Void context, CallbackInfoReturnable<CapabilityItem> cir) {
        if (stack != null && stack.getItem() instanceof ShieldItem) {
            cir.setReturnValue(null);
        }
    }
}
