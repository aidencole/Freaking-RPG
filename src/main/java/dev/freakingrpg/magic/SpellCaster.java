package dev.freakingrpg.magic;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.player.PlayerProfile;
import dev.freakingrpg.player.PlayerProfileManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

public final class SpellCaster {

    private final FreakingRpgPlugin plugin;
    private final SpellRegistry registry;
    private final PlayerProfileManager profiles;

    public SpellCaster(FreakingRpgPlugin plugin, SpellRegistry registry, PlayerProfileManager profiles) {
        this.plugin = plugin;
        this.registry = registry;
        this.profiles = profiles;
    }

    public boolean cast(Player player, String spellId) {
        PlayerProfile profile = profiles.getOrCreate(player);
        if (!profile.hasClass()) {
            player.sendMessage(plugin.brandedMessage("Choose a class first — open /frpg menu."));
            return false;
        }

        Spell spell = registry.find(spellId).orElse(null);
        if (spell == null) {
            return false;
        }

        if (spell.requiredClass() != profile.rpgClass()) {
            player.sendMessage(plugin.brandedMessage("That spell belongs to another class."));
            return false;
        }

        int spellLevel = profile.spellLevel(spellId);
        if (profile.level() < spell.requiredLevel()) {
            player.sendMessage(plugin.brandedMessage(
                "Requires level " + spell.requiredLevel() + " (you are " + profile.level() + ")."
            ));
            return false;
        }

        if (profile.isOnCooldown(spellId)) {
            long seconds = (profile.cooldownRemaining(spellId) + 999) / 1000;
            player.sendMessage(plugin.brandedMessage(spell.displayName() + " on cooldown: " + seconds + "s"));
            return false;
        }

        int manaCost = spell.manaCost(player, spellLevel);
        if (!profile.spendMana(manaCost)) {
            player.sendMessage(plugin.brandedMessage("Not enough mana (" + profile.mana() + "/" + profile.maxMana() + ")."));
            return false;
        }

        SpellContext context = new SpellContext(plugin, player, profile, spell, spellLevel);
        spell.cast(context);
        profile.setCooldown(spellId, spell.cooldownMillis(spellLevel));
        player.sendActionBar(Component.text("✦ " + spell.displayName(), spell.color()));
        return true;
    }

    public SpellRegistry registry() {
        return registry;
    }
}
