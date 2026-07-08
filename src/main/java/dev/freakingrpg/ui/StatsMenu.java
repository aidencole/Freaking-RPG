package dev.freakingrpg.ui;

import dev.freakingrpg.FreakingRpgPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class StatsMenu extends Menu {

    public StatsMenu(FreakingRpgPlugin plugin, Player player) {
        super(plugin, player, Component.text("Character Stats", NamedTextColor.GREEN, TextDecoration.BOLD), 3);
    }

    @Override
    protected void build() {
        fillBorder(Material.LIME_STAINED_GLASS_PANE);
        var profile = plugin.playerProfiles().getOrCreate(player);
        setItem(13, Material.EXPERIENCE_BOTTLE, Component.text(player.getName(), NamedTextColor.GOLD), null,
            Component.text("Level: " + profile.level(), NamedTextColor.YELLOW),
            Component.text("XP: " + profile.experience() + "/" + profile.experienceToNext(), NamedTextColor.GRAY),
            Component.text("Mana: " + profile.mana() + "/" + profile.maxMana(), NamedTextColor.AQUA),
            Component.text("Skill Points: " + profile.skillPoints(), NamedTextColor.LIGHT_PURPLE),
            Component.text("Dungeons Cleared: " + profile.dungeonsCleared(), NamedTextColor.RED),
            profile.hasClass()
                ? Component.text("Class: " + profile.rpgClass().displayName(), profile.rpgClass().color())
                : Component.text("Class: None", NamedTextColor.DARK_GRAY)
        );
        setItem(22, Material.ARROW, Component.text("Back", NamedTextColor.GRAY), p -> new MainMenu(plugin, p).open());
    }
}
