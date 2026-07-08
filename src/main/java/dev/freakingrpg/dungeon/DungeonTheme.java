package dev.freakingrpg.dungeon;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;

public enum DungeonTheme {
    CRYPT("Crypt of the Fallen", Material.DEEPSLATE_BRICKS, Material.CRACKED_DEEPSLATE_BRICKS, Material.SOUL_LANTERN, Material.IRON_BARS),
    CAVERN("Crystal Cavern", Material.DEEPSLATE, Material.AMETHYST_BLOCK, Material.GLOW_LICHEN, Material.POINTED_DRIPSTONE),
    ARCANE("Arcane Sanctum", Material.PURPUR_BLOCK, Material.END_STONE_BRICKS, Material.SEA_LANTERN, Material.END_ROD);

    private final String displayName;
    private final Material floor;
    private final Material wall;
    private final Material light;
    private final Material decor;

    DungeonTheme(String displayName, Material floor, Material wall, Material light, Material decor) {
        this.displayName = displayName;
        this.floor = floor;
        this.wall = wall;
        this.light = light;
        this.decor = decor;
    }

    public String displayName() {
        return displayName;
    }

    public Material floor() {
        return floor;
    }

    public Material wall() {
        return wall;
    }

    public Material light() {
        return light;
    }

    public Material decor() {
        return decor;
    }

    public Component displayComponent() {
        return Component.text(displayName, NamedTextColor.GOLD);
    }
}
