package ac27.core;

/**
 * A legitimate reason to move strangely.
 *
 * <p>An exemption outlives its cause, because leftover speed does too. Most end when the player
 * lands, but never later than {@link #MAX_TICKS} after the cause is gone, so nobody can stay
 * exempt forever by never landing.
 */
public enum Exemption {
    /** Joined, teleported or respawned. */
    TELEPORT(60, 60),
    /** The connection or the server stalled for a moment. */
    LAG(20, 20),
    /** Knocked back, or pushed by an explosion. */
    LAUNCH,
    ICE,
    /** Slime blocks and beds. */
    SLIME,
    VEHICLE,
    /** Levitation, Slow Falling or Jump Boost. */
    FALL_EFFECT,
    /** Speed, Slowness or Dolphin's Grace. */
    SPEED_EFFECT,
    /** Elytra or a riptide trident. */
    GLIDING,
    /** Creative, spectator, or flight granted by another plugin. */
    FLIGHT_ALLOWED,
    /** Unusual gravity, jump strength or size. */
    ATTRIBUTE,
    /** An operator changed or froze the game speed with /tick. */
    TICK_RATE,
    /** Dead or asleep. */
    INACTIVE,
    UNLOADED_CHUNK;

    /** A push reaches the client late, so standing on the ground doesn't end it before this. */
    static final int MIN_TICKS = 20;
    static final int MAX_TICKS = 100;

    private final int minTicks;
    private final int maxTicks;

    Exemption() {
        this(Exemption.MIN_TICKS, Exemption.MAX_TICKS);
    }

    Exemption(int minTicks, int maxTicks) {
        this.minTicks = minTicks;
        this.maxTicks = maxTicks;
    }

    boolean isOver(int ticksSinceCause, boolean onGround) {
        return ticksSinceCause > maxTicks || (onGround && ticksSinceCause > minTicks);
    }
}
