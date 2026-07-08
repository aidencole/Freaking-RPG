package dev.freakingrpg.player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerProfile {

    private final UUID playerId;
    private RpgClass rpgClass;
    private int level;
    private int experience;
    private int mana;
    private int maxMana;
    private int skillPoints;
    private final Map<String, Integer> spellLevels = new HashMap<>();
    private final Map<String, Long> spellCooldowns = new HashMap<>();
    private boolean tutorialComplete;
    private int dungeonsCleared;

    public PlayerProfile(UUID playerId) {
        this.playerId = playerId;
        this.level = 1;
        this.experience = 0;
        this.mana = 0;
        this.maxMana = 0;
        this.skillPoints = 0;
    }

    public UUID playerId() {
        return playerId;
    }

    public RpgClass rpgClass() {
        return rpgClass;
    }

    public void setRpgClass(RpgClass rpgClass) {
        this.rpgClass = rpgClass;
        recalculateMana();
    }

    public int level() {
        return level;
    }

    public int experience() {
        return experience;
    }

    public int experienceToNext() {
        return 100 + (level * 50);
    }

    public int mana() {
        return mana;
    }

    public int maxMana() {
        return maxMana;
    }

    public int skillPoints() {
        return skillPoints;
    }

    public boolean hasClass() {
        return rpgClass != null;
    }

    public boolean tutorialComplete() {
        return tutorialComplete;
    }

    public void setTutorialComplete(boolean tutorialComplete) {
        this.tutorialComplete = tutorialComplete;
    }

    public int dungeonsCleared() {
        return dungeonsCleared;
    }

    public void incrementDungeonsCleared() {
        dungeonsCleared++;
    }

    public Map<String, Integer> spellLevels() {
        return spellLevels;
    }

    public Map<String, Long> spellCooldowns() {
        return spellCooldowns;
    }

    public int spellLevel(String spellId) {
        return spellLevels.getOrDefault(spellId, 1);
    }

    public void setSpellLevel(String spellId, int level) {
        spellLevels.put(spellId, Math.max(1, level));
    }

    public boolean isOnCooldown(String spellId) {
        Long expiry = spellCooldowns.get(spellId);
        return expiry != null && expiry > System.currentTimeMillis();
    }

    public long cooldownRemaining(String spellId) {
        Long expiry = spellCooldowns.get(spellId);
        if (expiry == null) {
            return 0;
        }
        return Math.max(0, expiry - System.currentTimeMillis());
    }

    public void setCooldown(String spellId, long millis) {
        spellCooldowns.put(spellId, System.currentTimeMillis() + millis);
    }

    public void addExperience(int amount) {
        experience += amount;
        while (experience >= experienceToNext()) {
            experience -= experienceToNext();
            levelUp();
        }
    }

    private void levelUp() {
        level++;
        skillPoints++;
        recalculateMana();
        mana = maxMana;
    }

    public void recalculateMana() {
        if (rpgClass == null) {
            maxMana = 0;
            mana = 0;
            return;
        }
        maxMana = (int) ((rpgClass.baseMana() + level * 8) * rpgClass.manaMult());
        mana = Math.min(mana, maxMana);
        if (mana == 0) {
            mana = maxMana;
        }
    }

    public boolean spendMana(int cost) {
        if (mana < cost) {
            return false;
        }
        mana -= cost;
        return true;
    }

    public void regenMana(int amount) {
        mana = Math.min(maxMana, mana + amount);
    }

    public void restoreMana() {
        mana = maxMana;
    }

    public void setLevel(int level) {
        this.level = Math.max(1, level);
        recalculateMana();
    }

    public void setExperience(int experience) {
        this.experience = Math.max(0, experience);
    }

    public void setMana(int mana) {
        this.mana = Math.max(0, Math.min(maxMana, mana));
    }

    public void setSkillPoints(int skillPoints) {
        this.skillPoints = Math.max(0, skillPoints);
    }

    public void setDungeonsCleared(int dungeonsCleared) {
        this.dungeonsCleared = Math.max(0, dungeonsCleared);
    }
}
