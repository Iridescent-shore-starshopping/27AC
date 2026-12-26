package ac27.checks.network;

import ac27.core.check.Check;
import ac27.core.check.PlayerState;
import ac27.core.check.Verdict;
import ac27.core.packet.MovePacket;
import ac27.core.packet.Packet;
import ac27.core.world.WorldView;

/**
 * Starter rule: positions and view angles must be real numbers, not NaN or infinity.
 *
 * <p>Known holes: impossible angles, too many packets and packets in the wrong order all pass.
 */
public final class StarterFiniteNumbers implements Check {
    @Override
    public String id() {
        return "starter-finite-numbers";
    }

    @Override
    public Verdict onPacket(Packet packet, PlayerState observed, WorldView world) {
        if (packet instanceof MovePacket move
                && !(move.position().isFinite() && Double.isFinite(move.yaw()) && Double.isFinite(move.pitch()))) {
            return Verdict.flag(1, "sent a position or angle that is not a number");
        }
        return Verdict.ok();
    }
}
