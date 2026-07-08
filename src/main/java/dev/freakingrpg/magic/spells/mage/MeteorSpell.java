package dev.freakingrpg.magic.spells.mage;

import dev.freakingrpg.magic.Spell;
import dev.freakingrpg.magic.SpellContext;
import dev.freakingrpg.player.RpgClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public final class MeteorSpell implements Spell {

    @Override
    public String id() {
        return "meteor";
    }

    @Override
    public String displayName() {
        return "Meteor";
    }

    @Override
    public Component description() {
        return Component.text("Call down a devastating meteor at your target.", NamedTextColor.GRAY);
    }

    @Override
    public RpgClass requiredClass() {
        return RpgClass.MAGE;
    }

    @Override
    public int manaCost(Player caster, int spellLevel) {
        return 45;
    }

    @Override
    public long cooldownMillis(int spellLevel) {
        return 12000;
    }

    @Override
    public int requiredLevel() {
        return 10;
    }

    @Override
    public void cast(SpellContext context) {
        Player caster = context.caster();
        Location target = caster.getTargetBlockExact(30) != null
            ? caster.getTargetBlockExact(30).getLocation().add(0.5, 1, 0.5)
            : caster.getLocation().add(caster.getLocation().getDirection().multiply(8));

        Location sky = target.clone().add(0, 15, 0);
        caster.getWorld().playSound(sky, Sound.ENTITY_WITHER_SHOOT, 1.0f, 0.5f);
        caster.getWorld().spawnParticle(Particle.LAVA, sky, 40, 0.5, 0.5, 0.5, 0.02);

        caster.getServer().getScheduler().runTaskLater(context.plugin(), () -> {
            caster.getWorld().playSound(target, Sound.ENTITY_GENERIC_EXPLODE, 1.2f, 0.6f);
            caster.getWorld().spawnParticle(Particle.EXPLOSION, target, 3, 1.5, 0.5, 1.5, 0);
            double radius = 4 + context.spellLevel();
            for (LivingEntity entity : target.getNearbyLivingEntities(radius)) {
                if (!entity.equals(caster)) {
                    entity.damage(20 + context.spellLevel() * 4, caster);
                }
            }
        }, 30L);
    }
}
