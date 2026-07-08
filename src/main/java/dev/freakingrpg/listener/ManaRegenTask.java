package dev.freakingrpg.listener;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.player.PlayerProfile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;

public final class ManaRegenTask extends BukkitRunnable {

    private final FreakingRpgPlugin plugin;

    public ManaRegenTask(FreakingRpgPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            PlayerProfile profile = plugin.playerProfiles().getOrCreate(player);
            if (!profile.hasClass() || profile.mana() >= profile.maxMana()) {
                continue;
            }
            profile.regenMana(profile.rpgClass().manaRegen());
            player.sendActionBar(Component.text(
                "✦ " + profile.mana() + "/" + profile.maxMana() + " Mana",
                profile.rpgClass().color()
            ));
        }
    }
}
