package ac27.core;

/**
 * One tick of the player's client, normally 20 per second.
 *
 * <p>Movement physics advance once per client tick, so counting these is safer than measuring
 * time: a lag spike delays ticks but doesn't remove them.
 *
 * @param position where the client says the player's feet are
 * @param claimsOnGround what the client says, which a cheat can fake
 */
public record ClientTick(Position position, boolean claimsOnGround) implements PlayerEvent {
}
