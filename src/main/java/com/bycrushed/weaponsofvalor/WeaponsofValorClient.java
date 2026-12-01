package com.bycrushed.weaponsofvalor;

import com.bycrushed.weaponsofvalor.client.renderer.RenderDualGlove;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import com.bycrushed.weaponsofvalor.item.ModItems;
import net.minecraft.world.item.Item;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.config.ClientConfig;
import yesman.epicfight.world.item.WeaponItem;

@Mod(value = WeaponsofValor.MODID, dist = Dist.CLIENT)
public class WeaponsofValorClient {
    public WeaponsofValorClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        container.getEventBus().addListener(WeaponsofValorClient::onClientSetup);

        EpicFightClientEventHooks.Registry.PATCHED_ITEM.registerEvent(event -> {
            event.addItemRenderer(
                    ResourceLocation.fromNamespaceAndPath(WeaponsofValor.MODID, "dual_glove"),
                    RenderDualGlove::new
            );
        });

        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.client.particle.ModWeaponParticleHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.client.ModClientFightModeHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.client.ModClientAdvancementHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.client.ModClientFoodHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.client.thirdperson.ModThirdPersonHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.client.ModClientFovHandler.class);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            com.bycrushed.weaponsofvalor.client.ModClientFightModeHandler.init();
            com.bycrushed.weaponsofvalor.client.ModClientAdvancementHandler.init();
            com.bycrushed.weaponsofvalor.client.thirdperson.ModThirdPersonHandler.init();
            if (ClientConfig.combatCategorizedItems != null) {
                ModItems.ITEMS.getEntries().forEach(entry -> {
                    Item item = entry.get();
                    if (item instanceof WeaponItem) {
                        ClientConfig.combatCategorizedItems.add(item);
                    }
                });
            }
        });
        WeaponsofValor.LOGGER.info("Weapons of Valor client setup initialized.");
    }
}
