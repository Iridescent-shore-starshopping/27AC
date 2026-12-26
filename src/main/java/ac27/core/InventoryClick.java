package ac27.core;

/**
 * The player clicked in an open inventory.
 *
 * @param ownInventory true for the player's own inventory, false for a chest or similar
 */
public record InventoryClick(boolean ownInventory) implements PlayerEvent {
}
