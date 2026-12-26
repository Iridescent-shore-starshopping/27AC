package ac27.core;

/**
 * Looks for one kind of cheat. Needs a {@link CheckInfo} and a public constructor without
 * parameters.
 *
 * <p>Every player gets their own instance, so a check can remember things in plain fields.
 */
public interface Check {

    Verdict onEvent(PlayerEvent event, PlayerData player);
}
