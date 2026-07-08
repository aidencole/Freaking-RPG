package dev.freakingrpg.mob;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;

public enum CustomMobType {
    SHADOW_STALKER("shadow_stalker", "Shadow Stalker", EntityType.SPIDER, 40, 6, 1.2, Material.STRING),
    CAVERN_BRUTE("cavern_brute", "Cavern Brute", EntityType.ZOMBIE, 80, 10, 0.9, Material.ROTTEN_FLESH),
    ARCANE_WISP("arcane_wisp", "Arcane Wisp", EntityType.ALLAY, 25, 8, 1.5, Material.GLOWSTONE_DUST),
    DUNGEON_GUARDIAN("dungeon_guardian", "Dungeon Guardian", EntityType.IRON_GOLEM, 150, 14, 0.7, Material.IRON_INGOT);

    private final String id;
    private final String displayName;
    private final EntityType entityType;
    private final double health;
    private final double damage;
    private final double speed;
    private final Material dropMaterial;

    CustomMobType(String id, String displayName, EntityType entityType, double health, double damage, double speed, Material dropMaterial) {
        this.id = id;
        this.displayName = displayName;
        this.entityType = entityType;
        this.health = health;
        this.damage = damage;
        this.speed = speed;
        this.dropMaterial = dropMaterial;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public EntityType entityType() {
        return entityType;
    }

    public double health() {
        return health;
    }

    public double damage() {
        return damage;
    }

    public double speed() {
        return speed;
    }

    public Material dropMaterial() {
        return dropMaterial;
    }

    public Component displayComponent() {
        return Component.text(displayName, NamedTextColor.RED, TextDecoration.BOLD);
    }

    public static CustomMobType fromId(String id) {
        for (CustomMobType type : values()) {
            if (type.id.equals(id)) {
                return type;
            }
        }
        return null;
    }
}
