package dev.freakingrpg.core;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.boss.BossDefinition;
import dev.freakingrpg.dungeon.DungeonTheme;
import dev.freakingrpg.ui.MainMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class FrpgCommand implements CommandExecutor, TabCompleter {

    private final FreakingRpgPlugin plugin;

    public FrpgCommand(FreakingRpgPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sendHelp(sender);
            return true;
        }

        return switch (args[0].toLowerCase(Locale.ROOT)) {
            case "menu" -> handleMenu(sender);
            case "reload" -> handleReload(sender);
            case "boss" -> handleBoss(sender, args);
            case "dungeon" -> handleDungeon(sender, args);
            case "spell" -> handleSpell(sender, args);
            case "hub" -> handleHub(sender);
            default -> {
                sender.sendMessage(plugin.brandedMessage("Unknown subcommand. Use /frpg help."));
                yield true;
            }
        };
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(plugin.brandedMessage("Freaking RPG Commands:"));
        sender.sendMessage(plugin.brandedMessage("/frpg menu — Wynncraft-style main menu"));
        sender.sendMessage(plugin.brandedMessage("/frpg dungeon <crypt|cavern|arcane> — Enter a dungeon"));
        sender.sendMessage(plugin.brandedMessage("/frpg spell <id> — Cast a spell"));
        sender.sendMessage(plugin.brandedMessage("/frpg hub — Spawn RPG NPCs nearby"));
        sender.sendMessage(plugin.brandedMessage("/frpg boss list|spawn|stop"));
        sender.sendMessage(plugin.brandedMessage("/frpg reload"));
    }

    private boolean handleMenu(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.brandedMessage("Only players can open the menu."));
            return true;
        }
        new MainMenu(plugin, player).open();
        return true;
    }

    private boolean handleReload(CommandSender sender) {
        if (!sender.hasPermission("freakingrpg.admin")) {
            sender.sendMessage(plugin.brandedMessage("You do not have permission to reload."));
            return true;
        }
        plugin.reloadConfig();
        sender.sendMessage(plugin.brandedMessage("Configuration reloaded."));
        return true;
    }

    private boolean handleHub(CommandSender sender) {
        if (!sender.hasPermission("freakingrpg.admin")) {
            sender.sendMessage(plugin.brandedMessage("Admin only."));
            return true;
        }
        if (!(sender instanceof Player player)) {
            return true;
        }
        plugin.npcManager().spawnHubNpcs(player.getLocation());
        sender.sendMessage(plugin.brandedMessage("Spawned RPG hub NPCs."));
        return true;
    }

    private boolean handleDungeon(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.brandedMessage("Only players can enter dungeons."));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(plugin.brandedMessage("Use /frpg dungeon <crypt|cavern|arcane>."));
            return true;
        }
        DungeonTheme theme = switch (args[1].toLowerCase(Locale.ROOT)) {
            case "crypt" -> DungeonTheme.CRYPT;
            case "cavern" -> DungeonTheme.CAVERN;
            case "arcane" -> DungeonTheme.ARCANE;
            default -> null;
        };
        if (theme == null) {
            sender.sendMessage(plugin.brandedMessage("Unknown dungeon theme."));
            return true;
        }
        plugin.dungeonManager().enter(player, theme);
        return true;
    }

    private boolean handleSpell(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.brandedMessage("Only players can cast spells."));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(plugin.brandedMessage("Use /frpg spell <id>."));
            return true;
        }
        plugin.spellCaster().cast(player, args[1].toLowerCase(Locale.ROOT));
        return true;
    }

    private boolean handleBoss(CommandSender sender, String[] args) {
        if (!sender.hasPermission("freakingrpg.boss")) {
            sender.sendMessage(plugin.brandedMessage("You do not have permission to manage bosses."));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(plugin.brandedMessage("Use /frpg boss list|spawn|stop."));
            return true;
        }
        return switch (args[1].toLowerCase(Locale.ROOT)) {
            case "list" -> handleBossList(sender);
            case "spawn" -> handleBossSpawn(sender, args);
            case "stop" -> handleBossStop(sender);
            default -> {
                sender.sendMessage(plugin.brandedMessage("Use /frpg boss list|spawn|stop."));
                yield true;
            }
        };
    }

    private boolean handleBossList(CommandSender sender) {
        var bosses = plugin.bossManager().registry().all();
        sender.sendMessage(plugin.brandedMessage("Available bosses:"));
        for (BossDefinition definition : bosses) {
            sender.sendMessage(plugin.brandedMessage("- " + definition.id() + " (" + definition.maxHealth() + " HP)"));
        }
        return true;
    }

    private boolean handleBossSpawn(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.brandedMessage("Only players can spawn bosses."));
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage(plugin.brandedMessage("Use /frpg boss spawn <id>."));
            return true;
        }
        String bossId = args[2].toLowerCase(Locale.ROOT);
        var spawned = plugin.bossManager().spawn(bossId, player.getLocation(), player);
        if (spawned.isEmpty()) {
            sender.sendMessage(plugin.brandedMessage("Unknown boss id or spawn failed: " + bossId));
            return true;
        }
        sender.sendMessage(plugin.brandedMessage("Spawned " + bossId + "."));
        return true;
    }

    private boolean handleBossStop(CommandSender sender) {
        int count = plugin.bossManager().activeInstances().size();
        plugin.bossManager().stopAll();
        sender.sendMessage(plugin.brandedMessage("Stopped " + count + " active boss fight(s)."));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(List.of("help", "menu", "boss", "dungeon", "spell", "hub", "reload"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("boss")) {
            return filter(List.of("list", "spawn", "stop"), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("dungeon")) {
            return filter(List.of("crypt", "cavern", "arcane"), args[1]);
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("boss") && args[1].equalsIgnoreCase("spawn")) {
            List<String> ids = new ArrayList<>();
            plugin.bossManager().registry().all().forEach(definition -> ids.add(definition.id()));
            return filter(ids, args[2]);
        }
        return List.of();
    }

    private static List<String> filter(List<String> options, String prefix) {
        return options.stream()
            .filter(option -> option.startsWith(prefix.toLowerCase(Locale.ROOT)))
            .toList();
    }
}
