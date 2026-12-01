package com.bycrushed.weaponsofvalor.mixin.client;

import com.bycrushed.weaponsofvalor.client.thirdperson.ModThirdPersonClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {GameRenderer.class}, priority = 1000)
public class GameRendererMixin {

    private static float normalizeAngle(float angle) {
        float a = angle % 360.0F;
        if (a >= 180.0F) {
            a -= 360.0F;
        }
        if (a < -180.0F) {
            a += 360.0F;
        }
        return a;
    }

    @Inject(method = "pick(F)V", at = @At("TAIL"))
    private void onPickTail(float partialTicks, CallbackInfo ci) {
        if (ModThirdPersonClient.isDecoupled()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null && mc.player != null) {
                Entity cameraEntity = mc.getCameraEntity();
                if (cameraEntity != null && cameraEntity.level() != null) {
                    float camYaw = ModThirdPersonClient.getInterpolatedYaw(partialTicks);
                    float camPitch = ModThirdPersonClient.getInterpolatedPitch(partialTicks);
                    float playerYaw = mc.player.getYRot();
                    float playerPitch = mc.player.getXRot();
                    float yawDiff = Math.abs(normalizeAngle(camYaw - playerYaw));
                    boolean cameraFacesPlayer = yawDiff > 90.0F;
                    ItemStack held = mc.player.getMainHandItem();
                    boolean isRanged = held.getItem() instanceof BowItem || held.getItem() instanceof CrossbowItem || held.getItem() instanceof TridentItem;
                    float useYaw;
                    float usePitch;
                    if (cameraFacesPlayer && !isRanged) {
                        useYaw = playerYaw;
                        usePitch = playerPitch;
                    } else {
                        useYaw = camYaw;
                        usePitch = camPitch;
                    }

                    float yawRad = useYaw * (float) (Math.PI / 180.0);
                    float pitchRad = usePitch * (float) (Math.PI / 180.0);
                    float cosPitch = Mth.cos(pitchRad);
                    Vec3 look = new Vec3((double) (-Mth.sin(yawRad) * cosPitch), (double) (-Mth.sin(pitchRad)), (double) (Mth.cos(yawRad) * cosPitch));
                    double blockRange = mc.player.blockInteractionRange();
                    double entityRange = mc.player.entityInteractionRange();
                    double range = Math.max(blockRange, entityRange);
                    Vec3 playerEyes = cameraEntity.getEyePosition(partialTicks);
                    Vec3 end = playerEyes.add(look.x() * range, look.y() * range, look.z() * range);
                    BlockHitResult blockHit = cameraEntity.level().clip(new ClipContext(playerEyes, end, Block.OUTLINE, Fluid.NONE, cameraEntity));
                    double entityReachSq = range * range;
                    if (blockHit.getType() != Type.MISS) {
                        entityReachSq = blockHit.getLocation().distanceToSqr(playerEyes);
                    }

                    AABB aabb = cameraEntity.getBoundingBox().expandTowards(look.x() * range, look.y() * range, look.z() * range).inflate(1.0, 1.0, 1.0);
                    EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                        cameraEntity, playerEyes, end, aabb, e -> !e.isSpectator() && e.isPickable(), entityReachSq
                    );
                    HitResult result;
                    if (entityHit != null) {
                        double eDist = playerEyes.distanceToSqr(entityHit.getLocation());
                        double bDist = blockHit.getType() != Type.MISS ? playerEyes.distanceToSqr(blockHit.getLocation()) : Double.MAX_VALUE;
                        result = (eDist <= bDist ? entityHit : blockHit);
                    } else {
                        result = blockHit;
                    }

                    if (result != null && result.getType() != Type.MISS) {
                        double maxReach = result instanceof EntityHitResult ? mc.player.entityInteractionRange() : mc.player.blockInteractionRange();
                        if (result.getLocation().distanceTo(playerEyes) > maxReach) {
                            result = BlockHitResult.miss(end, Direction.getNearest((float) look.x(), (float) look.y(), (float) look.z()), BlockPos.containing(end));
                        }
                    }

                    mc.hitResult = result;
                    mc.crosshairPickEntity = result instanceof EntityHitResult ? ((EntityHitResult) result).getEntity() : null;
                }
            }
        }
    }
}
