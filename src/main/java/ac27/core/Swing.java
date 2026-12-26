package ac27.core;

/**
 * The player swung an arm by hitting something, missing or digging. Placing blocks and using items
 * don't count, because the client doesn't report those swings.
 *
 * @param leftClick true for a click, false for the swinging that comes with digging
 */
public record Swing(boolean leftClick) implements PlayerEvent {
}
