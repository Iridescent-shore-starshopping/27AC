package ac27.checks.blocks;

import ac27.core.check.Check;
import ac27.core.check.PlayerState;
import ac27.core.check.Verdict;
import ac27.core.packet.Packet;
import ac27.core.packet.PlaceBlockPacket;
import ac27.core.world.WorldView;
import java.util.Locale;

/**
 * Starter rule: a block must be placed within 8 blocks of the player.
 *
 * <p>Known holes: 8 blocks is far too generous, blocks may float in the air, and speed is ignored.
 */
public final class StarterPlaceDistance implements Check {
    private static final double MAX_DISTANCE = 8;

    @Override
    public String id() {
        return "starter-place-distance";
    }

    @Override
    public Verdict onPacket(Packet packet, PlayerState observed, WorldView world) {
        if (!(packet instanceof PlaceBlockPacket place)) {
            return Verdict.ok();
        }
        double distance = place.pos().center().distanceTo(observed.position());
        if (distance > MAX_DISTANCE) {
            return Verdict.flag(1, String.format(Locale.ROOT,
                    "placed a block %.1f blocks away, limit is %.1f", distance, MAX_DISTANCE));
        }
        return Verdict.ok();
    }
}
