package com.bycrushed.weaponsofvalor.mixin.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.client.gui.BattleModeGui;

@Mixin(value = BattleModeGui.class, remap = false)
public class BattleModeGuiMixin {

    @Inject(method = "renderChargingBar", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$cancelChargingBar(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "renderStaminaBar", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$cancelStaminaBar(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "renderWeaponInnateSkill", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$cancelWeaponInnateSkill(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        ci.cancel();
    }
}
