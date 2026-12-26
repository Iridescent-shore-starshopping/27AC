package ac27.core;

/**
 * One thing that is fed into a {@link PlayerSession}. The same steps always lead to the same
 * verdicts, which is what makes recordings useful as tests.
 */
public sealed interface Step {

    record Tick(ClientTick tick, Snapshot snapshot) implements Step {
    }

    record Pushed(Knockback knockback) implements Step {
    }

    /** The player joined, teleported or respawned. */
    record Teleported() implements Step {
    }

    /** The server itself stalled. */
    record ServerLagged() implements Step {
    }
}
