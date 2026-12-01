package com.bycrushed.weaponsofvalor.mixin.client;

import com.bycrushed.weaponsofvalor.client.thirdperson.ModThirdPersonClient;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {GameRenderer.class}, priority = 1000)
public class NeoGameRendererMixin {

    @Inject(method = "render(Lnet/minecraft/client/DeltaTracker;Z)V", at = @At("HEAD"))
    private void onRenderHead(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        ModThirdPersonClient.onRenderTick(deltaTracker.getGameTimeDeltaPartialTick(true));
    }
}
