package com.bycrushed.weaponsofvalor.client;

import com.bycrushed.weaponsofvalor.event.ModSprintSpeedHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;

/**
 * Handles FOV modifier calculations:
 * 1. Disables all FOV modifier effects when in 3rd person perspective (camera remains completely stable).
 * 2. Neutralizes sprint speedboost warping in 1st person perspective while preserving vanilla sprint FOV.
 */
public class ModClientFovHandler {

    @SubscribeEvent
    public static void onComputeFovModifier(ComputeFovModifierEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) {
            return;
        }

        // Disable FOV effects completely in 3rd person so the camera perspective remains stable
        if (!mc.options.getCameraType().isFirstPerson()) {
            event.setNewFovModifier(1.0F);
            return;
        }

        Player player = event.getPlayer();
        if (player == null) {
            return;
        }

        AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr == null || !speedAttr.hasModifier(ModSprintSpeedHandler.SPRINT_BOOST_ID)) {
            return;
        }

        float walkingSpeed = player.getAbilities().getWalkingSpeed();
        if (walkingSpeed <= 0.0F) {
            return;
        }

        double currentSpeed = speedAttr.getValue();
        float currentSpeedFactor = ((float) currentSpeed / walkingSpeed + 1.0F) / 2.0F;
        if (currentSpeedFactor <= 0.0F || Float.isNaN(currentSpeedFactor) || Float.isInfinite(currentSpeedFactor)) {
            return;
        }

        double speedWithoutSprintBoost = calculateSpeedWithoutSprintBoost(speedAttr);
        float normalSpeedFactor = ((float) speedWithoutSprintBoost / walkingSpeed + 1.0F) / 2.0F;

        float rawFov = event.getFovModifier();
        float baseFovWithoutSpeed = rawFov / currentSpeedFactor;
        float adjustedFov = baseFovWithoutSpeed * normalSpeedFactor;

        if (mc.options.fovEffectScale() != null) {
            float fovScale = mc.options.fovEffectScale().get().floatValue();
            event.setNewFovModifier(Mth.lerp(fovScale, 1.0F, adjustedFov));
        } else {
            event.setNewFovModifier(adjustedFov);
        }
    }

    private static double calculateSpeedWithoutSprintBoost(AttributeInstance speedAttr) {
        double d0 = speedAttr.getBaseValue();
        for (AttributeModifier mod : speedAttr.getModifiers()) {
            if (mod.operation() == AttributeModifier.Operation.ADD_VALUE && !mod.id().equals(ModSprintSpeedHandler.SPRINT_BOOST_ID)) {
                d0 += mod.amount();
            }
        }

        double d1 = d0;
        for (AttributeModifier mod : speedAttr.getModifiers()) {
            if (mod.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_BASE) {
                d1 += d0 * mod.amount();
            }
        }

        for (AttributeModifier mod : speedAttr.getModifiers()) {
            if (mod.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
                d1 *= 1.0 + mod.amount();
            }
        }

        return speedAttr.getAttribute().value().sanitizeValue(d1);
    }
}
