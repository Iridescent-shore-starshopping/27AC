package ac27.core;

/**
 * Something that happened to one player, already translated from raw packets.
 *
 * <p>Events are saved in public recordings, so they never contain names or world positions, except
 * for {@link ClientTick}, whose position is shifted when it is recorded.
 */
public sealed interface PlayerEvent
        permits ClientTick, Knockback, Swing, Attack, BlockBroken, BlockPlaced, SlotChange, InventoryClick {
}
