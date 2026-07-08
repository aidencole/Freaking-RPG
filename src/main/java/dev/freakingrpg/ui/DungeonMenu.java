package dev.freakingrpg.ui;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.dungeon.DungeonTheme;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class DungeonMenu extends Menu {

    public DungeonMenu(FreakingRpgPlugin plugin, Player player) {
        super(plugin, player, Component.text("Dungeon Portal", NamedTextColor.RED, TextDecoration.BOLD), 3);
    }

    @Override
    protected void build() {
        fillBorder(Material.RED_STAINED_GLASS_PANE);
        setTheme(11, DungeonTheme.CRYPT);
        setTheme(13, DungeonTheme.CAVERN);
        setTheme(15, DungeonTheme.ARCANE);
        setItem(22, Material.ARROW, Component.text("Back", NamedTextColor.GRAY), p -> new MainMenu(plugin, p).open());
    }

    private void setTheme(int slot, DungeonTheme theme) {
        setItem(slot, theme.floor(), theme.displayComponent(),
            p -> {
                plugin.dungeonManager().enter(p, theme);
                p.closeInventory();
            },
            Component.text("Procedurally generated rooms", NamedTextColor.GRAY),
            Component.text("Click to enter", NamedTextColor.YELLOW)
        );
    }
}
