package com.bycrushed.weaponsofvalor.client.tooltip;

import com.bycrushed.weaponsofvalor.WeaponsofValor;
import com.bycrushed.weaponsofvalor.client.thirdperson.ModThirdPersonClient;
import com.bycrushed.weaponsofvalor.item.ModArmorDefinition;
import com.bycrushed.weaponsofvalor.item.ModArmorItem;
import com.bycrushed.weaponsofvalor.item.ModWeaponItem;
import com.bycrushed.weaponsofvalor.item.OnHitEffect;
import com.bycrushed.weaponsofvalor.item.WeaponClass;
import com.bycrushed.weaponsofvalor.item.WeaponDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.item.CapabilityItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@EventBusSubscriber(modid = WeaponsofValor.MODID, value = Dist.CLIENT)
public class ModClientTooltipHandler {

    public record WeaponStats(
            double damage,
            double speed,
            double knockback
    ) {}

    public record ArmorStats(
            double health,
            double speed
    ) {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }

        List<Component> tooltip = event.getToolTip();
        if (tooltip.isEmpty()) {
            return;
        }

        Player player = event.getEntity();
        Item item = stack.getItem();
        if (item instanceof ModWeaponItem weaponItem) {
            handleWeaponTooltip(stack, weaponItem, tooltip, player);
        } else if (item instanceof ModArmorItem armorItem) {
            handleArmorTooltip(stack, armorItem, tooltip, player);
        } else if (item instanceof ArmorItem armorItem) {
            handleGenericArmorTooltip(stack, armorItem, tooltip, player);
        } else if (item instanceof ShieldItem) {
            handleShieldTooltip(stack, tooltip);
        } else if (ModThirdPersonClient.isWeapon(stack)) {
            handleGenericWeaponTooltip(stack, tooltip, player);
        }

        // Remove durability from all tooltips except shields
        if (!(item instanceof ShieldItem)) {
            removeDurabilityLines(tooltip);
        }

        // Remove Epic Fight moveset & skills prompt from all tooltips
        removeMovesetPromptLines(tooltip);

        // Ensure mod name is never visible in tooltips
        stripModName(tooltip);

        // Remove trailing empty lines
        while (!tooltip.isEmpty() && tooltip.get(tooltip.size() - 1).getString().isBlank()) {
            tooltip.remove(tooltip.size() - 1);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGatherComponents(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }

        boolean isShield = stack.getItem() instanceof ShieldItem;
        event.getTooltipElements().removeIf(either -> {
            FormattedText text = either.left().orElse(null);
            if (text != null) {
                String str = text.getString().toLowerCase(Locale.ROOT).trim();
                if (!isShield && str.contains("durability")) {
                    return true;
                }
                return str.contains("weapons of valor")
                        || str.contains("weaponsofvalor")
                        || str.contains("for moveset")
                        || str.contains("moveset & skills")
                        || str.contains("moveset details")
                        || (str.contains("hold") && (str.contains("shift") || str.contains("alt") || str.contains("moveset") || str.contains("skills")));
            }
            return false;
        });
    }

    public static ItemStack getEquippedWeapon(Player player) {
        if (player == null) {
            player = Minecraft.getInstance().player;
        }
        if (player == null) {
            return ItemStack.EMPTY;
        }

        // Slot 1 (index 0) is the dedicated weapon slot
        ItemStack slot0 = player.getInventory().getItem(0);
        if (ModThirdPersonClient.isWeapon(slot0)) {
            return slot0;
        }

        // Fallback: main hand item if it is a weapon
        ItemStack mainHand = player.getMainHandItem();
        if (ModThirdPersonClient.isWeapon(mainHand)) {
            return mainHand;
        }

        return ItemStack.EMPTY;
    }

    public static WeaponStats getWeaponStats(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }

        Item item = stack.getItem();
        if (item instanceof ModWeaponItem weaponItem) {
            WeaponDefinition def = weaponItem.getDefinition();
            int bonus = com.bycrushed.weaponsofvalor.event.ModLevellingHandler.getBonus(stack);
            double speedBonus = com.bycrushed.weaponsofvalor.event.ModLevellingHandler.getAttackSpeedBonus(stack);
            return new WeaponStats(
                    def.damage() + bonus,
                    def.speed() + speedBonus,
                    def.knockback()
            );
        }

        try {
            double damage = 1.0;
            double speed = 4.0;
            double knockback = 0.0;
            var itemModifiers = stack.getAttributeModifiers();
            if (itemModifiers != null) {
                for (var entry : itemModifiers.modifiers()) {
                    String path = entry.attribute().unwrapKey().map(k -> k.location().getPath()).orElse("");
                    if ("attack_damage".equals(path)) {
                        damage += entry.modifier().amount();
                    } else if ("attack_speed".equals(path)) {
                        speed += entry.modifier().amount();
                    } else if ("attack_knockback".equals(path)) {
                        knockback += entry.modifier().amount();
                    }
                }
            }
            Optional<CapabilityItem> capOpt = EpicFightCapabilities.getItemCapability(stack);
            if (capOpt.isPresent() && !capOpt.get().isEmpty()) {
                CapabilityItem cap = capOpt.get();
                var modifiers = cap.getAllAttributeModifiers();
                if (modifiers != null) {
                    for (var entry : modifiers.entries()) {
                        Holder<Attribute> attr = entry.getKey();
                        AttributeModifier mod = entry.getValue();
                        String path = attr.unwrapKey().map(k -> k.location().getPath()).orElse("");
                        if ("attack_damage".equals(path)) {
                            damage = 1.0 + mod.amount();
                        } else if ("attack_speed".equals(path)) {
                            speed = 4.0 + mod.amount();
                        } else if ("attack_knockback".equals(path)) {
                            knockback += mod.amount();
                        }
                    }
                }
            }
            return new WeaponStats(damage, speed, knockback);
        } catch (Throwable ignored) {}

        if (item instanceof SwordItem sword) {
            return new WeaponStats(sword.getTier().getAttackDamageBonus() + 3.0, 1.6, 0.0);
        }

        return null;
    }

    public static ArmorStats getArmorStats(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        Item item = stack.getItem();
        if (item instanceof ModArmorItem armorItem) {
            ModArmorDefinition def = armorItem.getDefinition();
            ArmorItem.Type type = armorItem.getType();
            int bonus = com.bycrushed.weaponsofvalor.event.ModLevellingHandler.getBonus(stack);
            return new ArmorStats(
                    def.getHealth(type) + (bonus * 0.5),
                    def.getSpeedPenalty(type)
            );
        }
        if (item instanceof ArmorItem) {
            return new ArmorStats(
                    0.0,
                    0.0
            );
        }
        return null;
    }

    private static void handleWeaponTooltip(ItemStack stack, ModWeaponItem weaponItem, List<Component> tooltip, Player player) {
        boolean isShiftActive = false;
        if (com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread()) {
            try {
                isShiftActive = Screen.hasShiftDown();
            } catch (Throwable ignored) {}
        }

        // When shift is held, leave the page strictly for Epic Fight moveset & skill descriptions
        if (isShiftActive) {
            return;
        }

        // First page (un-shifted view): clear scattered vanilla/epicfight lines and build unified layout
        Component title = tooltip.get(0);
        tooltip.clear();
        tooltip.add(title);

        WeaponDefinition def = weaponItem.getDefinition();

        int level = com.bycrushed.weaponsofvalor.event.ModLevellingHandler.getLevel(stack);
        int bonus = com.bycrushed.weaponsofvalor.event.ModLevellingHandler.getBonus(stack);
        double speedBonus = com.bycrushed.weaponsofvalor.event.ModLevellingHandler.getAttackSpeedBonus(stack);

        if (level > 1) {
            tooltip.add(Component.literal("§e★ Level " + level));
        }

        // 1. Subtitle: Weapon category
        String weaponType = def.isSpecial() ? "Special " : "";
        tooltip.add(Component.literal("§9⚔ " + weaponType + def.weaponClass().getDisplayName()));

        // 2. Combat Stats with comparison against equipped weapon
        tooltip.add(Component.empty());

        if (player == null) {
            player = Minecraft.getInstance().player;
        }
        ItemStack equippedWeapon = getEquippedWeapon(player);
        boolean isEquipped = !equippedWeapon.isEmpty() && (stack == equippedWeapon);
        WeaponStats equippedStats = (!isEquipped && !equippedWeapon.isEmpty()) ? getWeaponStats(equippedWeapon) : null;

        if (isEquipped) {
            tooltip.add(Component.literal("§6⚔ Combat Stats §a[Equipped]"));
        } else if (equippedStats != null) {
            tooltip.add(Component.literal("§6⚔ Combat Stats §8(vs §f" + equippedWeapon.getHoverName().getString() + "§8)"));
        } else {
            tooltip.add(Component.literal("§6⚔ Combat Stats"));
        }

        double effectiveDamage = def.damage() + bonus;
        double effectiveSpeed = def.speed() + speedBonus;
        double knockback = def.knockback();

        tooltip.add(formatStatLine("Attack Damage", effectiveDamage, equippedStats != null ? equippedStats.damage() : null, "", false));
        tooltip.add(formatStatLine("Attack Speed", effectiveSpeed, equippedStats != null ? equippedStats.speed() : null, "", false));
        tooltip.add(formatStatLine("Knockback", knockback, equippedStats != null ? equippedStats.knockback() : null, "", false));

        // 3. Special Effects & Material Passives
        boolean hasSpecial = def.onHitEffect() != OnHitEffect.NONE || Math.abs(def.healthModifier()) > 0.001;
        if (hasSpecial) {
            tooltip.add(Component.empty());
            switch (def.onHitEffect()) {
                case INFERNAL -> tooltip.add(Component.literal("§6🔥 Blazing"));
                case GLACIAL -> tooltip.add(Component.literal("§b❄ Freezing"));
                case VENOMOUS -> tooltip.add(Component.literal("§2☠ Poisoning"));
                default -> {}
            }

            if (def.healthModifier() > 0.001) {
                tooltip.add(Component.literal("§e✨ Health Boosting"));
            } else if (def.healthModifier() < -0.001) {
                tooltip.add(Component.literal("§5💀 Health Penalty"));
            }
        }
    }

    private static void handleGenericWeaponTooltip(ItemStack stack, List<Component> tooltip, Player player) {
        if (player == null) {
            player = Minecraft.getInstance().player;
        }
        ItemStack equippedWeapon = getEquippedWeapon(player);
        if (equippedWeapon.isEmpty()) {
            return;
        }

        if (stack == equippedWeapon) {
            tooltip.add(1, Component.literal("§a✔ Currently Equipped"));
            return;
        }

        WeaponStats stats = getWeaponStats(stack);
        WeaponStats equippedStats = getWeaponStats(equippedWeapon);
        if (stats == null || equippedStats == null) {
            return;
        }

        tooltip.add(Component.empty());
        tooltip.add(Component.literal("§6⚔ Comparison §8(vs §f" + equippedWeapon.getHoverName().getString() + "§8)"));
        tooltip.add(formatStatLine("Attack Damage", stats.damage(), equippedStats.damage(), "", false));
        tooltip.add(formatStatLine("Attack Speed", stats.speed(), equippedStats.speed(), "", false));
        tooltip.add(formatStatLine("Knockback", stats.knockback(), equippedStats.knockback(), "", false));
    }

    private static void handleArmorTooltip(ItemStack stack, ModArmorItem armorItem, List<Component> tooltip, Player player) {
        Component title = tooltip.get(0);
        tooltip.clear();
        tooltip.add(title);

        int level = com.bycrushed.weaponsofvalor.event.ModLevellingHandler.getLevel(stack);
        int bonus = com.bycrushed.weaponsofvalor.event.ModLevellingHandler.getBonus(stack);
        if (level > 1) {
            tooltip.add(Component.literal("§e★ Level " + level));
        }

        ModArmorDefinition def = armorItem.getDefinition();
        ArmorItem.Type type = armorItem.getType();
        String weightClass = def.weightClass().getDisplayName();
        String armorTypeName = capitalize(def.armorType().name());

        // 1. Subtitle: Armor Type & Weight Class
        tooltip.add(Component.literal("§9" + armorTypeName + " Armor §7• §6" + weightClass + " Armor"));

        // 2. Armor Attributes with comparison against equipped armor
        tooltip.add(Component.empty());

        if (player == null) {
            player = Minecraft.getInstance().player;
        }
        EquipmentSlot slot = armorItem.getType().getSlot();
        ItemStack equippedArmor = (player != null) ? player.getItemBySlot(slot) : ItemStack.EMPTY;
        boolean isEquipped = !equippedArmor.isEmpty() && (stack == equippedArmor);
        ArmorStats equippedStats = (!isEquipped && !equippedArmor.isEmpty()) ? getArmorStats(equippedArmor) : null;

        if (isEquipped) {
            tooltip.add(Component.literal("§6🛡 Armor Stats §a[Equipped]"));
        } else if (equippedStats != null) {
            tooltip.add(Component.literal("§6🛡 Armor Stats §8(vs §f" + equippedArmor.getHoverName().getString() + "§8)"));
        } else {
            tooltip.add(Component.literal("§6🛡 Armor Stats"));
        }

        double effectiveHealth = def.getHealth(type) + (bonus * 0.5);
        double speedPenalty = def.getSpeedPenalty(type);

        tooltip.add(formatArmorStatLine("Max Health", effectiveHealth, equippedStats != null ? equippedStats.health() : null, " HP", true, true));
        if (speedPenalty != 0.0 || (equippedStats != null && equippedStats.speed() != 0.0)) {
            double speedPercent = (speedPenalty / 0.10) * 100.0;
            Double equippedSpeedPercent = (equippedStats != null) ? (equippedStats.speed() / 0.10) * 100.0 : null;
            tooltip.add(formatArmorStatLine("Movement Speed", speedPercent, equippedSpeedPercent, "%", false, true));
        }
    }

    private static void handleGenericArmorTooltip(ItemStack stack, ArmorItem armorItem, List<Component> tooltip, Player player) {
        if (player == null) {
            player = Minecraft.getInstance().player;
        }
        EquipmentSlot slot = armorItem.getType().getSlot();
        ItemStack equippedArmor = (player != null) ? player.getItemBySlot(slot) : ItemStack.EMPTY;
        if (equippedArmor.isEmpty()) {
            return;
        }

        if (stack == equippedArmor) {
            tooltip.add(1, Component.literal("§a✔ Currently Equipped"));
            return;
        }

        ArmorStats stats = getArmorStats(stack);
        ArmorStats equippedStats = getArmorStats(equippedArmor);
        if (stats == null || equippedStats == null) {
            return;
        }

        tooltip.add(Component.empty());
        tooltip.add(Component.literal("§6🛡 Comparison §8(vs §f" + equippedArmor.getHoverName().getString() + "§8)"));
        if (stats.health() > 0.0 || equippedStats.health() > 0.0) {
            tooltip.add(formatArmorStatLine("Max Health", stats.health(), equippedStats.health(), " HP", true, true));
        }
        if (stats.speed() != 0.0 || equippedStats.speed() != 0.0) {
            double speedPercent = (stats.speed() / 0.10) * 100.0;
            double equippedSpeedPercent = (equippedStats.speed() / 0.10) * 100.0;
            tooltip.add(formatArmorStatLine("Movement Speed", speedPercent, equippedSpeedPercent, "%", false, true));
        }
    }

    private static void handleShieldTooltip(ItemStack stack, List<Component> tooltip) {
        if (tooltip.isEmpty()) {
            return;
        }

        Component title = tooltip.get(0);
        List<Component> preserved = new ArrayList<>();
        preserved.add(title);

        boolean foundDurability = false;
        for (int i = 1; i < tooltip.size(); i++) {
            Component comp = tooltip.get(i);
            String str = comp.getString().toLowerCase(Locale.ROOT).trim();
            if (str.isEmpty()) {
                continue;
            }
            if (str.contains("durability")) {
                preserved.add(comp);
                foundDurability = true;
                continue;
            }
            if (isStatOrModifierLine(str)) {
                continue;
            }
            preserved.add(comp);
        }

        if (!foundDurability && stack.isDamageableItem()) {
            int max = stack.getMaxDamage();
            int current = max - stack.getDamageValue();
            preserved.add(Component.literal("§7Durability: §f" + current + " / " + max));
        }

        tooltip.clear();
        tooltip.addAll(preserved);
    }

    private static boolean isStatOrModifierLine(String str) {
        return str.contains("attack")
                || str.contains("damage")
                || str.contains("speed")
                || str.contains("armor")
                || str.contains("toughness")
                || str.contains("knockback")
                || str.contains("block")
                || str.contains("impact")
                || str.contains("modifier")
                || str.contains("when in")
                || str.contains("main hand")
                || str.contains("off hand")
                || str.contains("combat")
                || str.contains("weight")
                || str.contains("reach")
                || str.contains("health")
                || str.contains("strike");
    }

    private static void removeDurabilityLines(List<Component> tooltip) {
        tooltip.removeIf(comp -> {
            String str = comp.getString().toLowerCase(Locale.ROOT).trim();
            return str.contains("durability");
        });
    }

    private static void removeMovesetPromptLines(List<Component> tooltip) {
        tooltip.removeIf(comp -> {
            String str = comp.getString().toLowerCase(Locale.ROOT).trim();
            return str.contains("for moveset")
                    || str.contains("moveset & skills")
                    || str.contains("moveset details")
                    || (str.contains("hold") && (str.contains("shift") || str.contains("alt") || str.contains("moveset") || str.contains("skills")));
        });
    }

    private static Component formatStatLine(String label, double currentVal, Double equippedVal, String suffix, boolean isPercent) {
        String paddedLabel = getPaddedLabel(label);
        String color = getStatColor(label);
        String valStr = isPercent ? ((int) Math.round(currentVal) + suffix) : (formatDouble(currentVal) + suffix);
        String baseStr = "  §7" + paddedLabel + color + valStr;

        if (equippedVal == null) {
            return Component.literal(baseStr);
        }

        double diff = currentVal - equippedVal;
        if (Math.abs(diff) < 0.05) {
            return Component.literal(baseStr + " §7(=)");
        }

        boolean isPositive = diff > 0;
        String diffColor = isPositive ? "§a" : "§c";
        String diffText;
        if (isPercent) {
            diffText = (isPositive ? "+" : "") + Math.round(diff) + "%";
        } else {
            diffText = (isPositive ? "+" : "") + formatDouble(diff);
        }

        return Component.literal(baseStr + " " + diffColor + "(" + diffText + ")");
    }

    private static Component formatIntStatLine(String label, int currentVal, Integer equippedVal) {
        String paddedLabel = getPaddedLabel(label);
        String color = getStatColor(label);
        String baseStr = "  §7" + paddedLabel + color + currentVal;

        if (equippedVal == null) {
            return Component.literal(baseStr);
        }

        int diff = currentVal - equippedVal;
        if (diff == 0) {
            return Component.literal(baseStr + " §7(=)");
        }

        boolean isPositive = diff > 0;
        String diffColor = isPositive ? "§a" : "§c";
        String diffText = (isPositive ? "+" : "") + diff;

        return Component.literal(baseStr + " " + diffColor + "(" + diffText + ")");
    }

    private static Component formatArmorStatLine(String label, double currentVal, Double equippedVal, String suffix, boolean plusPrefix, boolean higherIsBetter) {
        String plus = (plusPrefix && currentVal > 0) ? "+" : "";
        String baseStr = "  §7" + getPaddedArmorLabel(label) + getArmorStatColor(label) + plus + (suffix.equals("%") ? (int) Math.round(currentVal) : formatDouble(currentVal)) + suffix;
        if (equippedVal == null) {
            return Component.literal(baseStr);
        }

        double diff = currentVal - equippedVal;
        if (Math.abs(diff) < 0.005) {
            return Component.literal(baseStr + " §7(=)");
        }

        boolean isPositive = diff > 0;
        boolean isGood = higherIsBetter ? isPositive : !isPositive;
        String color = isGood ? "§a" : "§c";
        String diffText;
        if (suffix.equals("%")) {
            diffText = (isPositive ? "+" : "") + Math.round(diff) + "%";
        } else {
            diffText = (isPositive ? "+" : "") + formatDouble(diff) + suffix;
        }

        return Component.literal(baseStr + " " + color + "(" + diffText + ")");
    }

    private static String getPaddedLabel(String label) {
        return switch (label) {
            case "Attack Damage" -> "Attack Damage:   ";
            case "Attack Speed"  -> "Attack Speed:    ";
            case "Knockback"     -> "Knockback:       ";
            default -> label + ": ";
        };
    }

    private static String getStatColor(String label) {
        return switch (label) {
            case "Attack Damage" -> "§c";
            case "Attack Speed"  -> "§e";
            case "Knockback"     -> "§6";
            default -> "§f";
        };
    }

    private static String getPaddedArmorLabel(String label) {
        return switch (label) {
            case "Max Health"     -> "Max Health:            ";
            case "Movement Speed" -> "Movement Speed:        ";
            default -> label + ": ";
        };
    }

    private static String getArmorStatColor(String label) {
        return switch (label) {
            case "Max Health"     -> "§c";
            case "Movement Speed" -> "§e";
            default -> "§f";
        };
    }

    private static boolean isTwoHanded(ItemStack stack, WeaponDefinition def) {
        try {
            Optional<CapabilityItem> cap = EpicFightCapabilities.getItemCapability(stack);
            if (cap.isPresent()) {
                return !cap.get().canBePlacedOffhand();
            }
        } catch (Throwable ignored) {}

        WeaponClass wc = def.weaponClass();
        return wc == WeaponClass.GREATSWORD || wc == WeaponClass.DOUBLE_EDGED_SWORD
                || wc == WeaponClass.KATANA || wc == WeaponClass.SPEAR;
    }

    private static String formatDouble(double val) {
        if (val == (long) val) {
            return String.format(Locale.ROOT, "%.1f", val);
        }
        String s = String.format(Locale.ROOT, "%.2f", val);
        if (s.endsWith("0")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    private static String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return "";
        }
        return str.substring(0, 1).toUpperCase(Locale.ROOT) + str.substring(1).toLowerCase(Locale.ROOT);
    }

    private static void stripModName(List<Component> tooltip) {
        tooltip.removeIf(comp -> {
            String str = comp.getString().toLowerCase(Locale.ROOT).trim();
            return str.contains("weapons of valor") || str.contains("weaponsofvalor");
        });
    }
}

