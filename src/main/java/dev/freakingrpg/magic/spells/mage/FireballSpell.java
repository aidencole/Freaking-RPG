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
import org.bukkit.entity.SmallFireball;
import org.bukkit.util.Vector;

public final class FireballSpell implements Spell {

    @Override
    public String id() {
        return "fireball";
    }

    @Override
    public String displayName() {
        return "Fireball";
    }

    @Override
    public Component description() {
        return Component.text("Launch an explosive fireball.", NamedTextColor.GRAY);
    }

    @Override
    public RpgClass requiredClass() {
        return RpgClass.MAGE;
    }

    @Override
    public int manaCost(Player caster, int spellLevel) {
        return 18 - spellLevel;
    }

    @Override
    public long cooldownMillis(int spellLevel) {
        return 2500 - spellLevel * 150L;
    }

    @Override
    public int requiredLevel() {
        return 1;
    }

    @Override
    public void cast(SpellContext context) {
        Player caster = context.caster();
        Location eye = caster.getEyeLocation();
        SmallFireball fireball = caster.getWorld().spawn(eye, SmallFireball.class, projectile -> {
            projectile.setShooter(caster);
            projectile.setDirection(eye.getDirection());
            projectile.setYield(2.0f + context.spellLevel() * 0.3f);
        });
        fireball.setVelocity(eye.getDirection().multiply(1.4));
        caster.getWorld().playSound(eye, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.8f);
        caster.getWorld().spawnParticle(Particle.FLAME, eye, 20, 0.2, 0.2, 0.2, 0.05);
    }
}
