package dev.freakingrpg.boss.astronomer;

import dev.freakingrpg.FreakingRpgPlugin;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * Ring rotation is disabled for now — rotating the floor caused void-sync issues
 * and made the arena unreadable. Rings are tracked for future phase work only.
 */
public final class RingRotationEngine {

    private final Location center;
    private final List<ArenaRing> rings = new ArrayList<>();

    public RingRotationEngine(FreakingRpgPlugin plugin, Location center, double arenaRadius) {
        this.center = center.clone();
        double third = arenaRadius / 3.0;
        rings.add(new ArenaRing("outer", third * 2.0, arenaRadius, 0.0));
        rings.add(new ArenaRing("middle", third, third * 2.0, 0.0));
        rings.add(new ArenaRing("inner", 4.0, third, 0.0));
    }

    public List<ArenaRing> rings() {
        return rings;
    }

    public void buildVisuals() {
    }

    public void setEnabled(boolean enabled) {
    }

    public void setRotationBoost(double rotationBoost) {
    }

    public void tick(List<Player> players) {
    }

    public void shutdown() {
    }
}
