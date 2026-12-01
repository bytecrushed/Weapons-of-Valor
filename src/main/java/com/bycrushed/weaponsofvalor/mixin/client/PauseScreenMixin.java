package com.bycrushed.weaponsofvalor.mixin.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.ShareToLanScreen;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {

    @Shadow @Nullable private Button disconnectButton;
    @Shadow protected abstract void onDisconnect();

    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "createPauseMenu", at = @At("HEAD"), cancellable = true)
    private void onCreatePauseMenu(CallbackInfo ci) {
        ci.cancel();

        GridLayout gridlayout = new GridLayout();
        gridlayout.defaultCellSetting().padding(4, 4, 4, 0);
        GridLayout.RowHelper rowHelper = gridlayout.createRowHelper(2);

        // Row 1: Back to Game (98) & Save and Quit (98)
        rowHelper.addChild(
            Button.builder(Component.translatable("menu.returnToGame"), btn -> {
                if (this.minecraft != null) {
                    this.minecraft.setScreen(null);
                    this.minecraft.mouseHandler.grabMouse();
                }
            }).width(98).build(), 1, gridlayout.newCellSettings().paddingTop(50)
        );

        Component disconnectText = (this.minecraft != null && this.minecraft.isLocalServer())
            ? Component.literal("Save and Quit")
            : CommonComponents.GUI_DISCONNECT;

        this.disconnectButton = rowHelper.addChild(
            Button.builder(disconnectText, btn -> {
                btn.active = false;
                if (this.minecraft != null) {
                    this.minecraft.getReportingContext().draftReportHandled(this.minecraft, this, this::onDisconnect, true);
                }
            }).width(98).build(), 1, gridlayout.newCellSettings().paddingTop(50)
        );

        // Row 2: Advancements (full width 204)
        rowHelper.addChild(
            Button.builder(Component.translatable("gui.advancements"), btn -> {
                if (this.minecraft != null && this.minecraft.player != null) {
                    this.minecraft.setScreen(new AdvancementsScreen(this.minecraft.player.connection.getAdvancements(), this));
                }
            }).width(204).build(), 2
        );

        // Row 3: Inventory (full width 204)
        rowHelper.addChild(
            Button.builder(Component.translatable("key.inventory"), btn -> {
                if (this.minecraft != null && this.minecraft.player != null) {
                    this.minecraft.setScreen(null);
                    this.minecraft.execute(() -> {
                        if (this.minecraft.player != null) {
                            if (this.minecraft.gameMode != null && this.minecraft.gameMode.isServerControlledInventory()) {
                                this.minecraft.player.sendOpenInventory();
                            } else if (this.minecraft.gameMode != null && this.minecraft.gameMode.hasInfiniteItems()) {
                                this.minecraft.setScreen(new CreativeModeInventoryScreen(
                                    this.minecraft.player,
                                    this.minecraft.player.connection.enabledFeatures(),
                                    this.minecraft.options.operatorItemsTab().get()
                                ));
                            } else {
                                this.minecraft.setScreen(new InventoryScreen(this.minecraft.player));
                            }
                        }
                    });
                }
            }).width(204).build(), 2
        );

        // Row 4: Options (full width 204)
        rowHelper.addChild(
            Button.builder(Component.translatable("menu.options"), btn -> {
                if (this.minecraft != null) {
                    this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options));
                }
            }).width(204).build(), 2
        );

        // Row 5: Mods & Open to LAN / Player Reporting (width 98 each)
        rowHelper.addChild(
            Button.builder(Component.translatable("fml.menu.mods"), btn -> {
                if (this.minecraft != null) {
                    this.minecraft.setScreen(new net.neoforged.neoforge.client.gui.ModListScreen(this));
                }
            }).width(98).build(), 1
        );

        if (this.minecraft != null && this.minecraft.hasSingleplayerServer() && !this.minecraft.getSingleplayerServer().isPublished()) {
            rowHelper.addChild(
                Button.builder(Component.translatable("menu.shareToLan"), btn -> {
                    this.minecraft.setScreen(new ShareToLanScreen(this));
                }).width(98).build(), 1
            );
        } else {
            rowHelper.addChild(
                Button.builder(Component.translatable("menu.playerReporting"), btn -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new SocialInteractionsScreen(this));
                    }
                }).width(98).build(), 1
            );
        }

        gridlayout.arrangeElements();
        FrameLayout.alignInRectangle(gridlayout, 0, 0, this.width, this.height, 0.5F, 0.25F);
        gridlayout.visitWidgets(this::addRenderableWidget);
    }
}
