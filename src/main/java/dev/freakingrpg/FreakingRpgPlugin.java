package dev.freakingrpg;

import dev.freakingrpg.boss.BossKeys;
import dev.freakingrpg.boss.BossListener;
import dev.freakingrpg.boss.BossManager;
import dev.freakingrpg.boss.BossRegistry;
import dev.freakingrpg.boss.astronomer.AstronomerArenaService;
import dev.freakingrpg.cinematic.CutscenePlayer;
import dev.freakingrpg.core.FrpgCommand;
import dev.freakingrpg.core.RpgKeys;
import dev.freakingrpg.dungeon.DungeonManager;
import dev.freakingrpg.listener.CombatListener;
import dev.freakingrpg.listener.ManaRegenTask;
import dev.freakingrpg.listener.RpgListener;
import dev.freakingrpg.magic.SpellCaster;
import dev.freakingrpg.magic.SpellRegistry;
import dev.freakingrpg.mob.CustomMobSpawner;
import dev.freakingrpg.npc.NpcManager;
import dev.freakingrpg.player.PlayerProfileManager;
import dev.freakingrpg.presentation.PresentationServices;
import dev.freakingrpg.quest.QuestManager;
import dev.freakingrpg.vfx.VfxRunner;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.plugin.java.JavaPlugin;

public final class FreakingRpgPlugin extends JavaPlugin {

    private RpgKeys rpgKeys;
    private PlayerProfileManager playerProfiles;
    private SpellRegistry spellRegistry;
    private SpellCaster spellCaster;
    private CustomMobSpawner mobSpawner;
    private DungeonManager dungeonManager;
    private NpcManager npcManager;
    private QuestManager questManager;
    private CutscenePlayer cutscenePlayer;
    private BossManager bossManager;
    private VfxRunner vfxRunner;
    private PresentationServices presentation;
    private AstronomerArenaService astronomerArenaService;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        rpgKeys = new RpgKeys(this);
        playerProfiles = new PlayerProfileManager(this);
        spellRegistry = new SpellRegistry();
        spellCaster = new SpellCaster(this, spellRegistry, playerProfiles);
        mobSpawner = new CustomMobSpawner(rpgKeys);
        dungeonManager = new DungeonManager(this, mobSpawner);
        npcManager = new NpcManager(rpgKeys);
        questManager = new QuestManager(this, playerProfiles);
        cutscenePlayer = new CutscenePlayer(this);

        vfxRunner = new VfxRunner(this);
        presentation = new PresentationServices(this);
        astronomerArenaService = new AstronomerArenaService(this);

        BossRegistry registry = new BossRegistry();
        BossKeys keys = new BossKeys(this);
        bossManager = new BossManager(this, registry, keys);

        var pm = getServer().getPluginManager();
        pm.registerEvents(new BossListener(bossManager), this);
        pm.registerEvents(new RpgListener(this, rpgKeys), this);
        pm.registerEvents(new CombatListener(this, rpgKeys), this);

        new ManaRegenTask(this).runTaskTimer(this, 40L, 40L);

        var command = getCommand("frpg");
        if (command != null) {
            var executor = new FrpgCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        } else {
            getLogger().severe("Command /frpg is missing from plugin.yml.");
        }

        getLogger().info("Freaking RPG enabled — classes, magic, dungeons, loot, NPCs, quests, bosses.");
    }

    @Override
    public void onDisable() {
        if (bossManager != null) {
            bossManager.shutdown();
        }
        if (vfxRunner != null) {
            vfxRunner.shutdown();
        }
        if (playerProfiles != null) {
            playerProfiles.saveAll();
        }
        getLogger().info("Freaking RPG disabled.");
    }

    public RpgKeys rpgKeys() {
        return rpgKeys;
    }

    public PlayerProfileManager playerProfiles() {
        return playerProfiles;
    }

    public SpellCaster spellCaster() {
        return spellCaster;
    }

    public CustomMobSpawner mobSpawner() {
        return mobSpawner;
    }

    public DungeonManager dungeonManager() {
        return dungeonManager;
    }

    public NpcManager npcManager() {
        return npcManager;
    }

    public QuestManager questManager() {
        return questManager;
    }

    public CutscenePlayer cutscenePlayer() {
        return cutscenePlayer;
    }

    public BossManager bossManager() {
        return bossManager;
    }

    public VfxRunner vfxRunner() {
        return vfxRunner;
    }

    public PresentationServices presentation() {
        return presentation;
    }

    public AstronomerArenaService astronomerArenaService() {
        return astronomerArenaService;
    }

    public Component brandedMessage(String message) {
        return Component.text("[Freaking RPG] ", NamedTextColor.GOLD)
            .append(Component.text(message, NamedTextColor.YELLOW));
    }
}
