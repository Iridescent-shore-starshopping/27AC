package ac27.core;

/**
 * Looks for one kind of cheat.
 *
 * <p>Every player gets their own instance, so a check can remember things in plain fields.
 */
public interface Check {

    /** Short name shown in alerts, such as {@code fly}. */
    String name();

    Verdict onEvent(PlayerEvent event, PlayerData player);
}
