package com.bycrushed.weaponsofvalor.mixin.client;

import com.bycrushed.weaponsofvalor.client.thirdperson.ModThirdPersonClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {KeyboardInput.class}, priority = 1000)
public class KeyboardInputMixin {

    @Inject(method = "tick(ZF)V", at = @At("TAIL"))
    private void onTickTail(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            ModThirdPersonClient.handleMovementInput(mc.player);
        }
    }
}
