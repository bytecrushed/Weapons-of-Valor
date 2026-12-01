package com.bycrushed.weaponsofvalor.client.particle;

import com.bycrushed.weaponsofvalor.WeaponsofValor;
import com.bycrushed.weaponsofvalor.item.ModWeaponItem;
import com.bycrushed.weaponsofvalor.item.WeaponDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.joml.Vector3f;

public class ModWeaponParticleHandler {
    private static final RandomSource RANDOM = RandomSource.create();

    // Multi-shade dust particles
    // Infernal
    public static final DustParticleOptions INFERNAL_AMBER = new DustParticleOptions(new Vector3f(1.0f, 0.45f, 0.05f), 1.2f);
    public static final DustParticleOptions INFERNAL_CRIMSON = new DustParticleOptions(new Vector3f(0.85f, 0.12f, 0.02f), 1.0f);

    // Glacial
    public static final DustParticleOptions GLACIAL_CYAN = new DustParticleOptions(new Vector3f(0.40f, 0.85f, 1.0f), 1.2f);
    public static final DustParticleOptions GLACIAL_DEEP_BLUE = new DustParticleOptions(new Vector3f(0.12f, 0.45f, 0.95f), 1.0f);
    public static final DustParticleOptions GLACIAL_ICE_WHITE = new DustParticleOptions(new Vector3f(0.85f, 0.95f, 1.0f), 0.85f);

    // Venomous
    public static final DustParticleOptions VENOM_LIME = new DustParticleOptions(new Vector3f(0.42f, 0.98f, 0.15f), 1.2f);
    public static final DustParticleOptions VENOM_EMERALD = new DustParticleOptions(new Vector3f(0.08f, 0.62f, 0.12f), 1.0f);
    public static final DustParticleOptions VENOM_DARK = new DustParticleOptions(new Vector3f(0.18f, 0.40f, 0.05f), 0.85f);

    // Holy
    public static final DustParticleOptions HOLY_WHITE = new DustParticleOptions(new Vector3f(1.0f, 1.0f, 1.0f), 1.3f);
    public static final DustParticleOptions HOLY_IVORY = new DustParticleOptions(new Vector3f(1.0f, 0.92f, 0.72f), 1.0f);
    public static final DustParticleOptions HOLY_PLATINUM = new DustParticleOptions(new Vector3f(0.92f, 0.96f, 1.0f), 0.9f);

    // Cursed
    public static final DustParticleOptions CURSED_VOID_PURPLE = new DustParticleOptions(new Vector3f(0.52f, 0.05f, 0.88f), 1.3f);
    public static final DustParticleOptions CURSED_MAGENTA = new DustParticleOptions(new Vector3f(0.82f, 0.12f, 0.62f), 1.0f);
    public static final DustParticleOptions CURSED_ABYSS = new DustParticleOptions(new Vector3f(0.22f, 0.02f, 0.42f), 0.85f);

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) {
            return;
        }

        for (Player player : mc.level.players()) {
            if (player == null || !player.isAlive()) {
                continue;
            }
            handleAmbientHeldParticles(player);
        }
    }

    private static void handleAmbientHeldParticles(Player player) {
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof ModWeaponItem weapon)) {
            return;
        }

        WeaponDefinition def = weapon.getDefinition();
        if (!def.isSpecial()) {
            return;
        }

        // Spawn particles in a thin aura / mist spread all around the player
        if (RANDOM.nextFloat() > 0.60f) {
            return;
        }

        double angle = RANDOM.nextDouble() * 2.0 * Math.PI;
        double radius = 0.35 + RANDOM.nextDouble() * 0.95; // 0.35 to 1.3 blocks around player
        double px = player.getX() + Math.cos(angle) * radius;
        double py = player.getY() + 0.15 + RANDOM.nextDouble() * (player.getBbHeight() + 0.25); // feet to head height
        double pz = player.getZ() + Math.sin(angle) * radius;

        // Gentle outward and upward mist drift
        double vx = Math.cos(angle) * 0.006 + (RANDOM.nextDouble() - 0.5) * 0.008;
        double vy = 0.008 + RANDOM.nextDouble() * 0.012;
        double vz = Math.sin(angle) * 0.006 + (RANDOM.nextDouble() - 0.5) * 0.008;

        String id = def.id();
        if (id.startsWith("infernal_")) {
            spawnLayeredInfernalAmbient(player.level(), px, py, pz, vx, vy, vz);
        } else if (id.startsWith("glacial_")) {
            spawnLayeredGlacialAmbient(player.level(), px, py, pz, vx, vy, vz);
        } else if (id.startsWith("venomous_")) {
            spawnLayeredVenomousAmbient(player.level(), px, py, pz, vx, vy, vz);
        } else if (id.startsWith("holy_")) {
            spawnLayeredHolyAmbient(player.level(), px, py, pz, vx, vy, vz);
        } else if (id.startsWith("cursed_")) {
            spawnLayeredCursedAmbient(player.level(), px, py, pz, vx, vy, vz);
        }
    }

    private static void spawnLayeredInfernalAmbient(net.minecraft.world.level.Level level, double x, double y, double z, double vx, double vy, double vz) {
        float r = RANDOM.nextFloat();
        if (r < 0.40f) {
            level.addParticle(ParticleTypes.FLAME, x, y, z, vx, vy, vz);
        } else if (r < 0.70f) {
            level.addParticle(INFERNAL_AMBER, x, y, z, vx, vy, vz);
        } else if (r < 0.90f) {
            level.addParticle(INFERNAL_CRIMSON, x, y, z, vx, vy, vz);
        } else {
            level.addParticle(ParticleTypes.SMOKE, x, y, z, vx * 0.5, vy * 0.5, vz * 0.5);
        }
    }

    private static void spawnLayeredGlacialAmbient(net.minecraft.world.level.Level level, double x, double y, double z, double vx, double vy, double vz) {
        float r = RANDOM.nextFloat();
        if (r < 0.35f) {
            level.addParticle(ParticleTypes.SNOWFLAKE, x, y, z, vx, vy, vz);
        } else if (r < 0.65f) {
            level.addParticle(GLACIAL_CYAN, x, y, z, vx, vy, vz);
        } else if (r < 0.85f) {
            level.addParticle(GLACIAL_DEEP_BLUE, x, y, z, vx, vy, vz);
        } else {
            level.addParticle(GLACIAL_ICE_WHITE, x, y, z, vx, vy, vz);
        }
    }

    private static void spawnLayeredVenomousAmbient(net.minecraft.world.level.Level level, double x, double y, double z, double vx, double vy, double vz) {
        float r = RANDOM.nextFloat();
        if (r < 0.45f) {
            level.addParticle(VENOM_LIME, x, y, z, vx, vy, vz);
        } else if (r < 0.75f) {
            level.addParticle(VENOM_EMERALD, x, y, z, vx, vy, vz);
        } else if (r < 0.90f) {
            level.addParticle(VENOM_DARK, x, y, z, vx, vy, vz);
        } else {
            level.addParticle(ParticleTypes.ITEM_SLIME, x, y, z, vx * 0.5, vy * 0.5, vz * 0.5);
        }
    }

    private static void spawnLayeredHolyAmbient(net.minecraft.world.level.Level level, double x, double y, double z, double vx, double vy, double vz) {
        float r = RANDOM.nextFloat();
        if (r < 0.35f) {
            level.addParticle(ParticleTypes.END_ROD, x, y, z, vx * 0.3, vy * 0.5, vz * 0.3);
        } else if (r < 0.65f) {
            level.addParticle(HOLY_WHITE, x, y, z, vx, vy, vz);
        } else if (r < 0.85f) {
            level.addParticle(HOLY_IVORY, x, y, z, vx, vy, vz);
        } else {
            level.addParticle(HOLY_PLATINUM, x, y, z, vx, vy, vz);
        }
    }

    private static void spawnLayeredCursedAmbient(net.minecraft.world.level.Level level, double x, double y, double z, double vx, double vy, double vz) {
        float r = RANDOM.nextFloat();
        if (r < 0.40f) {
            level.addParticle(ParticleTypes.PORTAL, x, y, z, (RANDOM.nextDouble() - 0.5) * 0.5, (RANDOM.nextDouble() - 0.5) * 0.5, (RANDOM.nextDouble() - 0.5) * 0.5);
        } else if (r < 0.70f) {
            level.addParticle(CURSED_VOID_PURPLE, x, y, z, vx, vy, vz);
        } else if (r < 0.88f) {
            level.addParticle(CURSED_MAGENTA, x, y, z, vx, vy, vz);
        } else {
            level.addParticle(CURSED_ABYSS, x, y, z, vx, vy, vz);
        }
    }

    /**
     * Spawns a multi-layered splash burst when an attack lands on a target entity.
     */
    public static void spawnOnHitSplash(LivingEntity target, WeaponDefinition def) {
        if (target == null || !def.isSpecial()) {
            return;
        }

        if (target.level() instanceof ServerLevel serverLevel) {
            double cx = target.getX();
            double cy = target.getY() + target.getBbHeight() * 0.5;
            double cz = target.getZ();

            String id = def.id();
            if (id.startsWith("infernal_")) {
                serverLevel.sendParticles(ParticleTypes.FLAME, cx, cy, cz, 14, 0.3, 0.3, 0.3, 0.12);
                serverLevel.sendParticles(INFERNAL_AMBER, cx, cy, cz, 10, 0.35, 0.35, 0.35, 0.08);
                serverLevel.sendParticles(INFERNAL_CRIMSON, cx, cy, cz, 8, 0.25, 0.25, 0.25, 0.06);
                serverLevel.sendParticles(ParticleTypes.LAVA, cx, cy, cz, 3, 0.15, 0.15, 0.15, 0.0);
            } else if (id.startsWith("glacial_")) {
                serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, cx, cy, cz, 16, 0.35, 0.35, 0.35, 0.10);
                serverLevel.sendParticles(GLACIAL_CYAN, cx, cy, cz, 12, 0.35, 0.35, 0.35, 0.08);
                serverLevel.sendParticles(GLACIAL_DEEP_BLUE, cx, cy, cz, 10, 0.25, 0.25, 0.25, 0.06);
                serverLevel.sendParticles(GLACIAL_ICE_WHITE, cx, cy, cz, 8, 0.2, 0.2, 0.2, 0.05);
            } else if (id.startsWith("venomous_")) {
                serverLevel.sendParticles(VENOM_LIME, cx, cy, cz, 16, 0.35, 0.35, 0.35, 0.10);
                serverLevel.sendParticles(VENOM_EMERALD, cx, cy, cz, 12, 0.3, 0.3, 0.3, 0.08);
                serverLevel.sendParticles(VENOM_DARK, cx, cy, cz, 8, 0.25, 0.25, 0.25, 0.05);
                serverLevel.sendParticles(ParticleTypes.ITEM_SLIME, cx, cy, cz, 8, 0.2, 0.2, 0.2, 0.08);
            } else if (id.startsWith("holy_")) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, cx, cy, cz, 12, 0.3, 0.3, 0.3, 0.12);
                serverLevel.sendParticles(HOLY_WHITE, cx, cy, cz, 14, 0.35, 0.35, 0.35, 0.10);
                serverLevel.sendParticles(HOLY_IVORY, cx, cy, cz, 10, 0.3, 0.3, 0.3, 0.08);
                serverLevel.sendParticles(HOLY_PLATINUM, cx, cy, cz, 8, 0.25, 0.25, 0.25, 0.06);
            } else if (id.startsWith("cursed_")) {
                serverLevel.sendParticles(ParticleTypes.PORTAL, cx, cy, cz, 20, 0.4, 0.4, 0.4, 0.3);
                serverLevel.sendParticles(CURSED_VOID_PURPLE, cx, cy, cz, 14, 0.35, 0.35, 0.35, 0.10);
                serverLevel.sendParticles(CURSED_MAGENTA, cx, cy, cz, 10, 0.3, 0.3, 0.3, 0.08);
                serverLevel.sendParticles(ParticleTypes.WITCH, cx, cy, cz, 6, 0.2, 0.2, 0.2, 0.05);
            }
        }
    }
}
