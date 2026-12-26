package ac27.cheats;

import ac27.core.Vec3;
import ac27.core.client.Cheat;
import ac27.core.client.PlayerInput;
import ac27.core.physics.Motion;

/** Ignores gravity. Hovers by default; the jump and descend keys change height. */
public final class Fly implements Cheat {
    private static final double VERTICAL_SPEED = 0.25;

    @Override
    public String name() {
        return "Fly";
    }

    @Override
    public Vec3 changeVelocity(Vec3 legit, Motion motion, PlayerInput input) {
        double vertical = (input.up() ? VERTICAL_SPEED : 0) - (input.down() ? VERTICAL_SPEED : 0);
        return new Vec3(legit.x(), vertical, legit.z());
    }
}
