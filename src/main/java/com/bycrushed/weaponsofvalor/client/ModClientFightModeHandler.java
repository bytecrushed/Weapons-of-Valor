package com.bycrushed.weaponsofvalor.client;

import com.bycrushed.weaponsofvalor.client.thirdperson.ModThirdPersonClient;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import com.bycrushed.weaponsofvalor.event.ModDoorInteractionHandler;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import org.lwjgl.glfw.GLFW;
import yesman.epicfight.api.client.camera.EpicFightCameraAPI;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.client.input.EpicFightKeyMappings;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.config.ClientConfig;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;

public class ModClientFightModeHandler {

    private static boolean keysConfigured = false;
    private static int lastSelectedSlot = -1;
    private static ItemStack lastMainHandItem = ItemStack.EMPTY;
    private static int messageCooldown = 0;

    public static void init() {
        applyControlsConfiguration();
        applyMobEffectSuppression();

        // Lock-on only available on slot 1 or mount: cancel start event on all other slots
        try {
            EpicFightClientEventHooks.Camera.LOCK_ON_START.registerEvent(event -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null && mc.player.getInventory().selected != 0 && !mc.player.isPassenger()) {
                    event.cancel();
                }
            });
        } catch (Throwable ignored) {}
    }

    public static void applyMobEffectSuppression() {
        try {
            ClientConfig.enableTargetEntityGuide = false;
            ClientConfig.showTargetIndicator = false;
            ClientConfig.healthBarVisibility = ClientConfig.HealthBarVisibility.NONE;
            ClientConfig.autoPerspectiveSwithing = false;

            if (ClientConfig.ENABLE_TARGET_ENTITY_GUIDE != null) {
                ClientConfig.ENABLE_TARGET_ENTITY_GUIDE.set(false);
            }
            if (ClientConfig.SHOW_TARGET_INDICATOR != null) {
                ClientConfig.SHOW_TARGET_INDICATOR.set(false);
            }
            if (ClientConfig.HEALTH_BAR_VISIBILITY != null) {
                ClientConfig.HEALTH_BAR_VISIBILITY.set(ClientConfig.HealthBarVisibility.NONE);
            }
            if (ClientConfig.AUTO_PERSPECTIVE_SWITCHING != null) {
                ClientConfig.AUTO_PERSPECTIVE_SWITCHING.set(false);
            }
            if (ClientConfig.CANCEL_VANILLA_ACTION != null) {
                ClientConfig.CANCEL_VANILLA_ACTION.set(ClientConfig.CanceledVanillaActions.NONE);
            }
            ClientConfig.canceledVanillaActions = ClientConfig.CanceledVanillaActions.NONE;

            if (yesman.epicfight.client.gui.EntityUI.HEALTH_BAR != null) {
                yesman.epicfight.client.gui.EntityUI.HEALTH_BAR.reset();
            }
        } catch (Throwable ignored) {}
    }

    public static void applyControlsConfiguration() {
        try {
            InputConstants.Key leftClick = InputConstants.Type.MOUSE.getOrCreate(InputConstants.MOUSE_BUTTON_LEFT);
            InputConstants.Key leftAlt = InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_LEFT_ALT);
            InputConstants.Key space = InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_SPACE);
            InputConstants.Key keyR = InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_R);

            // Configure requested Epic Fight controls:
            // Attack -> Left Click
            // Dodge -> Left Alt
            // Mobility skill -> Space
            // Lock-on -> R
            if (EpicFightKeyMappings.ATTACK != null) {
                EpicFightKeyMappings.ATTACK.setKey(leftClick);
            }
            if (EpicFightKeyMappings.WEAPON_INNATE_SKILL != null) {
                EpicFightKeyMappings.WEAPON_INNATE_SKILL.setKey(leftClick);
            }
            if (EpicFightKeyMappings.DODGE != null) {
                EpicFightKeyMappings.DODGE.setKey(leftAlt);
            }
            if (EpicFightKeyMappings.MOVER_SKILL != null) {
                EpicFightKeyMappings.MOVER_SKILL.setKey(space);
            }
            if (EpicFightKeyMappings.LOCK_ON != null) {
                EpicFightKeyMappings.LOCK_ON.setKey(keyR);
            }

            // Remove all other Epic Fight bindings (set to None) so they can be set by the player if desired
            if (EpicFightKeyMappings.SWITCH_MODE != null) {
                EpicFightKeyMappings.SWITCH_MODE.setKey(InputConstants.UNKNOWN);
            }
            if (EpicFightKeyMappings.GUARD != null) {
                EpicFightKeyMappings.GUARD.setKey(InputConstants.UNKNOWN);
            }
            if (EpicFightKeyMappings.SKILL_EDIT != null) {
                EpicFightKeyMappings.SKILL_EDIT.setKey(InputConstants.UNKNOWN);
            }
            if (EpicFightKeyMappings.OPEN_CONFIG_SCREEN != null) {
                EpicFightKeyMappings.OPEN_CONFIG_SCREEN.setKey(InputConstants.UNKNOWN);
            }
            if (EpicFightKeyMappings.OPEN_EMOTE_WHEEL != null) {
                EpicFightKeyMappings.OPEN_EMOTE_WHEEL.setKey(InputConstants.UNKNOWN);
            }
            if (EpicFightKeyMappings.WEAPON_INNATE_SKILL_TOOLTIP != null) {
                EpicFightKeyMappings.WEAPON_INNATE_SKILL_TOOLTIP.setKey(InputConstants.UNKNOWN);
            }
            if (EpicFightKeyMappings.LOCK_ON_SHIFT_LEFT != null) {
                EpicFightKeyMappings.LOCK_ON_SHIFT_LEFT.setKey(InputConstants.UNKNOWN);
            }
            if (EpicFightKeyMappings.LOCK_ON_SHIFT_RIGHT != null) {
                EpicFightKeyMappings.LOCK_ON_SHIFT_RIGHT.setKey(InputConstants.UNKNOWN);
            }
            if (EpicFightKeyMappings.LOCK_ON_SHIFT_FREELY != null) {
                EpicFightKeyMappings.LOCK_ON_SHIFT_FREELY.setKey(InputConstants.UNKNOWN);
            }
            if (EpicFightKeyMappings.SWITCH_VANILLA_MODEL_DEBUGGING != null) {
                EpicFightKeyMappings.SWITCH_VANILLA_MODEL_DEBUGGING.setKey(InputConstants.UNKNOWN);
            }

            KeyMapping.resetMapping();
            keysConfigured = true;
        } catch (Throwable ignored) {}
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!keysConfigured) {
            applyControlsConfiguration();
        }

        // Continuously suppress mob outlines and health bars
        applyMobEffectSuppression();

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }

        if (messageCooldown > 0) {
            messageCooldown--;
        }

        int selected = player.getInventory().selected;
        ItemStack mainHand = player.getMainHandItem();
        boolean hasWeapon = ModThirdPersonClient.isWeapon(mainHand) || ModThirdPersonClient.isWeapon(player.getOffhandItem());
        boolean onDedicatedWeaponSlot = (selected == 0 || player.isPassenger());

        // Lock-on mode is strictly disabled on slots other than slot 1
        if (!onDedicatedWeaponSlot) {
            try {
                if (EpicFightKeyMappings.LOCK_ON != null) {
                    while (EpicFightKeyMappings.LOCK_ON.consumeClick()) {}
                }
                if (EpicFightCameraAPI.getInstance().isLockingOnTarget()) {
                    EpicFightCameraAPI.getInstance().setLockOn(false);
                }
            } catch (Throwable ignored) {}
        }

        if (selected != 0 && hasWeapon) {
            if (selected != lastSelectedSlot || !ItemStack.matches(mainHand, lastMainHandItem)) {
                player.displayClientMessage(Component.literal("§eRight-click (RMB) to equip weapon to slot 1"), true);
                messageCooldown = 40;
            }

            // Consume weapon attack and skill clicks outside slot 1 so Epic Fight doesn't trigger weapon skills
            if (EpicFightKeyMappings.ATTACK != null) {
                while (EpicFightKeyMappings.ATTACK.consumeClick()) {
                    player.displayClientMessage(Component.literal("§eRight-click (RMB) to equip weapon to slot 1"), true);
                }
            }
            if (EpicFightKeyMappings.WEAPON_INNATE_SKILL != null) {
                while (EpicFightKeyMappings.WEAPON_INNATE_SKILL.consumeClick()) {
                    player.displayClientMessage(Component.literal("§eRight-click (RMB) to equip weapon to slot 1"), true);
                }
            }
            if (EpicFightKeyMappings.GUARD != null) {
                while (EpicFightKeyMappings.GUARD.consumeClick()) {
                    player.displayClientMessage(Component.literal("§eRight-click (RMB) to equip weapon to slot 1"), true);
                }
            }
        }
        lastSelectedSlot = selected;
        lastMainHandItem = mainHand.copy();

        // Permanently enforce fight mode so Phantom Ascent and Roll Dodge are always available regardless of slot
        try {
            LocalPlayerPatch localPatch = EpicFightCapabilities.getCachedLocalPlayerPatch();
            if (localPatch != null && !localPatch.isEpicFightMode()) {
                localPatch.toEpicFightMode(true);
            }
        } catch (Throwable ignored) {}
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }

        if (player.getInventory().selected != 0) {
            if (event.isAttack() && (ModThirdPersonClient.isWeapon(player.getMainHandItem()) || ModThirdPersonClient.isWeapon(player.getOffhandItem()))) {
                event.setCanceled(true);
                player.displayClientMessage(Component.literal("§eRight-click (RMB) to equip weapon to slot 1"), true);
                return;
            }
        }

        // Handle right-click (USE) interactions for doors while holding weapons
        if (event.isUseItem() || (event.getKeyMapping() != null && event.getKeyMapping() == mc.options.keyUse)) {
            BlockHitResult doorHit = findTargetDoor(mc, player);
            if (doorHit != null) {
                if (event.isCanceled()) {
                    event.setCanceled(false);
                }
                event.setSwingHand(true);
                mc.hitResult = doorHit;
            }
        }
    }

    public static BlockHitResult findTargetDoor(Minecraft mc, LocalPlayer player) {
        if (mc.level == null || player == null) {
            return null;
        }

        // 1. Direct hitResult check
        if (mc.hitResult instanceof BlockHitResult bhr && bhr.getType() != HitResult.Type.MISS) {
            BlockState state = mc.level.getBlockState(bhr.getBlockPos());
            if (ModDoorInteractionHandler.isDoorBlock(state.getBlock()) && ModDoorInteractionHandler.canOpenDoor(state)) {
                return bhr;
            }
        }

        // 2. Epic Fight crosshair check
        try {
            HitResult efHit = EpicFightCameraAPI.getInstance().getCrosshairHitResult();
            if (efHit instanceof BlockHitResult bhr && bhr.getType() != HitResult.Type.MISS) {
                Vec3 eyes = player.getEyePosition(1.0F);
                double range = player.blockInteractionRange();
                if (eyes.distanceToSqr(bhr.getLocation()) <= (range + 0.5) * (range + 0.5)) {
                    BlockState state = mc.level.getBlockState(bhr.getBlockPos());
                    if (ModDoorInteractionHandler.isDoorBlock(state.getBlock()) && ModDoorInteractionHandler.canOpenDoor(state)) {
                        return bhr;
                    }
                }
            }
        } catch (Throwable ignored) {}

        // 3. Eye raycast using camera orientation (where crosshair is pointing)
        double range = player.blockInteractionRange();
        Vec3 eyePos = player.getEyePosition(1.0F);

        float yaw;
        float pitch;
        if (mc.options.getCameraType().isFirstPerson()) {
            yaw = player.getYRot();
            pitch = player.getXRot();
        } else {
            yaw = ModThirdPersonClient.getCameraYaw();
            pitch = ModThirdPersonClient.getCameraPitch();
        }

        float yawRad = yaw * (float) (Math.PI / 180.0);
        float pitchRad = pitch * (float) (Math.PI / 180.0);
        float cosPitch = Mth.cos(pitchRad);
        Vec3 look = new Vec3((double) (-Mth.sin(yawRad) * cosPitch), (double) (-Mth.sin(pitchRad)), (double) (Mth.cos(yawRad) * cosPitch));
        Vec3 end = eyePos.add(look.scale(range));

        BlockHitResult hit = mc.level.clip(new ClipContext(eyePos, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.MISS) {
            BlockState state = mc.level.getBlockState(hit.getBlockPos());
            if (ModDoorInteractionHandler.isDoorBlock(state.getBlock()) && ModDoorInteractionHandler.canOpenDoor(state)) {
                return hit;
            }
        }

        // 4. Fallback: player's body look vector in 3rd person
        if (!mc.options.getCameraType().isFirstPerson()) {
            Vec3 playerLook = player.getViewVector(1.0F);
            Vec3 endPlayer = eyePos.add(playerLook.scale(range));
            BlockHitResult hitPlayer = mc.level.clip(new ClipContext(eyePos, endPlayer, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
            if (hitPlayer.getType() != HitResult.Type.MISS) {
                BlockState state = mc.level.getBlockState(hitPlayer.getBlockPos());
                if (ModDoorInteractionHandler.isDoorBlock(state.getBlock()) && ModDoorInteractionHandler.canOpenDoor(state)) {
                    return hitPlayer;
                }
            }
        }

        return null;
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        try {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if (player != null && player.getInventory().selected != 0 && !player.isPassenger()) {
                if (EpicFightKeyMappings.LOCK_ON != null &&
                    EpicFightKeyMappings.LOCK_ON.matches(event.getKey(), event.getScanCode())) {
                    while (EpicFightKeyMappings.LOCK_ON.consumeClick()) {}
                }
            }
        } catch (Throwable ignored) {}
    }

    @SubscribeEvent
    public static void onRenderGuiLayer(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre event) {
        if (event.getName() != null && "epicfight".equals(event.getName().getNamespace())) {
            String path = event.getName().getPath();
            if ("charging_bar".equals(path) || "stamina_bar".equals(path) || "weapon_innate".equals(path)) {
                event.setCanceled(true);
            }
        }
    }
}
