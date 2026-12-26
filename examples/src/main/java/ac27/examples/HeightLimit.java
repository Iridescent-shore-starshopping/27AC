package ac27.examples;

import ac27.core.check.Check;
import ac27.core.check.PlayerState;
import ac27.core.check.Verdict;
import ac27.core.packet.MovePacket;
import ac27.core.packet.Packet;
import ac27.core.world.WorldView;
import java.util.Locale;

/**
 * The template check: nobody may be more than 3 blocks above the spawn point.
 *
 * <p>Crude on purpose. It never asks how the player got there, so flying low beats it.
 */
public final class HeightLimit implements Check {
    private static final double MAX_HEIGHT = 3;

    @Override
    public String id() {
        return "example-height-limit";
    }

    @Override
    public Verdict onPacket(Packet packet, PlayerState observed, WorldView world) {
        if (!(packet instanceof MovePacket move)) {
            return Verdict.ok();
        }
        double height = move.position().y() - world.spawn().y();
        if (height > MAX_HEIGHT) {
            return Verdict.flag(1, String.format(Locale.ROOT,
                    "%.1f blocks above spawn, limit is %.1f", height, MAX_HEIGHT));
        }
        return Verdict.ok();
    }
}
