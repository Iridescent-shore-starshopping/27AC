package ac27.core;

/**
 * One tick of the player's client, normally 20 per second. Everything else the player did during
 * that tick arrives just before it.
 *
 * <p>Movement physics advance once per client tick, so counting these is safer than measuring
 * time: a lag spike delays ticks but doesn't remove them.
 *
 * @param position where the client says the player's feet are
 * @param yaw which way the player looks sideways, in degrees, not limited to one full turn
 * @param pitch how far down the player looks, normally from -90 (up) to 90 (down)
 * @param claimsOnGround what the client says, which a cheat can fake
 * @param receivedAtMillis when the server got it, on a clock that only makes sense for differences
 */
public record ClientTick(Position position, float yaw, float pitch, boolean claimsOnGround, long receivedAtMillis)
        implements PlayerEvent {
}
