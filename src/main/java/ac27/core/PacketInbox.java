package ac27.core;

import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Hands one player's packets from the network thread to the main thread, where the world can be
 * read safely.
 */
final class PacketInbox {

    /** Twenty seconds of ticks. The limit stops a flood of packets from using up memory. */
    private static final int CAPACITY = 400;

    private final Queue<ClientTick> ticks = new ArrayBlockingQueue<>(CAPACITY);
    private final AtomicBoolean launched = new AtomicBoolean();
    private volatile Position position;
    private volatile boolean claimsOnGround;

    PacketInbox(Position start) {
        position = start;
    }

    void moved(Position newPosition) {
        if (newPosition.isFinite()) {
            position = newPosition;
        }
    }

    void claimedOnGround(boolean onGround) {
        claimsOnGround = onGround;
    }

    void tickEnded() {
        ticks.offer(new ClientTick(position, claimsOnGround));
    }

    void launched() {
        launched.set(true);
    }

    /** Returns true once after each launch. */
    boolean takeLaunch() {
        return launched.getAndSet(false);
    }

    /** Returns the next waiting tick, or null. */
    ClientTick poll() {
        return ticks.poll();
    }
}
