package dev.freakingrpg.listener;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.core.RpgKeys;
import dev.freakingrpg.ui.DialogMenu;
import dev.freakingrpg.ui.MainMenu;
import dev.freakingrpg.ui.Menu;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.persistence.PersistentDataType;

public final class RpgListener implements Listener {

    private final FreakingRpgPlugin plugin;
    private final RpgKeys keys;

    public RpgListener(FreakingRpgPlugin plugin, RpgKeys keys) {
        this.plugin = plugin;
        this.keys = keys;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.playerProfiles().getOrCreate(player);
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) {
                return;
            }
            var profile = plugin.playerProfiles().getOrCreate(player);
            if (!profile.tutorialComplete()) {
                new MainMenu(plugin, player).open();
                profile.setTutorialComplete(true);
            }
        }, 40L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.dungeonManager().leave(event.getPlayer());
        plugin.playerProfiles().unload(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof Menu menu && event.getWhoClicked() instanceof Player player) {
            menu.handleClick(event);
        }
    }

    @EventHandler
    public void onNpcInteract(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Villager)) {
            return;
        }
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        plugin.npcManager().npcId(event.getRightClicked()).ifPresent(npcId ->
            plugin.npcManager().startDialog(npcId).ifPresent(node ->
                new DialogMenu(plugin, event.getPlayer(), npcId, node).open()
            )
        );
    }
}
