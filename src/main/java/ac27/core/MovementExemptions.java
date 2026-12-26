package ac27.core;

/** Decides when a player has a legitimate reason to move strangely. Counts client ticks. */
final class MovementExemptions {

    static final int GRACE_TICKS = 60;
    /** A launch reaches the client late, so standing on the ground doesn't end it before this. */
    static final int MIN_LAUNCH_TICKS = 20;
    /** Stops a player from staying exempt forever by never landing. */
    static final int MAX_LAUNCH_TICKS = 100;

    private int graceLeft = GRACE_TICKS;
    private boolean launched;
    private int launchAge;

    /** The player joined, teleported or respawned. */
    void grace() {
        graceLeft = GRACE_TICKS;
    }

    /** The server pushed the player, for example by knockback or an explosion. */
    void launch() {
        launched = true;
        launchAge = 0;
    }

    /**
     * @param altered an effect or state that changes physics right now, or null
     * @return the reason for the exemption, or null if there is none
     */
    String tick(Surroundings surroundings, String altered) {
        if (altered != null) {
            // Leftover speed still counts after the effect ends.
            launch();
        } else if (surroundings.support() && surroundings.bouncy()) {
            launch();
        } else if (launched) {
            launchAge++;
            boolean landed = surroundings.support() && launchAge >= MIN_LAUNCH_TICKS;
            if (landed || launchAge >= MAX_LAUNCH_TICKS) {
                launched = false;
            }
        }

        boolean inGrace = graceLeft > 0;
        if (inGrace) {
            graceLeft--;
        }
        if (altered != null) {
            return altered;
        }
        if (inGrace) {
            return "joined or teleported";
        }
        return launched ? "launched" : null;
    }
}
