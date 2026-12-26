package ac27.core;

/**
 * The server told the client to move, for example after a hit. The client reacts a moment later,
 * depending on ping. Speeds are in blocks per tick.
 *
 * @param addsToCurrentSpeed true for explosions, false if this replaces the current speed
 */
public record Knockback(double x, double y, double z, boolean addsToCurrentSpeed) implements PlayerEvent {
}
