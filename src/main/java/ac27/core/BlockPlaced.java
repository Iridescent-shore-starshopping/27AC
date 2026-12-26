package ac27.core;

/**
 * The player used a block on another block, which normally places it.
 *
 * @param distance blocks from the eyes to the block that was clicked
 * @param reach how far this player may normally click, usually 4.5
 */
public record BlockPlaced(double distance, double reach) implements PlayerEvent {
}
