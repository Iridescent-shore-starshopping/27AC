package ac27.core.world;

import ac27.core.Vec3;
import java.util.Optional;

/** Read-only view of the world. This is all a check may know about the map. */
public interface WorldView {
    /** The block at a position. Everything outside the map is air. */
    Block blockAt(BlockPos pos);

    /** Where the player's feet start. */
    Vec3 spawn();

    /** Where the server says a combat target stands, or empty if no such target exists. */
    Optional<Vec3> targetPosition(int targetId);
}
