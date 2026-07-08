package dev.freakingrpg.core;

import dev.freakingrpg.FreakingRpgPlugin;
import org.bukkit.NamespacedKey;

public final class RpgKeys {

    private final NamespacedKey customItemId;
    private final NamespacedKey customMobId;
    private final NamespacedKey npcId;
    private final NamespacedKey weaponAbilityId;

    public RpgKeys(FreakingRpgPlugin plugin) {
        customItemId = new NamespacedKey(plugin, "custom_item_id");
        customMobId = new NamespacedKey(plugin, "custom_mob_id");
        npcId = new NamespacedKey(plugin, "npc_id");
        weaponAbilityId = new NamespacedKey(plugin, "weapon_ability_id");
    }

    public NamespacedKey customItemId() {
        return customItemId;
    }

    public NamespacedKey customMobId() {
        return customMobId;
    }

    public NamespacedKey npcId() {
        return npcId;
    }

    public NamespacedKey weaponAbilityId() {
        return weaponAbilityId;
    }
}
