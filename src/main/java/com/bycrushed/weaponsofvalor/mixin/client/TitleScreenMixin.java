package com.bycrushed.weaponsofvalor.mixin.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CommonButtons;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.function.BiConsumer;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    @Shadow @Nullable private SplashRenderer splash;
    @Shadow @Nullable private Component getMultiplayerDisabledReason() { return null; }
    @Shadow private void createDemoMenuOptions(int y, int rowHeight) {}

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void onInit(CallbackInfo ci) {
        ci.cancel();

        // Suppress splash text
        this.splash = null;

        int l = this.height / 4 + 48;
        if (this.minecraft != null && this.minecraft.isDemo()) {
            this.createDemoMenuOptions(l, 24);
        } else if (this.minecraft != null) {
            // Row 1: Singleplayer
            this.addRenderableWidget(
                Button.builder(Component.translatable("menu.singleplayer"), btn -> this.minecraft.setScreen(new SelectWorldScreen(this)))
                    .bounds(this.width / 2 - 100, l, 200, 20)
                    .build()
            );

            // Row 2: Multiplayer (Realms and Mods buttons are removed)
            Component disabledReason = this.getMultiplayerDisabledReason();
            boolean flag = disabledReason == null;
            Tooltip tooltip = disabledReason != null ? Tooltip.create(disabledReason) : null;
            this.addRenderableWidget(
                Button.builder(Component.translatable("menu.multiplayer"), btn -> {
                    Screen screen = this.minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this);
                    this.minecraft.setScreen(screen);
                }).bounds(this.width / 2 - 100, l + 24, 200, 20).tooltip(tooltip).build()
            ).active = flag;
        }

        if (this.minecraft != null) {
            // Row 3: Options & Quit, flanked by Language and Accessibility icons
            SpriteIconButton langBtn = this.addRenderableWidget(
                CommonButtons.language(
                    20, btn -> this.minecraft.setScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager())), true
                )
            );
            langBtn.setPosition(this.width / 2 - 124, l + 48);

            this.addRenderableWidget(
                Button.builder(Component.translatable("menu.options"), btn -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options)))
                    .bounds(this.width / 2 - 100, l + 48, 98, 20)
                    .build()
            );

            this.addRenderableWidget(
                Button.builder(Component.translatable("menu.quit"), btn -> this.minecraft.stop())
                    .bounds(this.width / 2 + 2, l + 48, 98, 20)
                    .build()
            );

            SpriteIconButton accessBtn = this.addRenderableWidget(
                CommonButtons.accessibility(
                    20, btn -> this.minecraft.setScreen(new AccessibilityOptionsScreen(this, this.minecraft.options)), true
                )
            );
            accessBtn.setPosition(this.width / 2 + 104, l + 48);
        }

        // Note: PlainTextButton for copyright text is not added, removing the bottom-right copyright button
    }

    @Inject(method = "realmsNotificationsEnabled", at = @At("HEAD"), cancellable = true)
    private void disableRealmsNotifications(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/neoforged/neoforge/internal/BrandingControl;forEachLine(ZZLjava/util/function/BiConsumer;)V"
        )
    )
    private void suppressBrandingLines(boolean includeMC, boolean reverse, BiConsumer<Integer, String> lineConsumer) {
        // Suppress bottom-left branding text (Minecraft version, NeoForge version, mods count)
    }

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/neoforged/neoforge/internal/BrandingControl;forEachAboveCopyrightLine(Ljava/util/function/BiConsumer;)V"
        )
    )
    private void suppressAboveCopyrightLine(BiConsumer<Integer, String> lineConsumer) {
        // Suppress bottom-right above-copyright status lines
    }

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/neoforged/neoforge/client/ClientHooks;renderMainMenu(Lnet/minecraft/client/gui/screens/TitleScreen;Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;III)V"
        )
    )
    private void suppressClientHooksWarning(TitleScreen gui, GuiGraphics guiGraphics, Font font, int width, int height, int alpha) {
        // Suppress Forge snapshot warning text
    }

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/SplashRenderer;render(Lnet/minecraft/client/gui/GuiGraphics;ILnet/minecraft/client/gui/Font;I)V"
        )
    )
    private void suppressSplashRender(SplashRenderer instance, GuiGraphics guiGraphics, int width, Font font, int alpha) {
        // Suppress splash text rendering
    }
}
