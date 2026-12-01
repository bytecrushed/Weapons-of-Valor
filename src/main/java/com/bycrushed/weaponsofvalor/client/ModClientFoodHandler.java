package com.bycrushed.weaponsofvalor.client;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

public class ModClientFoodHandler {

    @SubscribeEvent
    public static void onRenderGuiLayer(RenderGuiLayerEvent.Pre event) {
        if (VanillaGuiLayers.FOOD_LEVEL.equals(event.getName())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food != null) {
            int nutrition = food.nutrition();
            if (nutrition > 0) {
                float hearts = nutrition / 2.0f;
                String heartStr = (hearts == (int) hearts) ? String.valueOf((int) hearts) : String.valueOf(hearts);
                event.getToolTip().add(Component.literal("§c❤ +" + nutrition + " Health over 3s §7(" + heartStr + " Hearts)"));
            }
        }
    }
}
