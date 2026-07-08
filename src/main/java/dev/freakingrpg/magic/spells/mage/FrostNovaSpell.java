package dev.freakingrpg.magic.spells.mage;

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

public final class FrostNovaSpell implements Spell {

    @Override
    public String id() {
        return "frost_nova";
    }

    @Override
    public String displayName() {
        return "Frost Nova";
    }

    @Override
    public Component description() {
        return Component.text("Freeze nearby enemies in place.", NamedTextColor.GRAY);
    }

    @Override
    public RpgClass requiredClass() {
        return RpgClass.MAGE;
    }

    @Override
    public int manaCost(Player caster, int spellLevel) {
        return 28 - spellLevel * 2;
    }

    @Override
    public long cooldownMillis(int spellLevel) {
        return 6000 - spellLevel * 300L;
    }

    @Override
    public int requiredLevel() {
        return 5;
    }

    @Override
    public void cast(SpellContext context) {
        Player caster = context.caster();
        double radius = 5 + context.spellLevel();
        caster.getWorld().playSound(caster.getLocation(), Sound.BLOCK_GLASS_BREAK, 1.0f, 0.5f);
        caster.getWorld().spawnParticle(Particle.SNOWFLAKE, caster.getLocation(), 80, radius * 0.4, 0.5, radius * 0.4, 0.02);
        for (LivingEntity entity : caster.getLocation().getNearbyLivingEntities(radius)) {
            if (entity.equals(caster)) {
                continue;
            }
            entity.damage(6 + context.spellLevel() * 2, caster);
            entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60 + context.spellLevel() * 10, 2));
        }
    }
}
