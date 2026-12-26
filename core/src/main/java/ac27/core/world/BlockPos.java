package ac27.core.world;

import ac27.core.Vec3;

/** The integer position of one block. It fills the space from (x, y, z) to (x+1, y+1, z+1). */
public record BlockPos(int x, int y, int z) {
    public static BlockPos containing(Vec3 point) {
        return new BlockPos(
                (int) Math.floor(point.x()), (int) Math.floor(point.y()), (int) Math.floor(point.z()));
    }

    public Vec3 center() {
        return new Vec3(x + 0.5, y + 0.5, z + 0.5);
    }
}
