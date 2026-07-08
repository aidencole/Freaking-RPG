package dev.freakingrpg.ui;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.item.LootGenerator;
import dev.freakingrpg.player.RpgClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class ClassSelectMenu extends Menu {

    public ClassSelectMenu(FreakingRpgPlugin plugin, Player player) {
        super(plugin, player, Component.text("Choose Your Class", NamedTextColor.GOLD, TextDecoration.BOLD), 3);
    }

    @Override
    protected void build() {
        fillBorder(Material.GRAY_STAINED_GLASS_PANE);
        setClass(11, RpgClass.WARRIOR);
        setClass(13, RpgClass.MAGE);
        setClass(15, RpgClass.ARCHER);
        setClass(17, RpgClass.ASSASSIN);
        setItem(22, Material.ARROW, Component.text("Back", NamedTextColor.GRAY), p -> new MainMenu(plugin, p).open());
    }

    private void setClass(int slot, RpgClass rpgClass) {
        setItem(slot, rpgClass.icon(), rpgClass.displayComponent(), p -> selectClass(p, rpgClass),
            Component.text("HP x" + rpgClass.healthMult(), NamedTextColor.RED),
            Component.text("Mana x" + rpgClass.manaMult(), NamedTextColor.AQUA),
            Component.text("Speed x" + rpgClass.speedMult(), NamedTextColor.GREEN),
            Component.empty(),
            Component.text("Click to select", NamedTextColor.YELLOW)
        );
    }

    private void selectClass(Player player, RpgClass rpgClass) {
        var profile = plugin.playerProfiles().getOrCreate(player);
        profile.setRpgClass(rpgClass);
        profile.restoreMana();
        player.getInventory().addItem(LootGenerator.starterWeapon(plugin.rpgKeys(), rpgClass));
        player.sendMessage(plugin.brandedMessage("You are now a " + rpgClass.displayName() + "."));
        plugin.cutscenePlayer().playIntro(player);
        player.closeInventory();
    }
}
