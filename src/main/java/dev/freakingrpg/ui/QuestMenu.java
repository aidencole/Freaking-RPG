package dev.freakingrpg.ui;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.quest.QuestManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class QuestMenu extends Menu {

    public QuestMenu(FreakingRpgPlugin plugin, Player player) {
        super(plugin, player, Component.text("Quest Journal", NamedTextColor.YELLOW, TextDecoration.BOLD), 4);
    }

    @Override
    protected void build() {
        fillBorder(Material.YELLOW_STAINED_GLASS_PANE);
        var active = plugin.questManager().active(player);
        if (active.isEmpty()) {
            setItem(13, Material.BOOK, Component.text("No active quests", NamedTextColor.GRAY), null,
                Component.text("Talk to Quest Master Theron", NamedTextColor.DARK_GRAY));
        } else {
            int slot = 10;
            for (QuestManager.ActiveQuest quest : active.values()) {
                setItem(slot++, Material.WRITABLE_BOOK, Component.text(quest.definition().title(), NamedTextColor.GOLD),
                    null, quest.statusLine());
            }
        }
        setItem(31, Material.ARROW, Component.text("Back", NamedTextColor.GRAY), p -> new MainMenu(plugin, p).open());
    }
}
