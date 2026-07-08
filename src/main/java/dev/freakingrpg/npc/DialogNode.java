package dev.freakingrpg.npc;

import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;

public final class DialogNode {

    private final String id;
    private final Component text;
    private final List<DialogChoice> choices;
    private final String questTrigger;
    private final String cutsceneTrigger;

    public DialogNode(String id, Component text, List<DialogChoice> choices, String questTrigger, String cutsceneTrigger) {
        this.id = id;
        this.text = text;
        this.choices = choices;
        this.questTrigger = questTrigger;
        this.cutsceneTrigger = cutsceneTrigger;
    }

    public String id() {
        return id;
    }

    public Component text() {
        return text;
    }

    public List<DialogChoice> choices() {
        return choices;
    }

    public String questTrigger() {
        return questTrigger;
    }

    public String cutsceneTrigger() {
        return cutsceneTrigger;
    }

    public record DialogChoice(String label, String nextNodeId, Runnable action) {
    }
}
