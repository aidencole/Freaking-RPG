package dev.freakingrpg.quest;

public final class QuestObjective {

    private final String type;
    private final String description;
    private final int required;

    public QuestObjective(String type, String description, int required) {
        this.type = type;
        this.description = description;
        this.required = required;
    }

    public String type() {
        return type;
    }

    public String description() {
        return description;
    }

    public int required() {
        return required;
    }
}
