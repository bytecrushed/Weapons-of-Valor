package com.bycrushed.weaponsofvalor.item;

public enum Civilisation {
    VALORIANS("Valorians"),
    DUNARI("Dunari"),
    VINLANDERS("Vinlanders"),
    GENERAL("General");

    private final String displayName;

    Civilisation(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
