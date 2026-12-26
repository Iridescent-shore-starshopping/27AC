package ac27.core;

/**
 * The player selected another hotbar slot.
 *
 * @param slot normally from 0 to 8
 */
public record SlotChange(int slot) implements PlayerEvent {
}
