package com.bycrushed.weaponsofvalor.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;

@Mixin(value = LocalPlayerPatch.class, remap = false)
public class LocalPlayerPatchMixin {

    @Inject(method = "setStamina", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$cancelSetStamina(float amount, CallbackInfo ci) {
        ci.cancel();
    }
}
