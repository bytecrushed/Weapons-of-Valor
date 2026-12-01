package com.bycrushed.weaponsofvalor.mixin.client;

import com.bycrushed.weaponsofvalor.client.thirdperson.ModThirdPersonClient;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = {Input.class}, priority = 1000)
public abstract class ClientInputMixin {
    private static final Vec2 FORWARD_VEC = new Vec2(0.0F, 1.0F);

    @ModifyReturnValue(
        method = "getMoveVector()Lnet/minecraft/world/phys/Vec2;",
        at = @At("RETURN")
    )
    private Vec2 modifyMoveVector(Vec2 original) {
        if (ModThirdPersonClient.isDecoupled()) {
            if (ModThirdPersonClient.aimTicks > 0) {
                return original;
            } else {
                return original.x == 0.0F && original.y == 0.0F ? original : FORWARD_VEC;
            }
        } else {
            return original;
        }
    }

    @ModifyReturnValue(
        method = "hasForwardImpulse()Z",
        at = @At("RETURN")
    )
    private boolean modifyHasForwardImpulse(boolean original) {
        if (ModThirdPersonClient.isDecoupled()) {
            return ModThirdPersonClient.aimTicks > 0 ? original : (ModThirdPersonClient.isMoving || original);
        } else {
            return original;
        }
    }
}
