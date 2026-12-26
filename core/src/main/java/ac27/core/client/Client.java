package ac27.core.client;

import ac27.core.Vec3;
import ac27.core.packet.MovePacket;
import ac27.core.physics.Motion;
import ac27.core.world.WorldView;
import java.util.Collection;

/** The player's side. The server never sees this object, only the packets it returns. */
public final class Client {
    private final WorldView world;
    private Motion motion;

    public Client(WorldView world) {
        this.world = world;
        this.motion = new Motion(world.spawn(), Vec3.ZERO, true);
    }

    public Motion motion() {
        return motion;
    }

    /** Moves for one tick and returns what the client tells the server about it. */
    public MovePacket tick(PlayerInput input, Collection<? extends Cheat> activeCheats) {
        Vec3 velocity = motion.legitVelocity(input);
        for (Cheat cheat : activeCheats) {
            velocity = cheat.changeVelocity(velocity, motion, input);
        }
        motion = motion.move(velocity, world);
        return new MovePacket(motion.position(), input.yaw(), input.pitch(), motion.onGround());
    }
}
