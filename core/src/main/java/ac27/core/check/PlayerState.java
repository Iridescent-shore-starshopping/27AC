package ac27.core.check;

import ac27.core.Vec3;
import ac27.core.packet.MovePacket;
import java.util.List;

/**
 * What the server has observed about the player so far, before the packet being judged.
 *
 * @param serverTick the server's own clock, which a client cannot influence
 * @param position the last position the server accepted
 * @param recentMoves the latest accepted moves, oldest first, at most {@link #HISTORY_LENGTH}
 */
public record PlayerState(long serverTick, Vec3 position, List<ObservedMove> recentMoves) {
    /** Five seconds of moves from an honest client. */
    public static final int HISTORY_LENGTH = 100;

    public PlayerState {
        recentMoves = List.copyOf(recentMoves);
    }

    /** A move packet and the server tick at which it arrived. */
    public record ObservedMove(long serverTick, MovePacket packet) {}
}
