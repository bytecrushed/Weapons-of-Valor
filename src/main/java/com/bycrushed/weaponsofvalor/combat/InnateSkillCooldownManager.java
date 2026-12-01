package com.bycrushed.weaponsofvalor.combat;

import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InnateSkillCooldownManager {

    /**
     * Cooldown in ticks: 5 seconds * 20 ticks per second = 100 ticks.
     */
    public static final int COOLDOWN_TICKS = 100;

    private static final Map<UUID, Long> LAST_CAST_TICK = new ConcurrentHashMap<>();

    /**
     * Checks if the player is currently within the 5-second innate skill cooldown.
     */
    public static boolean isOnCooldown(Player player) {
        if (player == null || player.level() == null) {
            return false;
        }
        Long lastCast = LAST_CAST_TICK.get(player.getUUID());
        if (lastCast == null) {
            return false;
        }
        long currentTick = player.level().getGameTime();
        long elapsed = currentTick - lastCast;
        return elapsed >= 0 && elapsed < COOLDOWN_TICKS;
    }

    /**
     * Records the execution of an innate skill, starting the 5-second cooldown.
     */
    public static void recordUse(Player player) {
        if (player == null || player.level() == null) {
            return;
        }
        LAST_CAST_TICK.put(player.getUUID(), player.level().getGameTime());
    }

    /**
     * Returns the remaining cooldown ticks, or 0 if ready.
     */
    public static long getRemainingTicks(Player player) {
        if (player == null || player.level() == null) {
            return 0;
        }
        Long lastCast = LAST_CAST_TICK.get(player.getUUID());
        if (lastCast == null) {
            return 0;
        }
        long elapsed = player.level().getGameTime() - lastCast;
        if (elapsed < 0 || elapsed >= COOLDOWN_TICKS) {
            return 0;
        }
        return COOLDOWN_TICKS - elapsed;
    }

    /**
     * Resets cooldown for a specific player (e.g. on respawn or disconnect).
     */
    public static void reset(Player player) {
        if (player != null) {
            LAST_CAST_TICK.remove(player.getUUID());
        }
    }

    /**
     * Clears all stored cooldown records.
     */
    public static void clear() {
        LAST_CAST_TICK.clear();
    }
}
