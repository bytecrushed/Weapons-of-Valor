package com.bycrushed.weaponsofvalor.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {

    @Unique
    private static final ResourceLocation SWORD_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot/sword");

    @Inject(method = "renderSlot", at = @At("HEAD"))
    private void weaponsofvalor$renderHotbarSlotOneSword(
        GuiGraphics guiGraphics,
        int x,
        int y,
        DeltaTracker deltaTracker,
        Player player,
        ItemStack stack,
        int seed,
        CallbackInfo ci
    ) {
        if (seed == 1 && stack.isEmpty()) {
            RenderSystem.enableBlend();
            guiGraphics.blitSprite(SWORD_SLOT_SPRITE, x, y, 16, 16);
        }
    }
}
