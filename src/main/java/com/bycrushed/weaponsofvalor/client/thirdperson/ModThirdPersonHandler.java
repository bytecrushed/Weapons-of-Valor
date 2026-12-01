package com.bycrushed.weaponsofvalor.client.thirdperson;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import org.lwjgl.glfw.GLFW;

public class ModThirdPersonHandler {

    private static boolean restored = false;
    private static LocalPlayer lastPlayer = null;
    private static boolean wasOnDedicatedSlot = false;
    private static CameraType lastNonWeaponCameraType = CameraType.FIRST_PERSON;

    public static void init() {
        restoreKey();
    }

    public static void restoreKey() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.options != null && mc.options.keyTogglePerspective != null) {
                if (mc.options.keyTogglePerspective.isUnbound()) {
                    mc.options.keyTogglePerspective.setKey(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_F5));
                    KeyMapping.resetMapping();
                }
                restored = true;
            }
        } catch (Throwable ignored) {}
    }

    public static void updateCameraPerspective(Minecraft mc, LocalPlayer player) {
        if (mc == null || player == null || mc.options == null) {
            return;
        }

        if (player != lastPlayer) {
            lastPlayer = player;
            wasOnDedicatedSlot = (player.getInventory().selected == 0 || player.isPassenger());
            lastNonWeaponCameraType = CameraType.FIRST_PERSON;
            if (wasOnDedicatedSlot) {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
        }

        boolean onDedicatedWeaponSlot = (player.getInventory().selected == 0 || player.isPassenger());

        // Transition: entering dedicated weapon slot or mount
        if (!wasOnDedicatedSlot && onDedicatedWeaponSlot) {
            // Do not overwrite lastNonWeaponCameraType here; it already remembers
            // what perspective the player was using before switching to slot 1!
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }
        // Transition: leaving dedicated weapon slot or dismount
        else if (wasOnDedicatedSlot && !onDedicatedWeaponSlot) {
            // Restore whatever perspective the player was in before entering slot 1
            CameraType restore = (lastNonWeaponCameraType == CameraType.THIRD_PERSON_FRONT)
                    ? CameraType.FIRST_PERSON
                    : lastNonWeaponCameraType;
            mc.options.setCameraType(restore);
            try {
                if (yesman.epicfight.api.client.camera.EpicFightCameraAPI.getInstance().isLockingOnTarget()) {
                    yesman.epicfight.api.client.camera.EpicFightCameraAPI.getInstance().setLockOn(false);
                }
            } catch (Throwable ignored) {}
        }

        wasOnDedicatedSlot = onDedicatedWeaponSlot;

        if (onDedicatedWeaponSlot) {
            // Dedicated slot 1 / mount: strictly locked to 3rd person back
            if (mc.options.keyTogglePerspective != null) {
                while (mc.options.keyTogglePerspective.consumeClick()) {}
            }
            if (mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
        } else {
            // Slots 2..9: F5 key switches between 1st person and 3rd person back
            if (mc.options.getCameraType() == CameraType.THIRD_PERSON_FRONT) {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
            }
            // Continuously record camera state while outside weapon slot
            lastNonWeaponCameraType = mc.options.getCameraType();
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!restored) {
            restoreKey();
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.player != null) {
            updateCameraPerspective(mc, mc.player);
        }
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.player != null && mc.options != null && mc.options.keyTogglePerspective != null) {
                boolean onDedicatedWeaponSlot = (mc.player.getInventory().selected == 0 || mc.player.isPassenger());
                // Only swallow F5 if locked on slot 1 / mount
                if (onDedicatedWeaponSlot && mc.options.keyTogglePerspective.matches(event.getKey(), event.getScanCode())) {
                    while (mc.options.keyTogglePerspective.consumeClick()) {}
                }
            }
        } catch (Throwable ignored) {}
    }
}
