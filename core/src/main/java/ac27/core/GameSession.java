package ac27.core;

import ac27.core.check.Check;
import ac27.core.client.Cheat;
import ac27.core.client.Client;
import ac27.core.client.PlayerInput;
import ac27.core.level.Level;
import ac27.core.server.FakeServer;
import ac27.core.server.Flag;
import ac27.core.world.Block;
import ac27.core.world.BlockPos;
import ac27.core.world.WorldView;
import java.util.Collection;
import java.util.List;

/** One attempt at a level. Runs without graphics, and the same inputs always give the same result. */
public final class GameSession {
    public enum Status { RUNNING, FLAGGED, FELL, WON }

    private static final double FALL_LIMIT = 20;

    private final WorldView world;
    private final Client client;
    private final FakeServer server;
    private Status status = Status.RUNNING;
    private int ticks;

    public GameSession(Level level, List<Check> checks) {
        this.world = level.world().readOnly();
        this.client = new Client(world);
        this.server = new FakeServer(world, checks);
    }

    /** Runs one tick. Does nothing once the attempt is over. */
    public void tick(PlayerInput input, Collection<? extends Cheat> activeCheats) {
        if (status != Status.RUNNING) {
            return;
        }
        ticks++;
        server.tick();
        server.receive(client.tick(input, activeCheats));
        status = judge();
    }

    private Status judge() {
        if (!server.flags().isEmpty()) {
            return Status.FLAGGED;
        }
        // Only the server's knowledge decides the outcome.
        Vec3 feet = server.position();
        if (feet.y() < world.spawn().y() - FALL_LIMIT) {
            return Status.FELL;
        }
        Block below = world.blockAt(BlockPos.containing(feet.minus(new Vec3(0, 0.01, 0))));
        return below == Block.GOAL ? Status.WON : Status.RUNNING;
    }

    public Status status() {
        return status;
    }

    public int ticks() {
        return ticks;
    }

    public Client client() {
        return client;
    }

    public List<Flag> flags() {
        return server.flags();
    }
}
