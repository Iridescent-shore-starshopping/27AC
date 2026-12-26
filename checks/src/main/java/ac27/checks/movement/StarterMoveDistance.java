package ac27.checks.movement;

import ac27.core.check.Check;
import ac27.core.check.PlayerState;
import ac27.core.check.Verdict;
import ac27.core.packet.MovePacket;
import ac27.core.packet.Packet;
import ac27.core.world.WorldView;
import java.util.Locale;

/**
 * Starter rule: one packet may not move the player more than 1 block sideways.
 *
 * <p>Known holes: walking covers only 0.215 blocks, so moving four times too fast still passes, and
 * height is ignored completely.
 */
public final class StarterMoveDistance implements Check {
    private static final double MAX_DISTANCE = 1;

    @Override
    public String id() {
        return "starter-move-distance";
    }

    @Override
    public Verdict onPacket(Packet packet, PlayerState observed, WorldView world) {
        if (!(packet instanceof MovePacket move)) {
            return Verdict.ok();
        }
        double distance = move.position().minus(observed.position()).horizontalLength();
        if (distance > MAX_DISTANCE) {
            return Verdict.flag(1, String.format(Locale.ROOT,
                    "moved %.1f blocks in one packet, limit is %.1f", distance, MAX_DISTANCE));
        }
        return Verdict.ok();
    }
}
