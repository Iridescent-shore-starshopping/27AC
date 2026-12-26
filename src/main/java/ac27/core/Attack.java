package ac27.core;

/**
 * The player hit an entity.
 *
 * <p>The distance is measured to where the target was at any time the attacker may still have been
 * seeing, because of ping. The shortest one counts, so this never exaggerates.
 *
 * @param targetId tells targets apart, and means nothing else
 * @param distance blocks from the eyes to the target, or 0 if unknown
 * @param reach how far this player may normally hit, usually 3
 * @param angle degrees between where the player looked and the target, or 0 if unknown
 */
public record Attack(int targetId, double distance, double reach, double angle) implements PlayerEvent {
}
