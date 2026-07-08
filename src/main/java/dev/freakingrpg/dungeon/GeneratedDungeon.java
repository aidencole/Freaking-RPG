package dev.freakingrpg.dungeon;

import java.util.List;

public final class GeneratedDungeon {

    private final DungeonTheme theme;
    private final int seed;
    private final List<DungeonRoom> rooms;

    public GeneratedDungeon(DungeonTheme theme, int seed, List<DungeonRoom> rooms) {
        this.theme = theme;
        this.seed = seed;
        this.rooms = List.copyOf(rooms);
    }

    public DungeonTheme theme() {
        return theme;
    }

    public int seed() {
        return seed;
    }

    public List<DungeonRoom> rooms() {
        return rooms;
    }

    public DungeonRoom spawnRoom() {
        return rooms.stream().filter(room -> room.type() == RoomType.SPAWN).findFirst().orElse(rooms.get(0));
    }

    public DungeonRoom bossRoom() {
        return rooms.stream().filter(room -> room.type() == RoomType.BOSS).findFirst().orElse(rooms.get(rooms.size() - 1));
    }
}
