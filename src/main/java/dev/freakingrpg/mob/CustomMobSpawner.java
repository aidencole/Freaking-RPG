package dev.freakingrpg.mob;

import dev.freakingrpg.core.RpgKeys;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.LivingEntity;
import org.bukkit.persistence.PersistentDataType;

public final class CustomMobSpawner {

    private final RpgKeys keys;

    public CustomMobSpawner(RpgKeys keys) {
        this.keys = keys;
    }

    public LivingEntity spawn(Location location, CustomMobType type) {
        LivingEntity entity = (LivingEntity) location.getWorld().spawnEntity(location, type.entityType());
        entity.customName(type.displayComponent());
        entity.setCustomNameVisible(true);
        entity.getAttribute(Attribute.MAX_HEALTH).setBaseValue(type.health());
        entity.setHealth(type.health());
        entity.getAttribute(Attribute.ATTACK_DAMAGE).setBaseValue(type.damage());
        entity.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0.2 * type.speed());
        entity.setRemoveWhenFarAway(false);
        entity.getPersistentDataContainer().set(keys.customMobId(), PersistentDataType.STRING, type.id());
        return entity;
    }
}
