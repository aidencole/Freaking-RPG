package dev.freakingrpg.cinematic;

import dev.freakingrpg.FreakingRpgPlugin;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.title.Title;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class CutscenePlayer {

    private final FreakingRpgPlugin plugin;
    private final Set<UUID> inCutscene = new HashSet<>();

    public CutscenePlayer(FreakingRpgPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isInCutscene(Player player) {
        return inCutscene.contains(player.getUniqueId());
    }

    public void playIntro(Player player) {
        play(player, List.of(
            new CutsceneStep(0, "Freaking RPG", "Your legend begins..."),
            new CutsceneStep(40, "Choose Your Path", "Dungeons await those who dare."),
            new CutsceneStep(80, "Master Your Magic", "Spells and weapons bend to your class.")
        ));
    }

    public void play(Player player, List<CutsceneStep> steps) {
        if (inCutscene.contains(player.getUniqueId())) {
            return;
        }
        inCutscene.add(player.getUniqueId());
        GameMode previous = player.getGameMode();
        Location anchor = player.getLocation().clone();
        player.setGameMode(GameMode.ADVENTURE);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 10, false, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 200, 250, false, false, false));

        for (CutsceneStep step : steps) {
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (!player.isOnline()) {
                    return;
                }
                player.showTitle(Title.title(step.title(), step.subtitle()));
                player.teleport(anchor);
            }, step.tick());
        }

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            inCutscene.remove(player.getUniqueId());
            if (player.isOnline()) {
                player.setGameMode(previous);
                player.removePotionEffect(PotionEffectType.SLOWNESS);
                player.removePotionEffect(PotionEffectType.JUMP_BOOST);
            }
        }, steps.get(steps.size() - 1).tick() + 40L);
    }

    public record CutsceneStep(long tick, net.kyori.adventure.text.Component title, net.kyori.adventure.text.Component subtitle) {
        public CutsceneStep(long tick, String title, String subtitle) {
            this(tick,
                net.kyori.adventure.text.Component.text(title, net.kyori.adventure.text.format.NamedTextColor.GOLD),
                net.kyori.adventure.text.Component.text(subtitle, net.kyori.adventure.text.format.NamedTextColor.GRAY)
            );
        }
    }
}
