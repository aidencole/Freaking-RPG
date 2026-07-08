package dev.freakingrpg.npc;

import dev.freakingrpg.core.RpgKeys;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;

public final class NpcManager {

    private final RpgKeys keys;
    private final Map<String, DialogNode> dialogs = new LinkedHashMap<>();
    private final Map<String, Villager> spawnedNpcs = new LinkedHashMap<>();

    public NpcManager(RpgKeys keys) {
        this.keys = keys;
        registerDefaultDialogs();
    }

    public void spawnHubNpcs(Location base) {
        spawnNpc("guide_elena", "Guide Elena", base.clone().add(2, 0, 0));
        spawnNpc("merchant_borin", "Merchant Borin", base.clone().add(-2, 0, 0));
        spawnNpc("quest_theron", "Quest Master Theron", base.clone().add(0, 0, 2));
    }

    public Villager spawnNpc(String npcId, String displayName, Location location) {
        Villager villager = (Villager) location.getWorld().spawnEntity(location, EntityType.VILLAGER);
        villager.customName(Component.text(displayName, NamedTextColor.GOLD));
        villager.setCustomNameVisible(true);
        villager.setAI(false);
        villager.setInvulnerable(true);
        villager.setSilent(true);
        villager.setVillagerType(Villager.Type.PLAINS);
        villager.getPersistentDataContainer().set(keys.npcId(), PersistentDataType.STRING, npcId);
        spawnedNpcs.put(npcId, villager);
        return villager;
    }

    public Optional<DialogNode> startDialog(String npcId) {
        return Optional.ofNullable(dialogs.get(npcId + "_start"));
    }

    public Optional<DialogNode> dialog(String nodeId) {
        return Optional.ofNullable(dialogs.get(nodeId));
    }

    public Optional<String> npcId(org.bukkit.entity.Entity entity) {
        if (!entity.getPersistentDataContainer().has(keys.npcId(), PersistentDataType.STRING)) {
            return Optional.empty();
        }
        return Optional.of(entity.getPersistentDataContainer().get(keys.npcId(), PersistentDataType.STRING));
    }

    private void registerDefaultDialogs() {
        dialogs.put("guide_elena_start", new DialogNode(
            "guide_elena_start",
            Component.text("Welcome, traveler. Freaking RPG awaits — choose your class and descend into the dungeons.", NamedTextColor.YELLOW),
            List.of(
                new DialogNode.DialogChoice("Open Main Menu", null, null),
                new DialogNode.DialogChoice("Tell me about classes", "guide_elena_classes", null),
                new DialogNode.DialogChoice("Goodbye", null, null)
            ),
            null,
            "intro_cutscene"
        ));
        dialogs.put("guide_elena_classes", new DialogNode(
            "guide_elena_classes",
            Component.text("Warriors bash, Mages burn, Archers volley, Assassins vanish. Each has spells and weapons that synergize.", NamedTextColor.AQUA),
            List.of(new DialogNode.DialogChoice("Back", "guide_elena_start", null)),
            null,
            null
        ));
        dialogs.put("merchant_borin_start", new DialogNode(
            "merchant_borin_start",
            Component.text("Fine wares for fine adventurers. Clear dungeons — I'll pay well for what you find.", NamedTextColor.GOLD),
            List.of(
                new DialogNode.DialogChoice("Browse (coming soon)", null, null),
                new DialogNode.DialogChoice("Leave", null, null)
            ),
            null,
            null
        ));
        dialogs.put("quest_theron_start", new DialogNode(
            "quest_theron_start",
            Component.text("The crypts stir. Slay dungeon creatures and return when the halls are silent.", NamedTextColor.LIGHT_PURPLE),
            List.of(
                new DialogNode.DialogChoice("Accept: Crypt Cleansing", null, null),
                new DialogNode.DialogChoice("Decline", null, null)
            ),
            "crypt_cleansing",
            null
        ));
    }
}
