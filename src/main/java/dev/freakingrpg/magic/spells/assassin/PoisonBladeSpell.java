package dev.freakingrpg.magic.spells.assassin;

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

public final class PoisonBladeSpell implements Spell {

    @Override
    public String id() {
        return "poison_blade";
    }

    @Override
    public String displayName() {
        return "Poison Blade";
    }

    @Override
    public Component description() {
        return Component.text("Envenom your blade — next strikes deal poison damage.", NamedTextColor.GRAY);
    }

    @Override
    public RpgClass requiredClass() {
        return RpgClass.ASSASSIN;
    }

    @Override
    public int manaCost(Player caster, int spellLevel) {
        return 18;
    }

    @Override
    public long cooldownMillis(int spellLevel) {
        return 6000;
    }

    @Override
    public int requiredLevel() {
        return 3;
    }

    @Override
    public void cast(SpellContext context) {
        Player caster = context.caster();
        int duration = 80 + context.spellLevel() * 20;
        caster.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, duration, 0));
        caster.getWorld().playSound(caster.getLocation(), Sound.ENTITY_SPIDER_HURT, 1.0f, 0.6f);
        caster.getWorld().spawnParticle(Particle.ENTITY_EFFECT, caster.getLocation().add(0, 1, 0), 20, 0.4, 0.5, 0.4, 0.1);
        for (LivingEntity entity : caster.getLocation().getNearbyLivingEntities(2.5)) {
            if (!entity.equals(caster)) {
                entity.damage(6 + context.spellLevel() * 2, caster);
                entity.addPotionEffect(new PotionEffect(PotionEffectType.POISON, duration, 1));
            }
        }
    }
}
