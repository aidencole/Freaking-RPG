package dev.freakingrpg.magic.spells.archer;

import dev.freakingrpg.magic.Spell;
import dev.freakingrpg.magic.SpellContext;
import dev.freakingrpg.player.RpgClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;

public final class VolleySpell implements Spell {

    @Override
    public String id() {
        return "volley";
    }

    @Override
    public String displayName() {
        return "Arrow Volley";
    }

    @Override
    public Component description() {
        return Component.text("Rain arrows down on a target area.", NamedTextColor.GRAY);
    }

    @Override
    public RpgClass requiredClass() {
        return RpgClass.ARCHER;
    }

    @Override
    public int manaCost(Player caster, int spellLevel) {
        return 22;
    }

    @Override
    public long cooldownMillis(int spellLevel) {
        return 5000;
    }

    @Override
    public int requiredLevel() {
        return 1;
    }

    @Override
    public void cast(SpellContext context) {
        Player caster = context.caster();
        Location target = caster.getTargetBlockExact(25) != null
            ? caster.getTargetBlockExact(25).getLocation().add(0.5, 1, 0.5)
            : caster.getLocation().add(caster.getLocation().getDirection().multiply(10));
        caster.getWorld().playSound(caster.getLocation(), Sound.ENTITY_ARROW_SHOOT, 1.0f, 0.7f);
        int arrows = 6 + context.spellLevel() * 2;
        for (int i = 0; i < arrows; i++) {
            Location spawn = target.clone().add((Math.random() - 0.5) * 4, 8 + Math.random() * 4, (Math.random() - 0.5) * 4);
            Arrow arrow = caster.getWorld().spawn(spawn, Arrow.class);
            arrow.setShooter(caster);
            arrow.setDamage(4 + context.spellLevel());
            arrow.setVelocity(new org.bukkit.util.Vector(0, -1.5, 0));
            caster.getWorld().spawnParticle(Particle.CRIT, spawn, 2, 0.1, 0.1, 0.1, 0);
        }
    }
}
