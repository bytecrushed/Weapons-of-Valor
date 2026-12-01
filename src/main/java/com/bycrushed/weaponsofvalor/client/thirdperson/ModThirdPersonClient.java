package com.bycrushed.weaponsofvalor.client.thirdperson;

import com.bycrushed.weaponsofvalor.item.ModWeaponItem;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.item.WeaponItem;

public class ModThirdPersonClient {
    public static final ModThirdPersonConfig config = new ModThirdPersonConfig();

    public static float cameraYaw = 0.0F;
    public static float cameraPitch = 0.0F;
    public static float cameraYawO = 0.0F;
    public static float cameraPitchO = 0.0F;
    public static float playerYaw = 0.0F;
    public static float playerPitch = 0.0F;
    private static float mouseAccumYaw = 0.0F;
    private static float mouseAccumPitch = 0.0F;
    private static float keyboardYaw = 0.0F;
    private static float targetKeyboardYaw = 0.0F;
    private static boolean firstPersonLast = true;
    public static boolean isMoving = false;
    public static int aimTicks = 0;
    private static float followYaw = 0.0F;
    private static boolean wasDecoupled = false;
    public static final int AIM_DURATION_TICKS = 10;
    private static final float ROTATION_SPEED = 0.35F;
    private static final float PITCH_SPEED = 0.65F;
    private static final float DIST_SMOOTH = 0.8F;
    private static volatile float currentDistance = 7.0F;
    private static float targetDistance = 7.0F;
    private static volatile float scrollOffset = 0.0F;
    private static float turnStartYaw = 0.0F;
    private static float turnStartPitch = 0.0F;

    public static boolean isHoldingWeaponOrMounted(LocalPlayer player) {
        if (player == null) {
            return false;
        }
        if (player.isPassenger()) {
            return true;
        }
        // First hotbar slot (index 0) is dedicated weapon slot
        return player.getInventory().selected == 0;
    }

    public static boolean isWeapon(ItemStack stack) {
        return com.bycrushed.weaponsofvalor.item.ModWeaponHelper.isWeapon(stack);
    }

    private static boolean isRangedWeapon(LocalPlayer player) {
        if (player == null) {
            return false;
        } else {
            if (player.isUsingItem()) {
                ItemStack stack = player.getUseItem();
                if (stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem || stack.getItem() instanceof TridentItem) {
                    return true;
                }
            }

            ItemStack main = player.getMainHandItem();
            ItemStack off = player.getOffhandItem();
            return (main.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(main))
                    || (off.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(off));
        }
    }

    private static boolean isAnyMouseButtonDown() {
        Minecraft mc = Minecraft.getInstance();
        MouseHandler mh = mc.mouseHandler;
        return mh.isLeftPressed() || mh.isRightPressed() || mh.isMiddlePressed();
    }

    public static boolean isDecoupled() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return false;
        } else if (mc.options.getCameraType().isFirstPerson()) {
            return false;
        } else if (mc.options.getCameraType().isMirrored()) {
            return false;
        } else if (mc.getCameraEntity() != mc.player) {
            return false;
        } else {
            try {
                if (yesman.epicfight.api.client.camera.EpicFightCameraAPI.getInstance().isLockingOnTarget()) {
                    return false;
                }
            } catch (Throwable ignored) {}
            if (mc.player.isFallFlying() && !config.freeCameraDuringElytra) {
                return false;
            }
            return config.enabled;
        }
    }

    public static float getCameraYaw() {
        return cameraYaw;
    }

    public static float getCameraPitch() {
        return cameraPitch;
    }

    public static float getInterpolatedYaw(float pt) {
        return Mth.rotLerp(pt, cameraYawO, cameraYaw);
    }

    public static float getInterpolatedPitch(float pt) {
        return Mth.lerp(pt, cameraPitchO, cameraPitch);
    }

    public static void startMouseCapture() {}

    public static void stopMouseCapture() {}

    public static boolean handleMouseAction() {
        return false;
    }

    public static void onPlayerTurnStart(LocalPlayer player) {
        if (isDecoupled()) {
            turnStartYaw = player.getYRot();
            turnStartPitch = player.getXRot();
            player.setXRot(0.0F);
            player.xRotO = player.xRotO - turnStartPitch;
        }
    }

    public static boolean onPlayerTurnEnd(LocalPlayer player) {
        if (!isDecoupled()) {
            return false;
        } else {
            float deltaYaw = player.getYRot() - turnStartYaw;
            float deltaPitch = player.getXRot();
            boolean changed = false;
            if (deltaYaw != 0.0F || deltaPitch != 0.0F) {
                changed = true;
                mouseAccumYaw += deltaYaw;
                mouseAccumPitch += deltaPitch;
                player.setYRot(player.getYRot() - deltaYaw);
                player.setXRot(player.getXRot() - deltaPitch);
                player.yRotO -= deltaYaw;
                player.xRotO -= deltaPitch;
            }

            float restoredPitch = Mth.clamp(turnStartPitch, -90.0F, 90.0F);
            player.setXRot(restoredPitch);
            player.xRotO = Mth.clamp(player.xRotO + turnStartPitch, -90.0F, 90.0F);
            return changed;
        }
    }

    public static void handleMovementInput(LocalPlayer player) {
        if (isDecoupled()) {
            Input input = player.input;
            isMoving = input.forwardImpulse != 0.0F || input.leftImpulse != 0.0F;
            if (isMoving) {
                float inputAngle;
                if (input.forwardImpulse != 0.0F) {
                    if (input.leftImpulse == 0.0F) {
                        inputAngle = input.forwardImpulse > 0.0F ? 0.0F : 180.0F;
                    } else {
                        float strafe = input.leftImpulse > 0.0F ? -45.0F : 45.0F;
                        inputAngle = input.forwardImpulse > 0.0F ? strafe : (strafe > 0.0F ? 135.0F : -135.0F);
                    }
                } else if (input.leftImpulse != 0.0F) {
                    inputAngle = input.leftImpulse > 0.0F ? -90.0F : 90.0F;
                } else {
                    inputAngle = 0.0F;
                }

                targetKeyboardYaw = inputAngle;
                input.forwardImpulse = 1.0F;
                input.leftImpulse = 0.0F;
                boolean sprintHeld = Minecraft.getInstance().options.keySprint.isDown();
                if (!player.isSprinting() && sprintHeld) {
                    player.setSprinting(true);
                }
            }
        }
    }

    public static void onTickStart(LocalPlayer player) {
        Minecraft mc = Minecraft.getInstance();

        // Update and synchronize camera perspective transition and locking
        ModThirdPersonHandler.updateCameraPerspective(mc, player);

        if (mc.screen == null && !mc.options.getCameraType().isFirstPerson() && isDecoupled()) {
            long window = mc.getWindow().getWindow();
            if (com.mojang.blaze3d.platform.InputConstants.isKeyDown(window, org.lwjgl.glfw.GLFW.GLFW_KEY_UP)) {
                adjustCameraDistance(-0.15);
            }
            if (com.mojang.blaze3d.platform.InputConstants.isKeyDown(window, org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN)) {
                adjustCameraDistance(0.15);
            }
            if (com.mojang.blaze3d.platform.InputConstants.isKeyDown(window, org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT)) {
                adjustShoulderOffset(-0.03);
            }
            if (com.mojang.blaze3d.platform.InputConstants.isKeyDown(window, org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT)) {
                adjustShoulderOffset(0.03);
            }
        }

        if (mc.options.getCameraType().isFirstPerson()) {
            cameraYaw = player.getYRot();
            cameraPitch = player.getXRot();
            cameraYawO = cameraYaw;
            cameraPitchO = cameraPitch;
            playerYaw = cameraYaw;
            playerPitch = cameraPitch;
            firstPersonLast = true;
            currentDistance = (float) config.cameraDistance;
            targetDistance = (float) config.cameraDistance;
            scrollOffset = 0.0F;
            aimTicks = 0;
            wasDecoupled = false;
        } else if (!isDecoupled()) {
            if (wasDecoupled) {
                keyboardYaw = 0.0F;
                targetKeyboardYaw = 0.0F;
            }
            cameraYaw = player.getYRot();
            cameraPitch = player.getXRot();
            cameraYawO = cameraYaw;
            cameraPitchO = cameraPitch;
            playerYaw = cameraYaw;
            playerPitch = cameraPitch;
            wasDecoupled = false;
        } else {
            if (!wasDecoupled) {
                cameraYaw = player.getYRot();
                cameraPitch = player.getXRot();
                cameraYawO = cameraYaw;
                cameraPitchO = cameraPitch;
                playerYaw = cameraYaw;
                playerPitch = cameraPitch;
            }

            wasDecoupled = true;
            cameraYawO = cameraYaw;
            cameraPitchO = cameraPitch;
            updateTransitions(player);
            targetDistance = computeTargetDistance(player);
            currentDistance = currentDistance + (targetDistance - currentDistance) * 0.8F;

            if (!mc.options.keyAttack.isDown() && (!mc.options.keyUse.isDown() || !config.aimOnInteract)) {
                if (aimTicks > 0) {
                    if (isMoving && !mc.options.keyAttack.isDown() && !mc.options.keyUse.isDown()) {
                        aimTicks = 0;
                    } else {
                        aimTicks--;
                        if (config.combatLockOn) {
                            playerYaw = cameraYaw;
                            playerPitch = cameraPitch;
                            player.setYRot(cameraYaw);
                            player.setXRot(cameraPitch);
                        }
                    }
                }
            } else {
                aimTicks = 10;
                if (config.combatLockOn) {
                    playerYaw = cameraYaw;
                    playerPitch = cameraPitch;
                    player.setYRot(cameraYaw);
                    player.setXRot(cameraPitch);
                }
            }

            if (isRangedWeapon(player)) {
                playerYaw = cameraYaw;
                playerPitch = cameraPitch;
                player.setYRot(cameraYaw);
                player.setXRot(cameraPitch);
            }
        }
    }

    public static void onTickEnd(LocalPlayer player) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.getCameraType().isFirstPerson()) {
            if (config.enabled) {
                if (isMoving) {
                    keyboardYaw = smoothAngle(0.35F, keyboardYaw, targetKeyboardYaw);
                }

                if (!isMoving && !isAnyMouseButtonDown()) {
                    float pitchDiff = cameraPitch - playerPitch;
                    playerPitch += pitchDiff * 0.65F;
                }
            }
        }
    }

    public static void onRenderTick(float partialTicks) {
        if (isDecoupled()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                float mouseYaw = mouseAccumYaw;
                float mousePitch = mouseAccumPitch;
                mouseAccumYaw = 0.0F;
                mouseAccumPitch = 0.0F;
                cameraYaw = normalizeAngle(cameraYaw + mouseYaw);
                cameraPitch = Mth.clamp(cameraPitch + mousePitch, -90.0F, 90.0F);

                if (isRangedWeapon(mc.player)) {
                    playerYaw = cameraYaw;
                    playerPitch = cameraPitch;
                } else if (aimTicks > 0) {
                    if (config.combatLockOn) {
                        playerYaw = cameraYaw;
                        playerPitch = cameraPitch;
                    }
                } else if (isMoving) {
                    if (config.freeLook) {
                        playerYaw = normalizeAngle(keyboardYaw);
                    } else {
                        playerYaw = normalizeAngle(cameraYaw + keyboardYaw);
                    }
                    playerPitch = cameraPitch;
                } else if (config.followYaw > 0 && !isAnyMouseButtonDown()) {
                    if (followYaw != 0.0F && Math.signum(mouseYaw) != Math.signum(followYaw)) {
                        followYaw = 0.0F;
                    }

                    followYaw += mouseYaw;
                    float followAbs = Math.abs(followYaw);
                    float followMax = (float) config.followYaw;
                    if (followAbs <= followMax) {
                        float ratio = Math.min(1.0F, followAbs / followMax);
                        float ease = easeInExpo((double) ratio);
                        playerYaw = normalizeAngle(playerYaw + mouseYaw * (1.0F - ease));
                    }

                    followYaw = Mth.clamp(followYaw, -followMax, followMax);
                }

                LocalPlayer player = mc.player;
                if (player != null) {
                    float wrappedYaw = wrapAngle(player.getYRot(), playerYaw);
                    player.yRotO = player.getYRot();
                    player.setYRot(wrappedYaw);
                    player.setXRot(playerPitch);
                    if (player.isPassenger() && player.getVehicle() != null) {
                        if (player.getVehicle() instanceof AbstractHorse) {
                            player.getVehicle().setYRot(wrappedYaw);
                            player.getVehicle().yRotO = wrappedYaw;
                        }
                    }
                }
            }
        }
    }

    public static float getCameraDistance() {
        return currentDistance;
    }

    public static void adjustCameraDistance(double delta) {
        float min = (float) config.zoomMin;
        float max = (float) config.zoomMax;
        float range = max - min;
        scrollOffset += (float) delta;
        scrollOffset = Mth.clamp(scrollOffset, -range, 0.0F);
        currentDistance = Mth.clamp((float) config.cameraDistance + scrollOffset, min, max);
    }

    public static void adjustShoulderOffset(double delta) {
        if (config != null) {
            config.shoulderOffset = Mth.clamp(config.shoulderOffset + delta, -1.5, 1.5);
        }
    }

    private static float normalizeAngle(float angle) {
        float result = angle % 360.0F;
        if (result >= 180.0F) {
            result -= 360.0F;
        }
        if (result < -180.0F) {
            result += 360.0F;
        }
        return result;
    }

    private static float wrapAngle(float from, float to) {
        double diff = ((double) to - (double) from + 180.0) % 360.0 - 180.0;
        return (float) ((double) from + (diff < -180.0 ? diff + 360.0 : diff));
    }

    private static float smoothAngle(float factor, float from, float to) {
        double diff = ((double) to - (double) from + 180.0) % 360.0 - 180.0;
        return (float) ((double) from + (double) factor * (diff < -180.0 ? diff + 360.0 : diff));
    }

    private static float easeInExpo(double x) {
        return x == 0.0 ? 0.0F : (float) Math.pow(2.0, 10.0 * x - 10.0);
    }

    private static void updateTransitions(LocalPlayer player) {
        Minecraft mc = Minecraft.getInstance();
        boolean fp = mc.options.getCameraType().isFirstPerson();
        if (fp != firstPersonLast) {
            if (!fp) {
                cameraYaw = player.getYRot();
                cameraPitch = player.getXRot();
                cameraYawO = cameraYaw;
                cameraPitchO = cameraPitch;
                playerYaw = cameraYaw;
                playerPitch = cameraPitch;
            } else {
                player.setYRot(cameraYaw);
                player.setXRot(cameraPitch);
            }
            firstPersonLast = fp;
        }
    }

    private static float computeTargetDistance(LocalPlayer player) {
        float base;
        if (player.isFallFlying()) {
            float speed = (float) player.getDeltaMovement().length();
            base = Mth.clamp(4.5F + speed * 1.5F, 3.0F, 8.0F);
        } else if (player.isVisuallyCrawling()) {
            base = 1.4F;
        } else {
            base = (float) config.cameraDistance;
        }

        float min = (float) config.zoomMin;
        float max = (float) config.zoomMax;
        return Mth.clamp(base + scrollOffset, min, max);
    }
}
