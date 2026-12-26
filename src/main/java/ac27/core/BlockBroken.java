package ac27.core;

/**
 * The client says it finished breaking a block. Blocks that break instantly are left out.
 *
 * @param progress how much of the block could be broken in that time with this tool and these
 *     effects. An honest player reaches 1.
 * @param ticks how long it took
 */
public record BlockBroken(double progress, int ticks) implements PlayerEvent {
}
