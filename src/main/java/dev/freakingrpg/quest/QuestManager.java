package dev.freakingrpg.quest;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.player.PlayerProfile;
import dev.freakingrpg.player.PlayerProfileManager;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

public final class QuestManager {

    private final FreakingRpgPlugin plugin;
    private final PlayerProfileManager profiles;
    private final Map<String, QuestDefinition> quests = new LinkedHashMap<>();
    private final Map<UUID, Map<String, ActiveQuest>> activeQuests = new HashMap<>();

    public QuestManager(FreakingRpgPlugin plugin, PlayerProfileManager profiles) {
        this.plugin = plugin;
        this.profiles = profiles;
        register(QuestDefinition.cryptCleansing());
    }

    public void register(QuestDefinition quest) {
        quests.put(quest.id(), quest);
    }

    public Optional<QuestDefinition> find(String id) {
        return Optional.ofNullable(quests.get(id));
    }

    public boolean startQuest(Player player, String questId) {
        QuestDefinition quest = quests.get(questId);
        if (quest == null) {
            return false;
        }
        PlayerProfile profile = profiles.getOrCreate(player);
        if (profile.level() < quest.levelRequirement()) {
            player.sendMessage(plugin.brandedMessage("Requires level " + quest.levelRequirement() + "."));
            return false;
        }
        Map<String, ActiveQuest> playerQuests = activeQuests.computeIfAbsent(player.getUniqueId(), ignored -> new HashMap<>());
        if (playerQuests.containsKey(questId)) {
            player.sendMessage(plugin.brandedMessage("Quest already active."));
            return false;
        }
        playerQuests.put(questId, new ActiveQuest(quest));
        player.sendMessage(plugin.brandedMessage("Quest started: " + quest.title()));
        return true;
    }

    public void onMobKill(Player player) {
        progress(player, "kill_mobs", 1);
    }

    public void onDungeonCleared(Player player) {
        progress(player, "clear_dungeon", 1);
    }

    private void progress(Player player, String objectiveType, int amount) {
        Map<String, ActiveQuest> playerQuests = activeQuests.get(player.getUniqueId());
        if (playerQuests == null) {
            return;
        }
        for (ActiveQuest active : playerQuests.values()) {
            if (active.progress(objectiveType, amount)) {
                complete(player, active);
            }
        }
    }

    private void complete(Player player, ActiveQuest active) {
        PlayerProfile profile = profiles.getOrCreate(player);
        profile.addExperience(active.definition().xpReward());
        player.sendMessage(plugin.brandedMessage(
            "Quest complete: " + active.definition().title() + " (+" + active.definition().xpReward() + " XP)"
        ));
        activeQuests.get(player.getUniqueId()).remove(active.definition().id());
    }

    public Map<String, ActiveQuest> active(Player player) {
        return activeQuests.getOrDefault(player.getUniqueId(), Map.of());
    }

    public static final class ActiveQuest {
        private final QuestDefinition definition;
        private final Map<String, Integer> progress = new HashMap<>();

        public ActiveQuest(QuestDefinition definition) {
            this.definition = definition;
            for (QuestObjective objective : definition.objectives()) {
                progress.put(objective.type(), 0);
            }
        }

        public QuestDefinition definition() {
            return definition;
        }

        public int progressOf(String type) {
            return progress.getOrDefault(type, 0);
        }

        public boolean progress(String type, int amount) {
            if (!progress.containsKey(type)) {
                return false;
            }
            int next = progress.get(type) + amount;
            progress.put(type, next);
            for (QuestObjective objective : definition.objectives()) {
                if (objective.type().equals(type) && next < objective.required()) {
                    return false;
                }
            }
            return definition.objectives().stream().allMatch(objective ->
                progress.getOrDefault(objective.type(), 0) >= objective.required()
            );
        }

        public Component statusLine() {
            QuestObjective objective = definition.objectives().get(0);
            return Component.text(definition.title() + ": ", NamedTextColor.GOLD)
                .append(Component.text(
                    progress.getOrDefault(objective.type(), 0) + "/" + objective.required(),
                    NamedTextColor.YELLOW
                ));
        }
    }
}
