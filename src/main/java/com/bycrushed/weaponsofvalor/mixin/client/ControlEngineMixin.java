package com.bycrushed.weaponsofvalor.mixin.client;

import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import yesman.epicfight.client.events.engine.ControlEngine;

@Mixin(value = ControlEngine.class, remap = false)
public class ControlEngineMixin {

    @Redirect(method = "maybeGuard", at = @At(value = "INVOKE", target = "Ljava/lang/Class;isAssignableFrom(Ljava/lang/Class;)Z"))
    private boolean weaponsofvalor$noShieldGuard(Class<?> targetClass, Class<?> actualClass) {
        if (ShieldItem.class.isAssignableFrom(targetClass) || ShieldItem.class.isAssignableFrom(actualClass)) {
            return false;
        }
        return targetClass.isAssignableFrom(actualClass);
    }
}
