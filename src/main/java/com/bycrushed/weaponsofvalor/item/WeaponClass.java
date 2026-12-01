package com.bycrushed.weaponsofvalor.item;

public enum WeaponClass {
    SWORD("Sword", "epicfight:sword"),
    DOUBLE_EDGED_SWORD("Double Edged Sword", "epicfight:longsword"),
    THRUSTING_SWORD("Thrusting Sword", "weaponsofvalor:thrusting_sword"),
    KATANA("Katana", "epicfight:uchigatana"),
    DAGGER("Dagger", "epicfight:dagger"),
    HEAVY("Heavy", "epicfight:axe"),
    GAUNTLETS("Gauntlets", "epicfight:fist"),
    SPEAR("Spear", "epicfight:spear"),
    GREATSWORD("Greatsword", "epicfight:greatsword");

    private final String displayName;
    private final String epicFightType;

    WeaponClass(String displayName, String epicFightType) {
        this.displayName = displayName;
        this.epicFightType = epicFightType;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getEpicFightType() {
        return epicFightType;
    }
}
