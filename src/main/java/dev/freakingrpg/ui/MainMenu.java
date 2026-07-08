package dev.freakingrpg.ui;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.dungeon.DungeonTheme;
import dev.freakingrpg.player.PlayerProfile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class MainMenu extends Menu {

    public MainMenu(FreakingRpgPlugin plugin, Player player) {
        super(plugin, player, Component.text("Freaking RPG", NamedTextColor.GOLD, TextDecoration.BOLD), 5);
    }

    @Override
    protected void build() {
        fillBorder(Material.BLACK_STAINED_GLASS_PANE);
        PlayerProfile profile = plugin.playerProfiles().getOrCreate(player);

        setItem(4, Material.NETHER_STAR,
            Component.text("Freaking RPG", NamedTextColor.GOLD, TextDecoration.BOLD),
            null,
            Component.text("Level " + profile.level() + " | XP " + profile.experience() + "/" + profile.experienceToNext(), NamedTextColor.GRAY),
            profile.hasClass()
                ? Component.text("Class: " + profile.rpgClass().displayName(), profile.rpgClass().color())
                : Component.text("No class selected", NamedTextColor.RED)
        );

        setItem(20, Material.IRON_SWORD, Component.text("Class Selection", NamedTextColor.AQUA),
            p -> new ClassSelectMenu(plugin, p).open(),
            Component.text("Choose Warrior, Mage, Archer, or Assassin", NamedTextColor.GRAY));

        setItem(22, Material.BLAZE_POWDER, Component.text("Spell Book", NamedTextColor.LIGHT_PURPLE),
            p -> new SpellBookMenu(plugin, p).open(),
            Component.text("Cast and review your abilities", NamedTextColor.GRAY));

        setItem(24, Material.WRITABLE_BOOK, Component.text("Quest Journal", NamedTextColor.YELLOW),
            p -> new QuestMenu(plugin, p).open(),
            Component.text("Track active quests", NamedTextColor.GRAY));

        setItem(30, Material.STONE_BRICKS, Component.text("Dungeons", NamedTextColor.RED),
            p -> new DungeonMenu(plugin, p).open(),
            Component.text("Enter procedurally generated dungeons", NamedTextColor.GRAY));

        setItem(32, Material.PLAYER_HEAD, Component.text("Character Stats", NamedTextColor.GREEN),
            p -> new StatsMenu(plugin, p).open(),
            Component.text("View your RPG profile", NamedTextColor.GRAY));

        setItem(40, Material.BARRIER, Component.text("Close", NamedTextColor.RED), Player::closeInventory);
    }
}
