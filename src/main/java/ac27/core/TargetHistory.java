package ac27.core;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Remembers where entities were. A player with 200 ms ping aims at where a target was 200 ms ago,
 * so hits have to be compared with the past.
 */
final class TargetHistory {

    static final int MAX_TICKS = 40;
    /** The client shows other entities a little late, on top of the ping. */
    private static final int SMOOTHING_TICKS = 8;

    private record Seen(int tick, Box box) {
    }

    private final Map<Integer, Deque<Seen>> targets = new HashMap<>();

    void add(int targetId, int tick, Box box) {
        var seen = targets.computeIfAbsent(targetId, id -> new ArrayDeque<>());
        if (seen.isEmpty() || seen.getLast().tick() != tick) {
            seen.addLast(new Seen(tick, box));
        }
    }

    void forgetOld(int tick) {
        targets.values().forEach(seen -> {
            while (!seen.isEmpty() && tick - seen.getFirst().tick() > MAX_TICKS) {
                seen.removeFirst();
            }
        });
        targets.values().removeIf(Deque::isEmpty);
    }

    /** Every place where a player with this ping may be seeing the target. Empty if unknown. */
    List<Box> visible(int targetId, int tick, int pingMillis) {
        int oldest = tick - Math.min(MAX_TICKS, Math.ceilDiv(Math.max(0, pingMillis), 50) + SMOOTHING_TICKS);
        return targets.getOrDefault(targetId, new ArrayDeque<>()).stream()
                .filter(seen -> seen.tick() >= oldest)
                .map(Seen::box)
                .toList();
    }
}
