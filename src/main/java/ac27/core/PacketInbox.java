package ac27.core;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;

/**
 * Hands one player's events from the network thread to the main thread, where the world can be
 * read safely.
 */
final class PacketInbox {

    /** Many seconds of play. The limit stops a flood of packets from using up memory. */
    private static final int CAPACITY = 2000;
    private static final int MAX_WAITING_PUSHES = 100;

    /** A push whose two pings the client still has to answer. */
    private record WaitingPush(int pingBefore, int pingAfter, Knockback push) {
    }

    private final Queue<Incoming> queue = new ArrayBlockingQueue<>(CAPACITY);
    private final Deque<WaitingPush> waitingPushes = new ArrayDeque<>();
    private volatile Position position;
    private volatile Position before;
    private volatile float yaw;
    private volatile float pitch;
    private volatile boolean claimsOnGround;

    PacketInbox(Position start) {
        position = start;
        before = start;
    }

    void moved(Position newPosition) {
        if (newPosition.isFinite()) {
            position = newPosition;
        }
    }

    void looked(float newYaw, float newPitch) {
        if (Float.isFinite(newYaw) && Float.isFinite(newPitch)) {
            yaw = newYaw;
            pitch = newPitch;
        }
    }

    void claimedOnGround(boolean onGround) {
        claimsOnGround = onGround;
    }

    void tickEnded() {
        add(new Incoming.TickEnded(
                new ClientTick(position, yaw, pitch, claimsOnGround, System.nanoTime() / 1_000_000)));
        before = position;
    }

    void attacked(int targetId) {
        add(new Incoming.Attacked(targetId, position, before, yaw, pitch));
    }

    void usedOnBlock(boolean mainHand, int x, int y, int z) {
        add(new Incoming.UsedOnBlock(mainHand, x, y, z, position));
    }

    void add(Incoming incoming) {
        queue.offer(incoming);
    }

    synchronized void pushed(Knockback push, int pingBefore, int pingAfter) {
        if (waitingPushes.size() >= MAX_WAITING_PUSHES) {
            waitingPushes.removeFirst();
        }
        waitingPushes.addLast(new WaitingPush(pingBefore, pingAfter, push));
        add(new Incoming.Ready(push.at(Knockback.Stage.SENT)));
    }

    synchronized void answeredPing(int id) {
        for (var waiting : waitingPushes) {
            if (waiting.pingBefore() == id) {
                add(new Incoming.Ready(waiting.push().at(Knockback.Stage.ARRIVING)));
                return;
            }
            if (waiting.pingAfter() == id) {
                add(new Incoming.Ready(waiting.push().at(Knockback.Stage.ARRIVED)));
                waitingPushes.remove(waiting);
                return;
            }
        }
    }

    /** Returns the next waiting item, or null. */
    Incoming poll() {
        return queue.poll();
    }
}
