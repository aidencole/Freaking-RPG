package dev.freakingrpg.listener;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.core.RpgKeys;
import dev.freakingrpg.item.LootGenerator;
import dev.freakingrpg.player.PlayerProfile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public final class CombatListener implements Listener {

    private final FreakingRpgPlugin plugin;
    private final RpgKeys keys;

    public CombatListener(FreakingRpgPlugin plugin, RpgKeys keys) {
        this.plugin = plugin;
        this.keys = keys;
    }

    @EventHandler
    public void onMobDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        String mobId = entity.getPersistentDataContainer().get(keys.customMobId(), PersistentDataType.STRING);
        if (mobId == null) {
            return;
        }
        Player killer = entity.getKiller();
        if (killer == null) {
            return;
        }

        PlayerProfile profile = plugin.playerProfiles().getOrCreate(killer);
        int xp = 20 + profile.level() * 5;
        profile.addExperience(xp);
        killer.sendActionBar(Component.text("+" + xp + " XP", NamedTextColor.GREEN));

        plugin.questManager().onMobKill(killer);

        if (Math.random() < 0.35) {
            ItemStack loot = LootGenerator.generateWeapon(keys, profile.level(), profile.level() * 0.5, profile.rpgClass());
            event.getDrops().add(loot);
        }
    }

    @EventHandler
    public void onWeaponAbility(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) {
            return;
        }
        String abilityId = item.getItemMeta().getPersistentDataContainer().get(keys.weaponAbilityId(), PersistentDataType.STRING);
        if (abilityId == null || "none".equals(abilityId)) {
            return;
        }
        if (!event.getAction().isRightClick()) {
            return;
        }
        event.setCancelled(true);
        plugin.spellCaster().cast(event.getPlayer(), abilityId);
    }
}
