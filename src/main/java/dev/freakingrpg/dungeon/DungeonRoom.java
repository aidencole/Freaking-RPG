package dev.freakingrpg.dungeon;

public final class DungeonRoom {

    private final int gridX;
    private final int gridZ;
    private final RoomType type;
    private final int width;
    private final int depth;
    private final int height;

    public DungeonRoom(int gridX, int gridZ, RoomType type, int width, int depth, int height) {
        this.gridX = gridX;
        this.gridZ = gridZ;
        this.type = type;
        this.width = width;
        this.depth = depth;
        this.height = height;
    }

    public int gridX() {
        return gridX;
    }

    public int gridZ() {
        return gridZ;
    }

    public RoomType type() {
        return type;
    }

    public int width() {
        return width;
    }

    public int depth() {
        return depth;
    }

    public int height() {
        return height;
    }
}
