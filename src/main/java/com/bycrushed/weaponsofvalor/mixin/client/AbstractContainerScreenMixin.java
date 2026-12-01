package com.bycrushed.weaponsofvalor.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Unique
    private static final ResourceLocation SWORD_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot/sword");

    @Inject(
        method = "renderSlot",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/Slot;getNoItemIcon()Lcom/mojang/datafixers/util/Pair;"
        )
    )
    private void weaponsofvalor$renderContainerSlotOneSword(GuiGraphics guiGraphics, Slot slot, CallbackInfo ci) {
        Slot actualSlot = slot;
        if (slot.getClass().getSimpleName().equals("SlotWrapper")) {
            try {
                Field targetField = slot.getClass().getDeclaredField("target");
                targetField.setAccessible(true);
                actualSlot = (Slot) targetField.get(slot);
            } catch (Exception ignored) {
            }
        }

        if (actualSlot != null && actualSlot.container instanceof Inventory && actualSlot.getContainerSlot() == 0 && slot.getItem().isEmpty()) {
            RenderSystem.enableBlend();
            guiGraphics.blitSprite(SWORD_SLOT_SPRITE, slot.x, slot.y, 16, 16);
        }
    }
}
