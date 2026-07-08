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
import org.bukkit.util.Vector;

public final class ShieldBashSpell implements Spell {

    @Override
    public String id() {
        return "shield_bash";
    }

    @Override
    public String displayName() {
        return "Shield Bash";
    }

    @Override
    public Component description() {
        return Component.text("Bash forward, damaging and stunning foes.", NamedTextColor.GRAY);
    }

    @Override
    public RpgClass requiredClass() {
        return RpgClass.WARRIOR;
    }

    @Override
    public int manaCost(Player caster, int spellLevel) {
        return 15;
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
        Vector dash = caster.getLocation().getDirection().setY(0).normalize().multiply(1.2);
        caster.setVelocity(dash);
        caster.getWorld().playSound(caster.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1.0f, 0.6f);
        caster.getWorld().spawnParticle(Particle.CRIT, caster.getLocation(), 20, 1, 0.5, 1, 0.1);
        for (LivingEntity entity : caster.getLocation().getNearbyLivingEntities(3)) {
            if (!entity.equals(caster)) {
                entity.damage(8 + context.spellLevel() * 2, caster);
                entity.setVelocity(dash.clone().multiply(0.8).setY(0.3));
            }
        }
    }
}
