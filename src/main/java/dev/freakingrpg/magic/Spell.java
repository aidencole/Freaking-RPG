package dev.freakingrpg.magic;

import dev.freakingrpg.player.RpgClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

public interface Spell {

    String id();

    String displayName();

    Component description();

    RpgClass requiredClass();

    int manaCost(Player caster, int spellLevel);

    long cooldownMillis(int spellLevel);

    int requiredLevel();

    void cast(SpellContext context);

    default NamedTextColor color() {
        return requiredClass().color();
    }
}
