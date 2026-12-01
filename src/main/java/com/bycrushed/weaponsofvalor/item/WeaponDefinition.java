package com.bycrushed.weaponsofvalor.item;

import java.util.List;

public record WeaponDefinition(
        String id,
        String displayName,
        WeaponClass weaponClass,
        double damage,
        double speed,
        double knockback,
        int targets,
        int durability,
        double healthModifier,
        OnHitEffect onHitEffect
) {
    public WeaponDefinition(
            String id,
            String displayName,
            WeaponClass weaponClass,
            double damage,
            double speed,
            double knockback,
            int targets,
            int durability
    ) {
        this(id, displayName, weaponClass, damage, speed, knockback, targets, durability, 0.0, OnHitEffect.NONE);
    }

    public WeaponDefinition(
            String id,
            String displayName,
            WeaponClass weaponClass,
            double damage,
            double speed,
            double knockback,
            int durability
    ) {
        this(id, displayName, weaponClass, damage, speed, knockback, 10, durability, 0.0, OnHitEffect.NONE);
    }

    public boolean isSpecial() {
        return false;
    }

    public static final List<WeaponDefinition> ROSTER = List.of(
            new WeaponDefinition("battleaxe", "Battleaxe", WeaponClass.HEAVY, 10.8, 2.0, 0.8, 10, 880, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("glaive", "Glaive", WeaponClass.HEAVY, 7.2, 2.0, 0.8, 10, 800, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("tomahawk", "Tomahawk", WeaponClass.HEAVY, 7.2, 2.0, 0.5, 10, 600, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("dagger", "Dagger", WeaponClass.DAGGER, 5.4, 2.0, 0.4, 10, 520, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("knife", "Knife", WeaponClass.DAGGER, 4.5, 2.0, 0.3, 10, 440, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("quillon", "Quillon", WeaponClass.THRUSTING_SWORD, 4.5, 2.0, 0.4, 10, 520, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("greatsword", "Greatsword", WeaponClass.GREATSWORD, 12.6, 2.0, 1.0, 10, 960, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("claymore", "Claymore", WeaponClass.GREATSWORD, 14.4, 2.0, 1.1, 10, 1040, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("executioner_sword", "Executioner Sword", WeaponClass.GREATSWORD, 17.1, 2.0, 1.0, 10, 1120, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("vanguard_sword", "Vanguard Sword", WeaponClass.DOUBLE_EDGED_SWORD, 13.5, 2.0, 1.0, 10, 960, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("katana", "Katana", WeaponClass.KATANA, 6.3, 2.0, 0.6, 10, 680, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("ninjato", "Ninjato", WeaponClass.KATANA, 5.4, 2.0, 0.5, 10, 640, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("odachi", "Odachi", WeaponClass.KATANA, 9.9, 2.0, 1.0, 10, 880, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("longsword", "Longsword", WeaponClass.DOUBLE_EDGED_SWORD, 6.3, 2.0, 0.7, 10, 800, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("machete", "Machete", WeaponClass.DAGGER, 9.0, 2.0, 0.8, 10, 800, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("scimitar", "Scimitar", WeaponClass.SWORD, 6.3, 2.0, 0.6, 10, 760, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("lance", "Lance", WeaponClass.SPEAR, 9.9, 2.0, 1.1, 10, 840, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("quarterstaff", "Quarterstaff", WeaponClass.SPEAR, 4.5, 2.0, 0.6, 10, 640, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("staff", "Staff", WeaponClass.SPEAR, 5.4, 2.0, 0.7, 10, 640, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("cutlass", "Cutlass", WeaponClass.SWORD, 6.3, 2.0, 0.5, 10, 680, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("gladius", "Gladius", WeaponClass.DOUBLE_EDGED_SWORD, 7.2, 2.0, 0.6, 10, 680, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("rapier", "Rapier", WeaponClass.THRUSTING_SWORD, 5.4, 2.0, 0.3, 10, 600, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("saber", "Saber", WeaponClass.THRUSTING_SWORD, 6.3, 2.0, 0.4, 10, 680, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("sickle", "Sickle", WeaponClass.SWORD, 5.4, 2.0, 0.4, 10, 600, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("heavy_gauntlets", "Heavy Gauntlets", WeaponClass.GAUNTLETS, 5.4, 2.0, 0.6, 10, 720, 0.0, OnHitEffect.NONE),
            new WeaponDefinition("duelist_gauntlets", "Duelist Gauntlets", WeaponClass.GAUNTLETS, 3.6, 2.0, 0.3, 10, 600, 0.0, OnHitEffect.NONE)
    );
}
