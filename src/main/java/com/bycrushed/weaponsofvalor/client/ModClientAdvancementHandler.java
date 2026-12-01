package com.bycrushed.weaponsofvalor.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ToastAddEvent;

import java.util.ArrayList;
import java.util.Locale;

public class ModClientAdvancementHandler {

    private static boolean unbound = false;

    public static void init() {
        unbindKey();
    }

    private static void unbindKey() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.options != null && mc.options.keyAdvancements != null) {
                mc.options.keyAdvancements.setKey(InputConstants.UNKNOWN);
                KeyMapping.resetMapping();
                unbound = true;
            }
        } catch (Throwable ignored) {}
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!unbound) {
            unbindKey();
        }

        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.options != null && mc.options.keyAdvancements != null) {
                while (mc.options.keyAdvancements.consumeClick()) {}
            }
        } catch (Throwable ignored) {}
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.options != null && mc.options.keyAdvancements != null) {
                if (mc.options.keyAdvancements.matches(event.getKey(), event.getScanCode())) {
                    while (mc.options.keyAdvancements.consumeClick()) {}
                }
            }
        } catch (Throwable ignored) {}
    }

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (event.getScreen() instanceof AdvancementsScreen) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof PauseScreen) {
            for (GuiEventListener listener : new ArrayList<>(event.getListenersList())) {
                if (listener instanceof AbstractWidget widget) {
                    Component message = widget.getMessage();
                    if (message != null) {
                        boolean isAdvancement = false;
                        if (message.getContents() instanceof TranslatableContents tc) {
                            if ("gui.advancements".equals(tc.getKey())) {
                                isAdvancement = true;
                            }
                        }
                        String text = message.getString().toLowerCase(Locale.ROOT);
                        if ("advancements".equals(text) || "gui.advancements".equals(text)) {
                            isAdvancement = true;
                        }

                        if (isAdvancement) {
                            widget.visible = false;
                            widget.active = false;
                            event.removeListener(widget);
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onToastAdd(ToastAddEvent event) {
        if (event.getToast() instanceof AdvancementToast) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onClientChatReceived(ClientChatReceivedEvent event) {
        Component message = event.getMessage();
        if (message != null) {
            if (message.getContents() instanceof TranslatableContents tc) {
                if (tc.getKey().startsWith("chat.type.advancement")) {
                    event.setCanceled(true);
                    return;
                }
            }
            String text = message.getString().toLowerCase(Locale.ROOT);
            if (text.contains("has made the advancement") ||
                text.contains("has completed the challenge") ||
                text.contains("has reached the goal")) {
                event.setCanceled(true);
            }
        }
    }
}
