package com.bycrushed.weaponsofvalor;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import com.bycrushed.weaponsofvalor.item.ModCreativeTabs;
import com.bycrushed.weaponsofvalor.item.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(WeaponsofValor.MODID)
public class WeaponsofValor {
    public static final String MODID = "weaponsofvalor";
    public static final Logger LOGGER = LogUtils.getLogger();

    public WeaponsofValor(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        // Register custom items and creative mode tabs
        com.bycrushed.weaponsofvalor.item.ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        com.bycrushed.weaponsofvalor.loot.ModLootModifiers.LOOT_MODIFIER_SERIALIZERS.register(modEventBus);
        com.bycrushed.weaponsofvalor.recipe.ModRecipes.RECIPE_SERIALIZERS.register(modEventBus);
        net.yonchi.refm.RapierForEpicfight.init(modEventBus);

        // Register gameplay handlers & event listeners
        modEventBus.addListener(com.bycrushed.weaponsofvalor.event.ModGameplayRestrictionHandler.ModBusHandler::onBuildCreativeTabContents);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.event.ModGameplayRestrictionHandler.GameBusHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.event.ModAxeAdjustmentHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.event.ModFightModeHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.event.ModSkillUnlockHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.event.ModLevellingHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.event.ModAdvancementSuppressionHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.event.ModFoodHealthHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.event.ModDoorInteractionHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.event.ModSprintSpeedHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.event.ModWeaponEquipHandler.class);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(com.bycrushed.weaponsofvalor.event.ModWallJumpHandler.class);

        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) -> {
            if (event.getSource().getEntity() instanceof net.minecraft.world.entity.LivingEntity attacker) {
                if (attacker instanceof net.minecraft.world.entity.player.Player player && player.getInventory().selected != 0) {
                    return;
                }
                net.minecraft.world.item.ItemStack stack = attacker.getMainHandItem();
                if (stack.getItem() instanceof com.bycrushed.weaponsofvalor.item.ModWeaponItem weaponItem) {
                    weaponItem.applyOnHitEffect(event.getEntity());
                    double kb = attacker.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_KNOCKBACK);
                    if (kb > 0.0) {
                        event.getEntity().knockback(kb * 0.5, (double) net.minecraft.util.Mth.sin(attacker.getYRot() * ((float) Math.PI / 180F)), (double) (-net.minecraft.util.Mth.cos(attacker.getYRot() * ((float) Math.PI / 180F))));
                    }
                }
            }
        });

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        com.bycrushed.weaponsofvalor.event.ModFightModeHandler.init();
        LOGGER.info("Weapons of Valor initialized with 26 combat weapons.");
    }
}
