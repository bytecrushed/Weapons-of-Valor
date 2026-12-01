package com.bycrushed.weaponsofvalor.mixin.client;

import com.bycrushed.weaponsofvalor.client.thirdperson.ModThirdPersonClient;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {Camera.class}, priority = 1000)
public abstract class CameraMixin {

    @Shadow
    protected abstract void setPosition(Vec3 pos);

    @Shadow
    public abstract Vec3 getPosition();

    @Shadow
    public abstract Vector3f getLookVector();

    @Shadow
    public abstract Vector3f getLeftVector();

    @Shadow
    public abstract Vector3f getUpVector();

    @WrapOperation(
        method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewYRot(F)F")
    )
    private float redirectGetYaw(Entity entity, float partialTicks, Operation<Float> original) {
        return ModThirdPersonClient.isDecoupled()
            ? ModThirdPersonClient.getInterpolatedYaw(partialTicks)
            : original.call(entity, partialTicks);
    }

    @WrapOperation(
        method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewXRot(F)F")
    )
    private float redirectGetPitch(Entity entity, float partialTicks, Operation<Float> original) {
        return ModThirdPersonClient.isDecoupled()
            ? ModThirdPersonClient.getInterpolatedPitch(partialTicks)
            : original.call(entity, partialTicks);
    }

    @WrapOperation(
        method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F")
    )
    private float wrapGetMaxZoom(Camera camera, float startingDistance, Operation<Float> original) {
        if (!ModThirdPersonClient.isDecoupled()) {
            return original.call(camera, startingDistance);
        }
        // In decoupled 3rd person, return 0.0F so vanilla doesn't move the camera backward
        // along only the look direction. We handle full 3D over-the-shoulder offset with
        // comprehensive anti-wallhack collision detection and push-forward in onSetupTail.
        return 0.0F;
    }

    @Inject(
        method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
        at = @At("TAIL")
    )
    private void onSetupTail(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonFront, float partialTick, CallbackInfo ci) {
        if (ModThirdPersonClient.isDecoupled() && detached && !thirdPersonFront) {
            if (level == null || entity == null) {
                return;
            }

            Vec3 eyePos = this.getPosition();
            Vector3f lookVec = this.getLookVector();
            Vector3f leftVec = this.getLeftVector();
            Vector3f upVec = this.getUpVector();

            Vec3 lookDir = new Vec3(lookVec.x(), lookVec.y(), lookVec.z());
            Vec3 rightDir = new Vec3(-leftVec.x(), -leftVec.y(), -leftVec.z());
            Vec3 upDir = new Vec3(upVec.x(), upVec.y(), upVec.z());

            double desiredDist = ModThirdPersonClient.getCameraDistance();
            double shoulderOffset = ModThirdPersonClient.config != null ? ModThirdPersonClient.config.shoulderOffset : 0.85;

            Vec3 fullOffset = rightDir.scale(shoulderOffset).subtract(lookDir.scale(desiredDist));
            double fullLength = fullOffset.length();
            if (fullLength < 1.0E-5) {
                return;
            }

            double maxAllowedDist = fullLength;

            // 1. Center raycast
            Vec3 centerTo = eyePos.add(fullOffset);
            BlockHitResult centerHit = level.clip(new ClipContext(eyePos, centerTo, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
            if (centerHit.getType() != HitResult.Type.MISS) {
                double hitDist = centerHit.getLocation().distanceTo(eyePos);
                double safeDist = Math.max(0.0, hitDist - 0.15);
                if (safeDist < maxAllowedDist) {
                    maxAllowedDist = safeDist;
                }
            }

            // 2. 8 Corner raycasts covering camera viewport / near plane
            double offsetRadius = 0.15;
            for (int i = 0; i < 8; i++) {
                double sx = ((i & 1) * 2 - 1) * offsetRadius;
                double sy = (((i >> 1) & 1) * 2 - 1) * offsetRadius;
                double sz = (((i >> 2) & 1) * 2 - 1) * offsetRadius;
                Vec3 corner = rightDir.scale(sx).add(upDir.scale(sy)).add(lookDir.scale(sz));
                Vec3 to = centerTo.add(corner);
                BlockHitResult hit = level.clip(new ClipContext(eyePos, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
                if (hit.getType() != HitResult.Type.MISS) {
                    double hitDist = hit.getLocation().distanceTo(eyePos);
                    double safeDist = Math.max(0.0, hitDist - 0.15);
                    if (safeDist < maxAllowedDist) {
                        maxAllowedDist = safeDist;
                    }
                }
            }

            // 3. 4 Cardinal edge rays (left, right, up, down)
            Vec3[] cardinalOffsets = new Vec3[] {
                rightDir.scale(offsetRadius),
                rightDir.scale(-offsetRadius),
                upDir.scale(offsetRadius),
                upDir.scale(-offsetRadius)
            };
            for (Vec3 card : cardinalOffsets) {
                Vec3 to = centerTo.add(card);
                BlockHitResult hit = level.clip(new ClipContext(eyePos, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
                if (hit.getType() != HitResult.Type.MISS) {
                    double hitDist = hit.getLocation().distanceTo(eyePos);
                    double safeDist = Math.max(0.0, hitDist - 0.15);
                    if (safeDist < maxAllowedDist) {
                        maxAllowedDist = safeDist;
                    }
                }
            }

            // Push camera forward along 3D ray towards eye position
            double ratio = Math.min(1.0, maxAllowedDist / fullLength);
            Vec3 camPos = eyePos.add(fullOffset.scale(ratio));

            // 4. Bounding box safety check: push forward if camera intersects any block collision shape
            if (level instanceof CollisionGetter cg) {
                double boxRadius = 0.12;
                AABB box = new AABB(
                    camPos.x - boxRadius, camPos.y - boxRadius, camPos.z - boxRadius,
                    camPos.x + boxRadius, camPos.y + boxRadius, camPos.z + boxRadius
                );
                int maxSteps = 20;
                while (!cg.noBlockCollision(entity, box) && ratio > 0.0 && maxSteps-- > 0) {
                    ratio = Math.max(0.0, ratio - 0.05);
                    camPos = eyePos.add(fullOffset.scale(ratio));
                    box = new AABB(
                        camPos.x - boxRadius, camPos.y - boxRadius, camPos.z - boxRadius,
                        camPos.x + boxRadius, camPos.y + boxRadius, camPos.z + boxRadius
                    );
                }
            }

            this.setPosition(camPos);
        }
    }
}
