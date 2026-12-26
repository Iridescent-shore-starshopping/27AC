package ac27.core;

/** Something from the network thread that may still need a look at the world. */
sealed interface Incoming {

    /** Needs nothing more. */
    record Ready(PlayerEvent event) implements Incoming {
    }

    record TickEnded(ClientTick tick) implements Incoming {
    }

    /** @param before where the player was one tick earlier */
    record Attacked(int targetId, Position from, Position before, float yaw, float pitch) implements Incoming {
    }

    record DigStarted(int x, int y, int z) implements Incoming {
    }

    record DigFinished(int x, int y, int z) implements Incoming {
    }

    record DigCancelled() implements Incoming {
    }

    record UsedOnBlock(boolean mainHand, int x, int y, int z, Position from) implements Incoming {
    }

    record Swung() implements Incoming {
    }
}
