package ac27.core;

/**
 * One thing that is fed into a {@link PlayerSession}. The same steps always lead to the same
 * verdicts, which is what makes recordings useful as tests.
 */
public sealed interface Step {

    record Tick(ClientTick tick, Snapshot snapshot) implements Step {
    }

    /** Any event except a tick, which needs a snapshot. */
    record Happened(PlayerEvent event) implements Step {
        public Happened {
            if (event instanceof ClientTick) {
                throw new IllegalArgumentException("use Step.Tick for a ClientTick");
            }
        }
    }

    /** The player joined, teleported or respawned. */
    record Teleported() implements Step {
    }

    /** The server itself stalled. */
    record ServerLagged() implements Step {
    }
}
