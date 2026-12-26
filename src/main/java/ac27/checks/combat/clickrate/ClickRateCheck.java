package ac27.checks.combat.clickrate;

import ac27.core.Check;
import ac27.core.CheckInfo;
import ac27.core.ClientTick;
import ac27.core.PlayerData;
import ac27.core.PlayerEvent;
import ac27.core.Setting;
import ac27.core.Swing;
import ac27.core.Verdict;
import java.util.ArrayDeque;
import java.util.Locale;

/** Flags players who click faster than people can. */
@CheckInfo(name = "click-rate", author = "27AC")
public final class ClickRateCheck implements Check {

    private static final int WINDOW_SECONDS = 2;
    private static final int WINDOW_TICKS = WINDOW_SECONDS * 20;

    @Setting(value = "Most clicks per second allowed, averaged over two seconds.", min = 5, max = 1000)
    private int maxClicksPerSecond = 22;

    private final ArrayDeque<Integer> clicksPerTick = new ArrayDeque<>();
    private int total;
    private int thisTick;

    @Override
    public Verdict onEvent(PlayerEvent event, PlayerData player) {
        if (event instanceof Swing swing && swing.leftClick()) {
            thisTick++;
        }
        if (!(event instanceof ClientTick)) {
            return Verdict.ok();
        }

        clicksPerTick.addLast(thisTick);
        total += thisTick;
        thisTick = 0;
        if (clicksPerTick.size() > WINDOW_TICKS) {
            total -= clicksPerTick.removeFirst();
        }
        if (total <= maxClicksPerSecond * WINDOW_SECONDS) {
            return Verdict.ok();
        }
        double rate = (double) total / WINDOW_SECONDS;
        clicksPerTick.clear();
        total = 0;
        return Verdict.flag(rate / maxClicksPerSecond, String.format(Locale.ROOT,
                "clicked at least %.0f times per second", rate));
    }
}
