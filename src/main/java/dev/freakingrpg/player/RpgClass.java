package dev.freakingrpg.player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;

public enum RpgClass {
    WARRIOR("Warrior", Material.IRON_SWORD, NamedTextColor.RED, 1.2, 0.8, 1.0, 50, 3),
    MAGE("Mage", Material.BLAZE_ROD, NamedTextColor.LIGHT_PURPLE, 0.7, 1.5, 0.9, 120, 5),
    ARCHER("Archer", Material.BOW, NamedTextColor.GREEN, 1.0, 1.0, 1.3, 80, 4),
    ASSASSIN("Assassin", Material.GOLDEN_SWORD, NamedTextColor.DARK_GRAY, 1.1, 0.9, 1.4, 70, 4);

    private final String displayName;
    private final Material icon;
    private final NamedTextColor color;
    private final double healthMult;
    private final double manaMult;
    private final double speedMult;
    private final int baseMana;
    private final int manaRegen;

    RpgClass(
        String displayName,
        Material icon,
        NamedTextColor color,
        double healthMult,
        double manaMult,
        double speedMult,
        int baseMana,
        int manaRegen
    ) {
        this.displayName = displayName;
        this.icon = icon;
        this.color = color;
        this.healthMult = healthMult;
        this.manaMult = manaMult;
        this.speedMult = speedMult;
        this.baseMana = baseMana;
        this.manaRegen = manaRegen;
    }

    public String displayName() {
        return displayName;
    }

    public Material icon() {
        return icon;
    }

    public NamedTextColor color() {
        return color;
    }

    public double healthMult() {
        return healthMult;
    }

    public double manaMult() {
        return manaMult;
    }

    public double speedMult() {
        return speedMult;
    }

    public int baseMana() {
        return baseMana;
    }

    public int manaRegen() {
        return manaRegen;
    }

    public Component displayComponent() {
        return Component.text(displayName, color, TextDecoration.BOLD);
    }

    public static RpgClass fromString(String value) {
        if (value == null) {
            return null;
        }
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
