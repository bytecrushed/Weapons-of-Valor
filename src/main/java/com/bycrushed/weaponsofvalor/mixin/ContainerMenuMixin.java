package com.bycrushed.weaponsofvalor.mixin;

import com.bycrushed.weaponsofvalor.item.ModWeaponHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class ContainerMenuMixin {
    @Shadow @Final public NonNullList<Slot> slots;
    @Shadow public abstract Slot getSlot(int slotId);

    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void weaponsofvalor$preventNonWeaponSwapToSlotZero(int slotId, int button, ClickType clickType, Player player, CallbackInfo ci) {
        if (clickType == ClickType.SWAP && button == 0) {
            if (slotId >= 0 && slotId < this.slots.size()) {
                Slot slot = this.getSlot(slotId);
                ItemStack stack = slot.getItem();
                if (!stack.isEmpty() && !ModWeaponHelper.isWeapon(stack)) {
                    ci.cancel();
                }
            }
        }
    }
}
