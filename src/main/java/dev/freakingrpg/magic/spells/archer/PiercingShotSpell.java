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
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public final class PiercingShotSpell implements Spell {

    @Override
    public String id() {
        return "piercing_shot";
    }

    @Override
    public String displayName() {
        return "Piercing Shot";
    }

    @Override
    public Component description() {
        return Component.text("Fire a high-damage arrow that pierces targets.", NamedTextColor.GRAY);
    }

    @Override
    public RpgClass requiredClass() {
        return RpgClass.ARCHER;
    }

    @Override
    public int manaCost(Player caster, int spellLevel) {
        return 16;
    }

    @Override
    public long cooldownMillis(int spellLevel) {
        return 3000;
    }

    @Override
    public int requiredLevel() {
        return 5;
    }

    @Override
    public void cast(SpellContext context) {
        Player caster = context.caster();
        Location eye = caster.getEyeLocation();
        Arrow arrow = caster.getWorld().spawn(eye, Arrow.class);
        arrow.setShooter(caster);
        arrow.setDamage(12 + context.spellLevel() * 3);
        arrow.setVelocity(eye.getDirection().multiply(3));
        arrow.setPierceLevel(3);
        arrow.setCritical(true);
        caster.getWorld().playSound(eye, Sound.ENTITY_ARROW_SHOOT, 1.0f, 0.5f);
        caster.getWorld().spawnParticle(Particle.SWEEP_ATTACK, eye, 5, 0.1, 0.1, 0.1, 0);
    }
}
