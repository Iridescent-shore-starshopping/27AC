package ac27.core;

/**
 * The server pushed the player, for example after a hit. Speeds are in blocks per tick.
 *
 * <p>You get this three times per push. 27AC sends a ping right before and right after the push,
 * and the client's replies show when it arrived.
 *
 * @param addsToCurrentSpeed true for explosions, false if this replaces the current speed
 */
public record Knockback(double x, double y, double z, boolean addsToCurrentSpeed, Stage stage)
        implements PlayerEvent {

    public enum Stage {
        /** The server sent it. The client doesn't know yet. */
        SENT,
        /** The client answered the ping before it, so the push arrives about now. */
        ARRIVING,
        /** The client answered the ping after it, so it has the push for certain. */
        ARRIVED
    }

    Knockback at(Stage newStage) {
        return new Knockback(x, y, z, addsToCurrentSpeed, newStage);
    }
}
