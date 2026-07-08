package dev.freakingrpg.ui;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.magic.Spell;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class SpellBookMenu extends Menu {

    public SpellBookMenu(FreakingRpgPlugin plugin, Player player) {
        super(plugin, player, Component.text("Spell Book", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD), 5);
    }

    @Override
    protected void build() {
        fillBorder(Material.PURPLE_STAINED_GLASS_PANE);
        var profile = plugin.playerProfiles().getOrCreate(player);
        if (!profile.hasClass()) {
            setItem(22, Material.BARRIER, Component.text("Choose a class first", NamedTextColor.RED),
                p -> new ClassSelectMenu(plugin, p).open());
            return;
        }

        int slot = 10;
        for (Spell spell : plugin.spellCaster().registry().forClass(profile.rpgClass())) {
            if (slot > 34) break;
            int currentSlot = slot;
            setItem(currentSlot, Material.ENCHANTED_BOOK, Component.text(spell.displayName(), spell.color()),
                p -> plugin.spellCaster().cast(p, spell.id()),
                spell.description(),
                Component.text("Mana: " + spell.manaCost(player, profile.spellLevel(spell.id())), NamedTextColor.AQUA),
                Component.text("Req. Level: " + spell.requiredLevel(), NamedTextColor.GRAY),
                Component.text("Click to cast", NamedTextColor.YELLOW)
            );
            slot++;
            if (slot % 9 == 8) slot += 2;
        }

        setItem(40, Material.ARROW, Component.text("Back", NamedTextColor.GRAY), p -> new MainMenu(plugin, p).open());
    }
}
