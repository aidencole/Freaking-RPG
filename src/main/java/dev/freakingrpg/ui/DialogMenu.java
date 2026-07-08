package dev.freakingrpg.ui;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.npc.DialogNode;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class DialogMenu extends Menu {

    private final DialogNode node;
    private final String npcId;

    public DialogMenu(FreakingRpgPlugin plugin, Player player, String npcId, DialogNode node) {
        super(plugin, player, Component.text("Dialogue", NamedTextColor.GOLD, TextDecoration.BOLD), 3);
        this.npcId = npcId;
        this.node = node;
    }

    @Override
    protected void build() {
        fillBorder(Material.CYAN_STAINED_GLASS_PANE);
        List<Component> lore = new ArrayList<>();
        lore.add(node.text());
        setItem(4, Material.WRITABLE_BOOK, Component.text("...", NamedTextColor.WHITE), null, lore.toArray(Component[]::new));

        int slot = 11;
        for (DialogNode.DialogChoice choice : node.choices()) {
            int currentSlot = slot++;
            setItem(currentSlot, Material.PAPER, Component.text(choice.label(), NamedTextColor.AQUA), p -> {
                if (choice.nextNodeId() != null) {
                    plugin.npcManager().dialog(choice.nextNodeId()).ifPresentOrElse(
                        next -> new DialogMenu(plugin, p, npcId, next).open(),
                        () -> p.closeInventory()
                    );
                    return;
                }
                if ("Open Main Menu".equals(choice.label())) {
                    new MainMenu(plugin, p).open();
                    return;
                }
                if (node.questTrigger() != null && choice.label().startsWith("Accept")) {
                    plugin.questManager().startQuest(p, node.questTrigger());
                }
                if (node.cutsceneTrigger() != null && "guide_elena_start".equals(node.id())) {
                    plugin.cutscenePlayer().playIntro(p);
                }
                p.closeInventory();
            });
        }
    }
}
