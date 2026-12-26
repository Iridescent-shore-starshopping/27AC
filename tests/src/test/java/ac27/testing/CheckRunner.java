package ac27.testing;

import ac27.core.Vec3;
import ac27.core.check.Check;
import ac27.core.packet.MovePacket;
import ac27.core.packet.Packet;
import ac27.core.server.FakeServer;
import ac27.core.server.Flag;
import ac27.core.world.World;
import java.util.List;

/** Feeds packets to a single check, one per tick, through the real fake server. */
public final class CheckRunner {
    private CheckRunner() {}

    /** An empty world whose spawn is at (0, 0, 0). */
    public static World emptyWorld() {
        return new World(Vec3.ZERO);
    }

    public static MovePacket moveTo(double x, double y, double z) {
        return new MovePacket(new Vec3(x, y, z), 0, 0, false);
    }

    public static List<Flag> run(Check check, World world, Packet... packets) {
        FakeServer server = new FakeServer(world.readOnly(), List.of(check));
        for (Packet packet : packets) {
            server.tick();
            server.receive(packet);
        }
        return server.flags();
    }
}
