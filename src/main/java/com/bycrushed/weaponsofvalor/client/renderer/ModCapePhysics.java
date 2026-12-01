package com.bycrushed.weaponsofvalor.client.renderer;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public final class ModCapePhysics {
    public static void applyCapeRotation(Player player, GeoBone bone, float partialTick) {
        double dx = Mth.lerp(partialTick, player.xCloakO, player.xCloak) - Mth.lerp(partialTick, player.xo, player.getX());
        double dy = Mth.lerp(partialTick, player.yCloakO, player.yCloak) - Mth.lerp(partialTick, player.yo, player.getY());
        double dz = Mth.lerp(partialTick, player.zCloakO, player.zCloak) - Mth.lerp(partialTick, player.zo, player.getZ());
        float bodyRot = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
        float walkBob = Mth.lerp(partialTick, player.oBob, player.bob);
        float walkDist = Mth.lerp(partialTick, player.walkDistO, player.walkDist);
        float[] motion = computeCapeMotion(dx, dy, dz, bodyRot, walkBob, walkDist);
        CapeRotation rot = computeCapeRotation(motion[0], motion[1], motion[2]);
        bone.updateRotation(rot.rotX(), rot.rotY(), rot.rotZ());
    }

    public static <T extends Item & software.bernie.geckolib.animatable.GeoItem> void setFrontLegCapeAngle(GeoArmorRenderer<T> renderer, GeoBone bone) {
        GeoBone leftLegBone = renderer.getLeftLegBone(renderer.getGeoModel());
        GeoBone rightLegBone = renderer.getRightLegBone(renderer.getGeoModel());
        if (leftLegBone == null || rightLegBone == null) {
            return;
        }
        bone.setRotX(computeFrontCapeAngle(leftLegBone.getRotX(), rightLegBone.getRotX()));
    }

    public static void applyBraidRotation(Player player, GeoBone braid, float partialTick) {
        applyCapeRotation(player, braid, partialTick);
        braid.setRotX(computeBraidAngle(braid.getRotX(), player.getXRot(), player.isCrouching()));
    }

    public static CapeRotation computeCapeRotation(float flap, float lean, float lean2) {
        float rotX = (float) (-Math.toRadians(6.0f + lean / 2.0f + flap));
        float rotY = (float) Math.toRadians(lean2 / 2.0f);
        float rotZ = (float) Math.toRadians(lean2 / 2.0f);
        return new CapeRotation(rotX, rotY, rotZ);
    }

    public static float[] computeCapeMotion(double dx, double dy, double dz, float bodyRotDeg, float walkBob, float walkDist) {
        double sinRot = Math.sin(bodyRotDeg * (Math.PI / 180.0));
        double cosRot = -Math.cos(bodyRotDeg * (Math.PI / 180.0));
        float flap = clamp((float) dy * 10.0f, -6.0f, 32.0f);
        float lean = clamp((float) (dx * sinRot + dz * cosRot) * 100.0f, 0.0f, 150.0f);
        float lean2 = clamp((float) (dx * cosRot - dz * sinRot) * 100.0f, -20.0f, 20.0f);
        flap += (float) Math.sin(walkDist * 6.0f) * 32.0f * walkBob;
        return new float[]{flap, lean, lean2};
    }

    public static float computeFrontCapeAngle(float leftLegRotX, float rightLegRotX) {
        float legRot = Math.min(leftLegRotX, rightLegRotX);
        return Math.min(legRot, 0.0f) * -1.2f;
    }

    public static float computeBraidAngle(float capeRotX, float headPitchDegrees, boolean isCrouching) {
        if (headPitchDegrees > 60.0f) {
            return 0.0f;
        }
        if (headPitchDegrees < -25.0f) {
            return (float) Math.toRadians(headPitchDegrees);
        }
        if (isCrouching) {
            return capeRotX + 25.0f;
        }
        return capeRotX;
    }

    private static float clamp(float value, float min, float max) {
        return Math.min(Math.max(value, min), max);
    }

    private ModCapePhysics() {
    }

    public record CapeRotation(float rotX, float rotY, float rotZ) {
    }
}
