package ac27.core;

import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;

/**
 * Hands one player's events from the network thread to the main thread, where the world can be
 * read safely.
 */
final class PacketInbox {

    /** Twenty seconds of ticks. The limit stops a flood of packets from using up memory. */
    private static final int CAPACITY = 400;

    private final Queue<PlayerEvent> events = new ArrayBlockingQueue<>(CAPACITY);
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
        events.offer(new ClientTick(position, claimsOnGround, System.nanoTime() / 1_000_000));
    }

    void knockedBack(Knockback knockback) {
        events.offer(knockback);
    }

    /** Returns the next waiting event, or null. */
    PlayerEvent poll() {
        return events.poll();
    }
}
