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
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public final class ArcaneBoltSpell implements Spell {

    @Override
    public String id() {
        return "arcane_bolt";
    }

    @Override
    public String displayName() {
        return "Arcane Bolt";
    }

    @Override
    public Component description() {
        return Component.text("Fire a piercing bolt of arcane energy.", NamedTextColor.GRAY);
    }

    @Override
    public RpgClass requiredClass() {
        return RpgClass.MAGE;
    }

    @Override
    public int manaCost(Player caster, int spellLevel) {
        return 12;
    }

    @Override
    public long cooldownMillis(int spellLevel) {
        return 1200;
    }

    @Override
    public int requiredLevel() {
        return 3;
    }

    @Override
    public void cast(SpellContext context) {
        Player caster = context.caster();
        Location start = caster.getEyeLocation();
        Vector direction = start.getDirection().normalize();
        caster.getWorld().playSound(start, Sound.ENTITY_EVOKER_CAST_SPELL, 1.0f, 1.4f);

        for (double step = 0; step < 20; step += 0.5) {
            Location point = start.clone().add(direction.clone().multiply(step));
            caster.getWorld().spawnParticle(Particle.ENCHANT, point, 3, 0.05, 0.05, 0.05, 0.1);
            for (LivingEntity entity : point.getNearbyLivingEntities(1.2)) {
                if (!entity.equals(caster)) {
                    entity.damage(10 + context.spellLevel() * 3, caster);
                    return;
                }
            }
        }
    }
}
