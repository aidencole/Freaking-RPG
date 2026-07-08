package dev.freakingrpg.dungeon;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

public final class DungeonGenerator {

    private static final int CELL_SIZE = 16;
    private static final int ROOM_HEIGHT = 7;

    private DungeonGenerator() {
    }

    public static GeneratedDungeon generate(DungeonTheme theme, int seed, int roomCount) {
        Random random = new Random(seed);
        List<DungeonRoom> rooms = new ArrayList<>();
        Set<String> occupied = new HashSet<>();
        int startX = 0;
        int startZ = 0;
        occupied.add(key(startX, startZ));
        rooms.add(new DungeonRoom(startX, startZ, RoomType.SPAWN, 12, 12, ROOM_HEIGHT));

        int placed = 1;
        List<int[]> frontier = new ArrayList<>();
        frontier.add(new int[] {startX, startZ});

        while (placed < roomCount && !frontier.isEmpty()) {
            int[] current = frontier.remove(random.nextInt(frontier.size()));
            int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            shuffle(directions, random);

            for (int[] dir : directions) {
                int nx = current[0] + dir[0];
                int nz = current[1] + dir[1];
                String cellKey = key(nx, nz);
                if (occupied.contains(cellKey)) {
                    continue;
                }
                RoomType type = pickRoomType(placed, roomCount, random);
                int width = 10 + random.nextInt(4);
                int depth = 10 + random.nextInt(4);
                rooms.add(new DungeonRoom(nx, nz, type, width, depth, ROOM_HEIGHT));
                occupied.add(cellKey);
                frontier.add(new int[] {nx, nz});
                placed++;
                break;
            }
        }

        if (!rooms.stream().anyMatch(room -> room.type() == RoomType.BOSS)) {
            DungeonRoom last = rooms.get(rooms.size() - 1);
            rooms.set(rooms.size() - 1, new DungeonRoom(last.gridX(), last.gridZ(), RoomType.BOSS, last.width(), last.depth(), last.height()));
        }

        return new GeneratedDungeon(theme, seed, rooms);
    }

    public static void build(World world, GeneratedDungeon dungeon, Location origin) {
        for (DungeonRoom room : dungeon.rooms()) {
            carveRoom(world, origin, dungeon.theme(), room);
        }
        connectRooms(world, origin, dungeon.rooms());
        decorate(world, origin, dungeon);
    }

    private static void carveRoom(World world, Location origin, DungeonTheme theme, DungeonRoom room) {
        int baseX = origin.getBlockX() + room.gridX() * CELL_SIZE;
        int baseZ = origin.getBlockZ() + room.gridZ() * CELL_SIZE;
        int baseY = origin.getBlockY();

        for (int x = 0; x < room.width(); x++) {
            for (int z = 0; z < room.depth(); z++) {
                for (int y = 0; y < room.height(); y++) {
                    Block block = world.getBlockAt(baseX + x, baseY + y, baseZ + z);
                    boolean isWall = x == 0 || z == 0 || x == room.width() - 1 || z == room.depth() - 1;
                    boolean isFloor = y == 0;
                    boolean isCeiling = y == room.height() - 1;

                    if (isFloor) {
                        block.setType(theme.floor(), false);
                    } else if (isCeiling) {
                        block.setType(theme.wall(), false);
                    } else if (isWall) {
                        block.setType(theme.wall(), false);
                    } else {
                        block.setType(Material.AIR, false);
                    }
                }
            }
        }

        if (room.type() == RoomType.SPAWN || room.type() == RoomType.TREASURE || room.type() == RoomType.BOSS) {
            Block light = world.getBlockAt(baseX + room.width() / 2, baseY + 1, baseZ + room.depth() / 2);
            light.setType(theme.light(), false);
        }
    }

    private static void connectRooms(World world, Location origin, List<DungeonRoom> rooms) {
        for (int i = 0; i < rooms.size() - 1; i++) {
            DungeonRoom a = rooms.get(i);
            DungeonRoom b = rooms.get(i + 1);
            int ax = origin.getBlockX() + a.gridX() * CELL_SIZE + a.width() / 2;
            int az = origin.getBlockZ() + a.gridZ() * CELL_SIZE + a.depth() / 2;
            int bx = origin.getBlockX() + b.gridX() * CELL_SIZE + b.width() / 2;
            int bz = origin.getBlockZ() + b.gridZ() * CELL_SIZE + b.depth() / 2;
            int y = origin.getBlockY() + 1;

            int xStep = Integer.compare(bx, ax);
            int zStep = Integer.compare(bz, az);
            int x = ax;
            int z = az;
            while (x != bx || z != bz) {
                for (int dy = 0; dy < 3; dy++) {
                    world.getBlockAt(x, y + dy, z).setType(Material.AIR, false);
                }
                world.getBlockAt(x, y - 1, z).setType(rooms.get(0).type() == RoomType.SPAWN ? Material.STONE_BRICKS : Material.DEEPSLATE_BRICKS, false);
                if (x != bx) {
                    x += xStep;
                } else {
                    z += zStep;
                }
            }
        }
    }

    private static void decorate(World world, Location origin, GeneratedDungeon dungeon) {
        Random random = new Random(dungeon.seed());
        DungeonTheme theme = dungeon.theme();
        for (DungeonRoom room : dungeon.rooms()) {
            if (room.type() != RoomType.DECORATION && room.type() != RoomType.NORMAL) {
                continue;
            }
            int baseX = origin.getBlockX() + room.gridX() * CELL_SIZE;
            int baseZ = origin.getBlockZ() + room.gridZ() * CELL_SIZE;
            int baseY = origin.getBlockY();
            for (int i = 0; i < 6; i++) {
                int x = baseX + 2 + random.nextInt(Math.max(1, room.width() - 4));
                int z = baseZ + 2 + random.nextInt(Math.max(1, room.depth() - 4));
                world.getBlockAt(x, baseY + 1, z).setType(theme.decor(), false);
            }
        }
    }

    private static RoomType pickRoomType(int placed, int total, Random random) {
        if (placed == total - 1) {
            return RoomType.BOSS;
        }
        double roll = random.nextDouble();
        if (roll < 0.15) return RoomType.TREASURE;
        if (roll < 0.35) return RoomType.DECORATION;
        return RoomType.NORMAL;
    }

    private static String key(int x, int z) {
        return x + "," + z;
    }

    private static void shuffle(int[][] array, Random random) {
        for (int i = array.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int[] temp = array[i];
            array[i] = array[j];
            array[j] = temp;
        }
    }
}
