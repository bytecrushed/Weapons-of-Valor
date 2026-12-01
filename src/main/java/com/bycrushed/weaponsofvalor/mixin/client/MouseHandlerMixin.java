package com.bycrushed.weaponsofvalor.mixin.client;

import com.bycrushed.weaponsofvalor.client.thirdperson.ModThirdPersonClient;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {MouseHandler.class}, priority = 1000)
public class MouseHandlerMixin {

    @Inject(method = "turnPlayer(D)V", at = @At("HEAD"))
    private void onTurnPlayerHead(CallbackInfo ci) {
        ModThirdPersonClient.startMouseCapture();
    }

    @Inject(method = "turnPlayer(D)V", at = @At("TAIL"))
    private void onTurnPlayerTail(CallbackInfo ci) {
        ModThirdPersonClient.stopMouseCapture();
    }
}
