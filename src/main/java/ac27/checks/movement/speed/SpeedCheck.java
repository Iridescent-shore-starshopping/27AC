package ac27.checks.movement.speed;

import ac27.core.Check;
import ac27.core.CheckInfo;
import ac27.core.ClientTick;
import ac27.core.Exemption;
import ac27.core.PlayerData;
import ac27.core.PlayerEvent;
import ac27.core.Setting;
import ac27.core.Verdict;
import java.util.ArrayDeque;
import java.util.Locale;

/** Flags players who move sideways faster than sprint-jumping allows, averaged over a second. */
@CheckInfo(name = "speed", author = "27AC")
public final class SpeedCheck implements Check {

    private static final int WINDOW_TICKS = 20;
    /** The speed attribute of a sprinting player without any effects. */
    private static final double SPRINTING = 0.13;

    @Setting(value = "Fastest allowed average, in blocks per second. Sprint-jumping is about 7.", min = 7.5, max = 100)
    private double maxBlocksPerSecond = 10;

    private final ArrayDeque<Double> moves = new ArrayDeque<>();
    private double total;
    private double speedAttribute;

    @Override
    public Verdict onEvent(PlayerEvent event, PlayerData player) {
        if (!(event instanceof ClientTick tick)) {
            return Verdict.ok();
        }
        var previous = player.ticksAgo(1);
        // Lag delays ticks, but nobody moves further per tick because of it.
        if (previous.isEmpty() || player.isExemptIgnoring(Exemption.LAG)) {
            reset();
            return Verdict.ok();
        }

        var from = previous.get().position();
        double move = Math.hypot(tick.position().x() - from.x(), tick.position().z() - from.z());
        moves.addLast(move);
        total += move;
        speedAttribute = Math.max(speedAttribute, player.movement().speedAttribute());
        if (moves.size() < WINDOW_TICKS) {
            return Verdict.ok();
        }

        double blocksPerSecond = total;
        double allowed = maxBlocksPerSecond * Math.max(1, speedAttribute / SPRINTING);
        if (blocksPerSecond <= allowed) {
            total -= moves.removeFirst();
            return Verdict.ok();
        }
        reset();
        return Verdict.flag(blocksPerSecond / allowed, String.format(Locale.ROOT,
                "moved %.1f blocks in one second, at most %.1f is normal", blocksPerSecond, allowed));
    }

    private void reset() {
        moves.clear();
        total = 0;
        speedAttribute = 0;
    }
}
