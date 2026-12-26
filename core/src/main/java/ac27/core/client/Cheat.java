package ac27.core.client;

import ac27.core.Vec3;
import ac27.core.physics.Motion;

/** A cheat tool. It can only change this game's own simulated client. */
public interface Cheat {
    /** The name shown on screen. */
    String name();

    /**
     * Replaces the velocity the client is about to move with. Walls still stop the player.
     *
     * @param legit the velocity a legitimate client would use
     */
    Vec3 changeVelocity(Vec3 legit, Motion motion, PlayerInput input);
}
