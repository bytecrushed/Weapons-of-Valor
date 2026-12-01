package com.bycrushed.weaponsofvalor.item;

import net.minecraft.world.item.ArmorItem;
import java.util.List;

public record ModArmorDefinition(
        String id,
        String displayName,
        ArmorType armorType,
        WeightClass weightClass
) {
    public enum ArmorType {
        CULTIST,
        GUARD,
        NORMAL,
        SPECIAL,
        UNDEAD
    }

    public enum WeightClass {
        LIGHT("Light", 0.0),
        MEDIUM("Medium", -0.003),
        HEAVY("Heavy", -0.006);

        private final String displayName;
        private final double speedPenaltyPerPiece;

        WeightClass(String displayName, double speedPenaltyPerPiece) {
            this.displayName = displayName;
            this.speedPenaltyPerPiece = speedPenaltyPerPiece;
        }

        public String getDisplayName() {
            return displayName;
        }

        public double getSpeedPenaltyPerPiece() {
            return speedPenaltyPerPiece;
        }

        public double getBaseHealth(ArmorItem.Type type) {
            return switch (this) {
                case LIGHT -> switch (type) {
                    case HELMET -> 2.0;
                    case CHESTPLATE -> 3.0;
                    case LEGGINGS -> 2.0;
                    case BOOTS -> 1.0;
                    default -> 2.0;
                };
                case MEDIUM -> switch (type) {
                    case HELMET -> 3.0;
                    case CHESTPLATE -> 6.0;
                    case LEGGINGS -> 4.0;
                    case BOOTS -> 3.0;
                    default -> 4.0;
                };
                case HEAVY -> switch (type) {
                    case HELMET -> 6.0;
                    case CHESTPLATE -> 10.0;
                    case LEGGINGS -> 7.0;
                    case BOOTS -> 5.0;
                    default -> 7.0;
                };
            };
        }
    }

    public double getHealth(ArmorItem.Type type) {
        return weightClass.getBaseHealth(type);
    }

    public double getSpeedPenalty(ArmorItem.Type type) {
        return weightClass.getSpeedPenaltyPerPiece();
    }

    public String getGeoPath() {
        return id + "_armor";
    }

    public String getTexturePath() {
        return "textures/armor/" + id + "_armor.png";
    }

    public static final List<ModArmorDefinition> ROSTER = List.of(
            // Cultist
            new ModArmorDefinition("cultist_warrior", "Cultist Warrior", ArmorType.CULTIST, WeightClass.HEAVY),
            new ModArmorDefinition("cultist_archer", "Cultist Archer", ArmorType.CULTIST, WeightClass.LIGHT),
            new ModArmorDefinition("cultist_leader", "Cultist Leader", ArmorType.CULTIST, WeightClass.MEDIUM),

            // Guard
            new ModArmorDefinition("guard", "Guard", ArmorType.GUARD, WeightClass.MEDIUM),

            // Normal
            new ModArmorDefinition("dead_gladiator", "Dead Gladiator", ArmorType.NORMAL, WeightClass.MEDIUM),
            new ModArmorDefinition("eclipse_soldier", "Eclipse Soldier", ArmorType.NORMAL, WeightClass.MEDIUM),
            new ModArmorDefinition("evening_ghost", "Evening Ghost", ArmorType.NORMAL, WeightClass.LIGHT),
            new ModArmorDefinition("fog_guard", "Fog Guard", ArmorType.NORMAL, WeightClass.MEDIUM),
            new ModArmorDefinition("golden_horns", "Golden Horns", ArmorType.NORMAL, WeightClass.MEDIUM),
            new ModArmorDefinition("bandit", "Bandit", ArmorType.NORMAL, WeightClass.LIGHT),
            new ModArmorDefinition("old_knight", "Old Knight", ArmorType.NORMAL, WeightClass.HEAVY),
            new ModArmorDefinition("redeemer", "Redeemer", ArmorType.NORMAL, WeightClass.MEDIUM),
            new ModArmorDefinition("thief", "Thief", ArmorType.NORMAL, WeightClass.LIGHT),
            new ModArmorDefinition("wandering_wizard", "Wandering Wizard", ArmorType.NORMAL, WeightClass.LIGHT),
            new ModArmorDefinition("wind_worshipper", "Wind Worshipper", ArmorType.NORMAL, WeightClass.LIGHT),

            // Special
            new ModArmorDefinition("chess_board_knight", "Chess Board Knight", ArmorType.SPECIAL, WeightClass.MEDIUM),
            new ModArmorDefinition("dawncrest", "Dawncrest", ArmorType.SPECIAL, WeightClass.MEDIUM),
            new ModArmorDefinition("dragonslayer", "Dragonslayer", ArmorType.SPECIAL, WeightClass.HEAVY),
            new ModArmorDefinition("forgotten_trace", "Forgotten Trace", ArmorType.SPECIAL, WeightClass.LIGHT),
            new ModArmorDefinition("gilded_hunt", "Gilded Hunt", ArmorType.SPECIAL, WeightClass.MEDIUM),
            new ModArmorDefinition("grave_sentinel", "Grave Sentinel", ArmorType.SPECIAL, WeightClass.HEAVY),
            new ModArmorDefinition("hero", "Hero", ArmorType.SPECIAL, WeightClass.MEDIUM),
            new ModArmorDefinition("ronin", "Ronin", ArmorType.SPECIAL, WeightClass.LIGHT),
            new ModArmorDefinition("spark_of_dawn", "Spark of Dawn", ArmorType.SPECIAL, WeightClass.LIGHT),
            new ModArmorDefinition("sunset_wings", "Sunset Wings", ArmorType.SPECIAL, WeightClass.LIGHT),
            new ModArmorDefinition("twinned", "Twinned", ArmorType.SPECIAL, WeightClass.MEDIUM),

            // Undead
            new ModArmorDefinition("undead_lancer", "Undead Lancer", ArmorType.UNDEAD, WeightClass.MEDIUM),
            new ModArmorDefinition("undead_archer", "Undead Archer", ArmorType.UNDEAD, WeightClass.LIGHT),
            new ModArmorDefinition("undead_knight", "Undead Knight", ArmorType.UNDEAD, WeightClass.HEAVY),
            new ModArmorDefinition("undead_executioner", "Undead Executioner", ArmorType.UNDEAD, WeightClass.HEAVY)
    );
}
