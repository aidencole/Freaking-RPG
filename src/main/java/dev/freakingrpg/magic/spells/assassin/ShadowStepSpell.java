package dev.freakingrpg.magic.spells.assassin;

import dev.freakingrpg.magic.Spell;
import dev.freakingrpg.magic.SpellContext;
import dev.freakingrpg.player.RpgClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public final class ShadowStepSpell implements Spell {

    @Override
    public String id() {
        return "shadow_step";
    }

    @Override
    public String displayName() {
        return "Shadow Step";
    }

    @Override
    public Component description() {
        return Component.text("Blink forward through the shadows.", NamedTextColor.GRAY);
    }

    @Override
    public RpgClass requiredClass() {
        return RpgClass.ASSASSIN;
    }

    @Override
    public int manaCost(Player caster, int spellLevel) {
        return 20;
    }

    @Override
    public long cooldownMillis(int spellLevel) {
        return 4000;
    }

    @Override
    public int requiredLevel() {
        return 1;
    }

    @Override
    public void cast(SpellContext context) {
        Player caster = context.caster();
        Location from = caster.getLocation();
        Location to = from.clone().add(from.getDirection().multiply(6 + context.spellLevel()));
        to.setY(to.getWorld().getHighestBlockYAt(to) + 1);
        caster.getWorld().spawnParticle(Particle.SMOKE, from, 30, 0.3, 0.5, 0.3, 0.05);
        caster.getWorld().playSound(from, Sound.ENTITY_ENDERMAN_TELEPORT, 0.8f, 1.5f);
        caster.teleport(to);
        caster.getWorld().spawnParticle(Particle.SMOKE, to, 30, 0.3, 0.5, 0.3, 0.05);
    }
}
