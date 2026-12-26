package ac27.core.server;

import ac27.core.Vec3;
import ac27.core.check.Check;
import ac27.core.check.PlayerState;
import ac27.core.check.PlayerState.ObservedMove;
import ac27.core.check.Verdict;
import ac27.core.packet.MovePacket;
import ac27.core.packet.Packet;
import ac27.core.world.WorldView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** An emulated server. It knows the map and the packets it received, and nothing else. */
public final class FakeServer {
    private final WorldView world;
    private final List<Check> checks;
    private final List<Flag> flags = new ArrayList<>();
    private final List<ObservedMove> recentMoves = new ArrayList<>();
    private long tick;
    private Vec3 position;

    public FakeServer(WorldView world, List<Check> checks) {
        this.world = world;
        this.checks = List.copyOf(checks);
        this.position = world.spawn();
    }

    /** Advances the server's own clock by one tick. */
    public void tick() {
        tick++;
    }

    public void receive(Packet packet) {
        PlayerState observed = new PlayerState(tick, position, recentMoves);
        for (Check check : checks) {
            Verdict verdict = check.onPacket(packet, observed, world);
            if (verdict.isFlag()) {
                flags.add(new Flag(tick, check.id(), verdict));
            }
        }
        // A position that is not a number would break every later calculation, so it is never stored.
        if (packet instanceof MovePacket move && move.position().isFinite()) {
            position = move.position();
            recentMoves.add(new ObservedMove(tick, move));
            if (recentMoves.size() > PlayerState.HISTORY_LENGTH) {
                recentMoves.removeFirst();
            }
        }
    }

    /** Where the server believes the player is. */
    public Vec3 position() {
        return position;
    }

    public List<Flag> flags() {
        return Collections.unmodifiableList(flags);
    }
}
