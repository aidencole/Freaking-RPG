package dev.freakingrpg.player;

import dev.freakingrpg.FreakingRpgPlugin;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public final class PlayerProfileManager {

    private final FreakingRpgPlugin plugin;
    private final Map<UUID, PlayerProfile> profiles = new ConcurrentHashMap<>();
    private final File dataFolder;

    public PlayerProfileManager(FreakingRpgPlugin plugin) {
        this.plugin = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "players");
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
    }

    public PlayerProfile getOrCreate(UUID playerId) {
        return profiles.computeIfAbsent(playerId, this::load);
    }

    public PlayerProfile getOrCreate(Player player) {
        return getOrCreate(player.getUniqueId());
    }

    public void save(UUID playerId) {
        PlayerProfile profile = profiles.get(playerId);
        if (profile == null) {
            return;
        }
        File file = new File(dataFolder, playerId + ".yml");
        YamlConfiguration config = new YamlConfiguration();
        config.set("level", profile.level());
        config.set("experience", profile.experience());
        config.set("mana", profile.mana());
        config.set("skill-points", profile.skillPoints());
        config.set("class", profile.rpgClass() != null ? profile.rpgClass().name() : null);
        config.set("tutorial-complete", profile.tutorialComplete());
        config.set("dungeons-cleared", profile.dungeonsCleared());
        config.set("spell-levels", profile.spellLevels());
        try {
            config.save(file);
        } catch (IOException exception) {
            plugin.getLogger().warning("Failed to save profile for " + playerId + ": " + exception.getMessage());
        }
    }

    public void saveAll() {
        for (UUID playerId : profiles.keySet()) {
            save(playerId);
        }
    }

    public void unload(UUID playerId) {
        save(playerId);
        profiles.remove(playerId);
    }

    private PlayerProfile load(UUID playerId) {
        File file = new File(dataFolder, playerId + ".yml");
        PlayerProfile profile = new PlayerProfile(playerId);
        if (!file.exists()) {
            return profile;
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        profile.setLevel(config.getInt("level", 1));
        profile.setExperience(config.getInt("experience", 0));
        profile.setRpgClass(RpgClass.fromString(config.getString("class")));
        profile.setSkillPoints(config.getInt("skill-points", 0));
        profile.setTutorialComplete(config.getBoolean("tutorial-complete", false));
        profile.setDungeonsCleared(config.getInt("dungeons-cleared", 0));
        if (config.contains("mana")) {
            profile.setMana(config.getInt("mana"));
        }
        if (config.contains("spell-levels") && config.getConfigurationSection("spell-levels") != null) {
            for (String key : config.getConfigurationSection("spell-levels").getKeys(false)) {
                profile.setSpellLevel(key, config.getInt("spell-levels." + key));
            }
        }
        return profile;
    }
}
