package dev.freakingrpg.boss.astronomer;

import dev.freakingrpg.FreakingRpgPlugin;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

public final class AstronomerArenaService {

    private static final double ARENA_RADIUS = 36.0;

    private final FreakingRpgPlugin plugin;
    private final List<Block> activePlatform = new ArrayList<>();
    private Location lastFloorCenter;

    public AstronomerArenaService(FreakingRpgPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Builds a solid observatory platform around the player in their current world.
     * No void-dimension teleport — real blocks in a loaded overworld chunk.
     */
    public Location prepareArena(Player player) {
        World world = player.getWorld();
        Location playerLoc = player.getLocation();

        int floorY = playerLoc.getBlockY() - 1;
        Location floorCenter = new Location(world, playerLoc.getBlockX(), floorY, playerLoc.getBlockZ());
        lastFloorCenter = floorCenter.clone();

        ArenaChunkLoader.ensureLoaded(world, floorCenter, ARENA_RADIUS + 4);

        ObservatoryPlatformBuilder.clear(activePlatform);
        activePlatform.addAll(ObservatoryPlatformBuilder.build(floorCenter, ARENA_RADIUS));

        Material centerFloor = world.getBlockAt(floorCenter.getBlockX(), floorY + 1, floorCenter.getBlockZ()).getType();
        plugin.getLogger().info(
            "Observatory platform placed " + activePlatform.size()
                + " blocks in " + world.getName()
                + " at (" + floorCenter.getBlockX() + ", " + floorY + ", " + floorCenter.getBlockZ()
                + "); center floor=" + centerFloor
        );

        if (centerFloor == Material.AIR) {
            plugin.getLogger().warning("Observatory floor failed to place at arena center.");
        }

        ArenaChunkLoader.refreshArena(world, floorCenter, ARENA_RADIUS + 4);

        Location arenaCenter = floorCenter.clone().add(0.5, 1, 0.5);
        Location playerSpawn = arenaCenter.clone().add(0, 0, ARENA_RADIUS - 4);
        player.teleport(playerSpawn);
        ArenaChunkLoader.syncBlocksToPlayer(player, activePlatform, ARENA_RADIUS + 6);

        plugin.getLogger().info(
            "Player " + player.getName() + " at " + formatLocation(player.getLocation())
        );

        player.sendMessage(plugin.brandedMessage(
            "The Observatory rises beneath you. Stand on the stone rings."
        ));

        return arenaCenter;
    }

    public void clearPlatform() {
        if (lastFloorCenter != null && lastFloorCenter.getWorld() != null) {
            ArenaChunkLoader.releaseArena(lastFloorCenter.getWorld(), lastFloorCenter, ARENA_RADIUS + 4);
        }
        ObservatoryPlatformBuilder.clear(activePlatform);
        lastFloorCenter = null;
    }

    public double arenaRadius() {
        return ARENA_RADIUS;
    }

    private static String formatLocation(Location location) {
        return location.getWorld().getName()
            + " ("
            + location.getBlockX()
            + ", "
            + location.getBlockY()
            + ", "
            + location.getBlockZ()
            + ")";
    }
}
