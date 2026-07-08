package dev.freakingrpg.magic.spells.warrior;

import dev.freakingrpg.magic.Spell;
import dev.freakingrpg.magic.SpellContext;
import dev.freakingrpg.player.RpgClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class WarCrySpell implements Spell {

    @Override
    public String id() {
        return "war_cry";
    }

    @Override
    public String displayName() {
        return "War Cry";
    }

    @Override
    public Component description() {
        return Component.text("Rally yourself with strength and resistance.", NamedTextColor.GRAY);
    }

    @Override
    public RpgClass requiredClass() {
        return RpgClass.WARRIOR;
    }

    @Override
    public int manaCost(Player caster, int spellLevel) {
        return 25;
    }

    @Override
    public long cooldownMillis(int spellLevel) {
        return 15000;
    }

    @Override
    public int requiredLevel() {
        return 5;
    }

    @Override
    public void cast(SpellContext context) {
        Player caster = context.caster();
        int duration = 100 + context.spellLevel() * 20;
        caster.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, duration, 1));
        caster.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, duration, 0));
        caster.getWorld().playSound(caster.getLocation(), Sound.ENTITY_RAVAGER_ROAR, 1.0f, 0.8f);
        caster.getWorld().spawnParticle(Particle.ANGRY_VILLAGER, caster.getLocation().add(0, 1, 0), 15, 0.5, 0.5, 0.5, 0);
        for (LivingEntity ally : caster.getLocation().getNearbyLivingEntities(8)) {
            if (ally instanceof Player player && !player.equals(caster)) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, duration / 2, 0));
            }
        }
    }
}
