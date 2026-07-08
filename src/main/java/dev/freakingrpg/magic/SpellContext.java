package dev.freakingrpg.magic;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.player.PlayerProfile;
import dev.freakingrpg.player.PlayerProfileManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

public final class SpellContext {

    private final FreakingRpgPlugin plugin;
    private final Player caster;
    private final PlayerProfile profile;
    private final Spell spell;
    private final int spellLevel;

    public SpellContext(FreakingRpgPlugin plugin, Player caster, PlayerProfile profile, Spell spell, int spellLevel) {
        this.plugin = plugin;
        this.caster = caster;
        this.profile = profile;
        this.spell = spell;
        this.spellLevel = spellLevel;
    }

    public FreakingRpgPlugin plugin() {
        return plugin;
    }

    public Player caster() {
        return caster;
    }

    public PlayerProfile profile() {
        return profile;
    }

    public Spell spell() {
        return spell;
    }

    public int spellLevel() {
        return spellLevel;
    }
}
