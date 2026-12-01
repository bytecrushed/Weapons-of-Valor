package com.bycrushed.weaponsofvalor.mixin.client;

import com.bycrushed.weaponsofvalor.client.thirdperson.ModThirdPersonClient;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {LocalPlayer.class}, priority = 1000)
public class LocalPlayerMixin {

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void onTickHead(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        ModThirdPersonClient.onTickStart(player);
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void onTickTail(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        ModThirdPersonClient.onTickEnd(player);
    }
}
