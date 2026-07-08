package dev.freakingrpg.dungeon;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.mob.CustomMobSpawner;
import dev.freakingrpg.mob.CustomMobType;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public final class DungeonInstance {

    private final UUID id = UUID.randomUUID();
    private final GeneratedDungeon dungeon;
    private final Location origin;
    private final List<UUID> players = new ArrayList<>();
    private final List<UUID> spawnedMobs = new ArrayList<>();
    private boolean bossSpawned;
    private boolean cleared;

    public DungeonInstance(GeneratedDungeon dungeon, Location origin) {
        this.dungeon = dungeon;
        this.origin = origin;
    }

    public UUID id() {
        return id;
    }

    public GeneratedDungeon dungeon() {
        return dungeon;
    }

    public Location origin() {
        return origin;
    }

    public List<UUID> players() {
        return players;
    }

    public boolean isCleared() {
        return cleared;
    }

    public void markCleared() {
        cleared = true;
    }

    public void addPlayer(UUID playerId) {
        players.add(playerId);
    }

    public void removePlayer(UUID playerId) {
        players.remove(playerId);
    }

    public Location spawnPoint() {
        DungeonRoom spawn = dungeon.spawnRoom();
        return roomCenter(spawn).add(0, 1, 0);
    }

    public Location bossPoint() {
        return roomCenter(dungeon.bossRoom()).add(0, 1, 0);
    }

    public void populate(FreakingRpgPlugin plugin, CustomMobSpawner mobSpawner) {
        for (DungeonRoom room : dungeon.rooms()) {
            if (room.type() == RoomType.SPAWN) {
                continue;
            }
            Location center = roomCenter(room);
            int mobCount = switch (room.type()) {
                case NORMAL -> 2;
                case TREASURE -> 1;
                case DECORATION -> 1;
                case BOSS -> 0;
                default -> 0;
            };
            for (int i = 0; i < mobCount; i++) {
                CustomMobType type = switch (room.type()) {
                    case TREASURE -> CustomMobType.ARCANE_WISP;
                    case BOSS -> CustomMobType.DUNGEON_GUARDIAN;
                    default -> Math.random() < 0.5 ? CustomMobType.SHADOW_STALKER : CustomMobType.CAVERN_BRUTE;
                };
                Location spawn = center.clone().add((Math.random() - 0.5) * 4, 0, (Math.random() - 0.5) * 4);
                spawnedMobs.add(mobSpawner.spawn(spawn, type).getUniqueId());
            }
        }
    }

    public void spawnBoss(CustomMobSpawner mobSpawner) {
        if (bossSpawned) {
            return;
        }
        bossSpawned = true;
        spawnedMobs.add(mobSpawner.spawn(bossPoint(), CustomMobType.DUNGEON_GUARDIAN).getUniqueId());
    }

    private Location roomCenter(DungeonRoom room) {
        World world = origin.getWorld();
        int baseX = origin.getBlockX() + room.gridX() * 16 + room.width() / 2;
        int baseZ = origin.getBlockZ() + room.gridZ() * 16 + room.depth() / 2;
        return new Location(world, baseX + 0.5, origin.getBlockY() + 1, baseZ + 0.5);
    }
}
