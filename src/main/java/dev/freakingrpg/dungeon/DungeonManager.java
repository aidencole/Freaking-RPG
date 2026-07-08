package dev.freakingrpg.dungeon;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.mob.CustomMobSpawner;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public final class DungeonManager {

    private static final int CELL_SPACING = 256;

    private final FreakingRpgPlugin plugin;
    private final CustomMobSpawner mobSpawner;
    private final Map<UUID, DungeonInstance> instances = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> playerDungeon = new ConcurrentHashMap<>();
    private final AtomicInteger slotCounter = new AtomicInteger();

    public DungeonManager(FreakingRpgPlugin plugin, CustomMobSpawner mobSpawner) {
        this.plugin = plugin;
        this.mobSpawner = mobSpawner;
    }

    public DungeonInstance enter(Player player, DungeonTheme theme) {
        leave(player);

        int seed = (int) (System.currentTimeMillis() & Integer.MAX_VALUE);
        GeneratedDungeon generated = DungeonGenerator.generate(theme, seed, 6 + (int) (Math.random() * 3));
        Location origin = nextOrigin(player.getWorld());
        DungeonGenerator.build(player.getWorld(), generated, origin);

        DungeonInstance instance = new DungeonInstance(generated, origin);
        instance.populate(plugin, mobSpawner);
        instances.put(instance.id(), instance);
        instance.addPlayer(player.getUniqueId());
        playerDungeon.put(player.getUniqueId(), instance.id());

        player.teleport(instance.spawnPoint());
        player.sendMessage(plugin.brandedMessage("Entered " + theme.displayName() + ". Clear every room to reach the boss."));
        return instance;
    }

    public void leave(Player player) {
        UUID instanceId = playerDungeon.remove(player.getUniqueId());
        if (instanceId == null) {
            return;
        }
        DungeonInstance instance = instances.get(instanceId);
        if (instance != null) {
            instance.removePlayer(player.getUniqueId());
            if (instance.players().isEmpty()) {
                instances.remove(instanceId);
            }
        }
    }

    public Optional<DungeonInstance> dungeonOf(Player player) {
        UUID instanceId = playerDungeon.get(player.getUniqueId());
        if (instanceId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(instances.get(instanceId));
    }

    public Collection<DungeonInstance> activeInstances() {
        return instances.values();
    }

    private Location nextOrigin(World world) {
        int slot = slotCounter.getAndIncrement();
        int ring = slot / 8 + 1;
        int index = slot % 8;
        double angle = (Math.PI * 2 * index) / 8;
        int x = (int) (Math.cos(angle) * ring * CELL_SPACING);
        int z = (int) (Math.sin(angle) * ring * CELL_SPACING);
        return new Location(world, x, 80, z);
    }
}
