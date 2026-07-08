package dev.freakingrpg.quest;

import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public final class QuestDefinition {

    private final String id;
    private final String title;
    private final Component description;
    private final List<QuestObjective> objectives;
    private final int xpReward;
    private final int levelRequirement;

    public QuestDefinition(String id, String title, Component description, List<QuestObjective> objectives, int xpReward, int levelRequirement) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.objectives = objectives;
        this.xpReward = xpReward;
        this.levelRequirement = levelRequirement;
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    public Component description() {
        return description;
    }

    public List<QuestObjective> objectives() {
        return objectives;
    }

    public int xpReward() {
        return xpReward;
    }

    public int levelRequirement() {
        return levelRequirement;
    }

    public static QuestDefinition cryptCleansing() {
        return new QuestDefinition(
            "crypt_cleansing",
            "Crypt Cleansing",
            Component.text("Slay 10 dungeon creatures to calm the crypt.", NamedTextColor.GRAY),
            List.of(new QuestObjective("kill_mobs", "Slay dungeon creatures", 10)),
            250,
            1
        );
    }
}
