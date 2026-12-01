package com.bycrushed.weaponsofvalor.mixin.client;

import com.bycrushed.weaponsofvalor.item.ModWeaponItem;
import com.bycrushed.weaponsofvalor.item.WeaponClass;
import com.bycrushed.weaponsofvalor.item.WeaponDefinition;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.client.events.engine.RenderEngine;
import yesman.epicfight.client.renderer.patched.item.RenderItemBase;

import java.util.EnumMap;
import java.util.Map;

@Mixin(value = RenderEngine.class, remap = false)
public class RenderEngineMixin {

    private static final Map<WeaponClass, RenderItemBase> WOV$FALLBACK_RENDERERS = new EnumMap<>(WeaponClass.class);

    @Inject(method = "getItemRenderer", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$noShieldRenderer(ItemStack stack, CallbackInfoReturnable<RenderItemBase> cir) {
        if (stack != null && stack.getItem() instanceof net.minecraft.world.item.ShieldItem) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "getItemRenderer", at = @At("RETURN"), cancellable = true)
    private void weaponsofvalor$ensureWeaponTrail(ItemStack stack, CallbackInfoReturnable<RenderItemBase> cir) {
        RenderItemBase current = cir.getReturnValue();
        if ((current == null || current.trailInfo() == null) && stack.getItem() instanceof ModWeaponItem weaponItem) {
            WeaponDefinition def = weaponItem.getDefinition();
            WeaponClass wClass = def != null ? def.weaponClass() : WeaponClass.SWORD;
            RenderItemBase fallback = WOV$FALLBACK_RENDERERS.computeIfAbsent(wClass, RenderEngineMixin::weaponsofvalor$createFallbackRenderer);
            cir.setReturnValue(fallback);
        }
    }

    private static RenderItemBase weaponsofvalor$createFallbackRenderer(WeaponClass weaponClass) {
        JsonObject root = new JsonObject();
        JsonObject trail = new JsonObject();

        JsonArray color = new JsonArray();
        color.add(216);
        color.add(216);
        color.add(216);
        trail.add("color", color);

        JsonArray begin = new JsonArray();
        JsonArray end = new JsonArray();
        int lifetime = 4;
        int interpolations = 5;

        switch (weaponClass) {
            case GREATSWORD -> {
                begin.add(0.0); begin.add(0.0); begin.add(-0.2);
                end.add(0.0); end.add(-0.24); end.add(-2.2);
                lifetime = 6; interpolations = 4;
            }
            case DOUBLE_EDGED_SWORD -> {
                begin.add(0.0); begin.add(0.0); begin.add(-0.2);
                end.add(0.0); end.add(0.2); end.add(-1.8);
                lifetime = 4; interpolations = 4;
            }
            case THRUSTING_SWORD -> {
                begin.add(0.0); begin.add(0.0); begin.add(-0.2);
                end.add(0.0); end.add(0.0); end.add(-1.5);
                lifetime = 4; interpolations = 5;
            }
            case KATANA -> {
                begin.add(0.0); begin.add(0.0); begin.add(-0.2);
                end.add(0.0); end.add(0.4); end.add(-1.85);
                lifetime = 6; interpolations = 4;
            }
            case DAGGER -> {
                begin.add(0.0); begin.add(0.0); begin.add(-0.2);
                end.add(0.0); end.add(0.1); end.add(-1.0);
                lifetime = 4; interpolations = 4;
            }
            case HEAVY -> {
                begin.add(0.0); begin.add(-0.15); begin.add(-0.35);
                end.add(0.0); end.add(-0.15); end.add(-1.4);
                lifetime = 5; interpolations = 4;
            }
            case GAUNTLETS -> {
                begin.add(0.0); begin.add(0.0); begin.add(0.0);
                end.add(0.0); end.add(0.0); end.add(-0.6);
                lifetime = 3; interpolations = 4;
            }
            case SPEAR -> {
                begin.add(0.0); begin.add(0.2); begin.add(-0.9);
                end.add(0.0); end.add(0.25); end.add(-2.0);
                lifetime = 6; interpolations = 4;
            }
            default -> { // SWORD
                begin.add(0.0); begin.add(0.1); begin.add(-0.1);
                end.add(0.0); end.add(-0.05); end.add(-0.95);
                lifetime = 4; interpolations = 5;
            }
        }

        trail.add("begin_pos", begin);
        trail.add("end_pos", end);
        trail.addProperty("lifetime", lifetime);
        trail.addProperty("interpolations", interpolations);
        trail.addProperty("texture_path", "epicfight:textures/particle/swing_trail.png");
        trail.addProperty("particle_type", "epicfight:swing_trail");

        root.add("trail", trail);
        return new RenderItemBase(root);
    }
}
