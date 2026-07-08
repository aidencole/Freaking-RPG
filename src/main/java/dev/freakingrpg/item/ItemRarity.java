package dev.freakingrpg.item;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

public enum ItemRarity {
    COMMON("Common", NamedTextColor.WHITE, 1.0),
    UNCOMMON("Uncommon", NamedTextColor.GREEN, 1.3),
    RARE("Rare", NamedTextColor.AQUA, 1.6),
    EPIC("Epic", NamedTextColor.LIGHT_PURPLE, 2.0),
    LEGENDARY("Legendary", NamedTextColor.GOLD, 2.5);

    private final String displayName;
    private final NamedTextColor color;
    private final double statMult;

    ItemRarity(String displayName, NamedTextColor color, double statMult) {
        this.displayName = displayName;
        this.color = color;
        this.statMult = statMult;
    }

    public String displayName() {
        return displayName;
    }

    public NamedTextColor color() {
        return color;
    }

    public double statMult() {
        return statMult;
    }

    public Component tag() {
        return Component.text("[" + displayName + "]", color, TextDecoration.BOLD);
    }

    public static ItemRarity roll(double luck) {
        double roll = Math.random() * 100 - luck;
        if (roll < 1) return LEGENDARY;
        if (roll < 6) return EPIC;
        if (roll < 18) return RARE;
        if (roll < 45) return UNCOMMON;
        return COMMON;
    }
}
