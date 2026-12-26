package ac27.checks.world.fastplace;

import ac27.core.BlockPlaced;
import ac27.core.Check;
import ac27.core.CheckInfo;
import ac27.core.ClientTick;
import ac27.core.PlayerData;
import ac27.core.PlayerEvent;
import ac27.core.Setting;
import ac27.core.Verdict;
import java.util.ArrayDeque;

/** Flags players who place blocks faster than people can click. */
@CheckInfo(name = "fast-place", author = "27AC")
public final class FastPlaceCheck implements Check {

    private static final int WINDOW_TICKS = 20;

    @Setting(value = "Most blocks per second allowed. Holding the button places 5.", min = 5, max = 1000)
    private int maxBlocksPerSecond = 18;

    private final ArrayDeque<Integer> placedPerTick = new ArrayDeque<>();
    private int total;
    private int thisTick;

    @Override
    public Verdict onEvent(PlayerEvent event, PlayerData player) {
        if (event instanceof BlockPlaced) {
            thisTick++;
        }
        if (!(event instanceof ClientTick)) {
            return Verdict.ok();
        }

        placedPerTick.addLast(thisTick);
        total += thisTick;
        thisTick = 0;
        if (placedPerTick.size() > WINDOW_TICKS) {
            total -= placedPerTick.removeFirst();
        }
        if (total <= maxBlocksPerSecond) {
            return Verdict.ok();
        }
        int placed = total;
        placedPerTick.clear();
        total = 0;
        return Verdict.flag((double) placed / maxBlocksPerSecond, "placed " + placed + " blocks within one second");
    }
}
