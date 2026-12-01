package com.bycrushed.weaponsofvalor.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

public class ModAdvancementSuppressionHandler {

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        try {
            event.getServer().getGameRules().getRule(GameRules.RULE_ANNOUNCE_ADVANCEMENTS).set(false, event.getServer());
        } catch (Throwable ignored) {}
    }

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        try {
            if (event.getLevel() instanceof ServerLevel serverLevel) {
                serverLevel.getGameRules().getRule(GameRules.RULE_ANNOUNCE_ADVANCEMENTS).set(false, serverLevel.getServer());
            }
        } catch (Throwable ignored) {}
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        try {
            if (event.getEntity().level() instanceof ServerLevel serverLevel) {
                serverLevel.getGameRules().getRule(GameRules.RULE_ANNOUNCE_ADVANCEMENTS).set(false, serverLevel.getServer());
            }
        } catch (Throwable ignored) {}
    }
}
