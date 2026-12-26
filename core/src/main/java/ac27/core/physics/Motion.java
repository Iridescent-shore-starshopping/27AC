package ac27.core.physics;

import ac27.core.Vec3;
import ac27.core.client.PlayerInput;
import ac27.core.world.BlockPos;
import ac27.core.world.WorldView;

/** Where a player is and how they move. All rules of legitimate movement live here. */
public record Motion(Vec3 position, Vec3 velocity, boolean onGround) {
    private static final double HALF_WIDTH = PhysicsConstants.PLAYER_WIDTH / 2;
    private static final double EPSILON = 1.0e-7;

    /** The velocity a legitimate player gets from this input, before hitting anything. */
    public Vec3 legitVelocity(PlayerInput input) {
        double forward = input.forward();
        double strafe = input.strafe();
        double length = Math.sqrt(forward * forward + strafe * strafe);
        double speed = length > 0 ? PhysicsConstants.WALK_SPEED / length : 0;
        double sin = Math.sin(input.yaw());
        double cos = Math.cos(input.yaw());
        double vx = (forward * sin + strafe * cos) * speed;
        double vz = (-forward * cos + strafe * sin) * speed;

        double vy = onGround && input.up()
                ? PhysicsConstants.JUMP_VELOCITY
                : (velocity.y() - PhysicsConstants.GRAVITY) * PhysicsConstants.VERTICAL_DRAG;
        return new Vec3(vx, vy, vz);
    }

    /** Moves by {@code wanted}, stopping at solid blocks. Height is resolved first, then X, then Z. */
    public Motion move(Vec3 wanted, WorldView world) {
        Vec3 at = position;
        double dy = clip(at, wanted.y(), Axis.Y, world);
        at = at.plus(new Vec3(0, dy, 0));
        double dx = clip(at, wanted.x(), Axis.X, world);
        at = at.plus(new Vec3(dx, 0, 0));
        double dz = clip(at, wanted.z(), Axis.Z, world);
        at = at.plus(new Vec3(0, 0, dz));

        boolean landed = wanted.y() < 0 && dy != wanted.y();
        Vec3 kept = new Vec3(
                dx == wanted.x() ? dx : 0,
                dy == wanted.y() ? dy : 0,
                dz == wanted.z() ? dz : 0);
        return new Motion(at, kept, landed);
    }

    private enum Axis { X, Y, Z }

    /** How far the player's box can travel along one axis before touching a solid block. */
    private static double clip(Vec3 at, double distance, Axis axis, WorldView world) {
        if (distance == 0) {
            return 0;
        }
        double[] min = {at.x() - HALF_WIDTH, at.y(), at.z() - HALF_WIDTH};
        double[] max = {at.x() + HALF_WIDTH, at.y() + PhysicsConstants.PLAYER_HEIGHT, at.z() + HALF_WIDTH};
        int a = axis.ordinal();
        int[] from = new int[3];
        int[] to = new int[3];
        for (int i = 0; i < 3; i++) {
            // Shrinking the box a little means merely touching a block does not count as overlapping it.
            from[i] = (int) Math.floor(min[i] + EPSILON + (i == a ? Math.min(distance, 0) : 0));
            to[i] = (int) Math.floor(max[i] - EPSILON + (i == a ? Math.max(distance, 0) : 0));
        }

        double allowed = distance;
        for (int x = from[0]; x <= to[0]; x++) {
            for (int y = from[1]; y <= to[1]; y++) {
                for (int z = from[2]; z <= to[2]; z++) {
                    if (!world.blockAt(new BlockPos(x, y, z)).isSolid()) {
                        continue;
                    }
                    int block = axis == Axis.X ? x : axis == Axis.Y ? y : z;
                    if (distance > 0 && block >= max[a] - EPSILON) {
                        allowed = Math.min(allowed, Math.max(0, block - max[a]));
                    } else if (distance < 0 && block + 1 <= min[a] + EPSILON) {
                        allowed = Math.max(allowed, Math.min(0, block + 1 - min[a]));
                    }
                }
            }
        }
        return allowed;
    }
}
