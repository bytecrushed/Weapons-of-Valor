package com.bycrushed.weaponsofvalor.event;

import com.bycrushed.weaponsofvalor.WeaponsofValor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class ModSprintSpeedHandler {
    public static final ResourceLocation SPRINT_BOOST_ID = ResourceLocation.fromNamespaceAndPath(WeaponsofValor.MODID, "sprint_speedboost");
    public static final double SPRINT_BOOST_AMOUNT = 0.05;
    private static final AttributeModifier SPRINT_BOOST_MODIFIER = new AttributeModifier(
            SPRINT_BOOST_ID,
            SPRINT_BOOST_AMOUNT,
            AttributeModifier.Operation.ADD_VALUE
    );

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        updateSprintBoost(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        resetBaseSpeed(event.getEntity());
        updateSprintBoost(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        resetBaseSpeed(event.getEntity());
        updateSprintBoost(event.getEntity());
    }

    public static void resetBaseSpeed(Player player) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getBaseValue() > 0.101) {
            speed.setBaseValue(0.1);
        }
    }

    public static void updateSprintBoost(Player player) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }

        if (speed.getBaseValue() > 0.101) {
            speed.setBaseValue(0.1);
        }

        boolean sprinting = player.isSprinting();
        boolean hasModifier = speed.hasModifier(SPRINT_BOOST_ID);

        if (sprinting && !hasModifier) {
            speed.addTransientModifier(SPRINT_BOOST_MODIFIER);
        } else if (!sprinting && hasModifier) {
            speed.removeModifier(SPRINT_BOOST_ID);
        }
    }
}
