package ac27.core;

/** Something that happened to one player, already translated from raw packets. */
public sealed interface PlayerEvent permits ClientTick, Knockback {
}
