package com.bycrushed.weaponsofvalor.mixin.client;

import com.bycrushed.weaponsofvalor.client.thirdperson.ModThirdPersonClient;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {Entity.class}, priority = 1000)
public abstract class EntityMixin {

    @Inject(method = "turn(DD)V", at = @At("HEAD"))
    private void onTurnHead(double yRotDelta, double xRotDelta, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self instanceof LocalPlayer player) {
            ModThirdPersonClient.onPlayerTurnStart(player);
        }
    }

    @Inject(method = "turn(DD)V", at = @At("TAIL"))
    private void onTurnTail(double yRotDelta, double xRotDelta, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self instanceof LocalPlayer player) {
            ModThirdPersonClient.onPlayerTurnEnd(player);
        }
    }
}
