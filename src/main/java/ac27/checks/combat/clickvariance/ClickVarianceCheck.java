package ac27.checks.combat.clickvariance;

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

/** Flags clicking that is as regular as a machine. */
@CheckInfo(name = "click-variance", author = "27AC")
public final class ClickVarianceCheck implements Check {

    /** Slower clicking is not worth automating, and a longer break starts a new series. */
    private static final int LONGEST_GAP_TICKS = 4;

    @Setting(value = "How many clicks to compare.", min = 20, max = 1000)
    private int clicks = 60;

    @Setting(value = "Smallest normal variation between clicks, in ticks. 0 turns the check off.", max = 5)
    private double minVariation = 0.1;

    private final ArrayDeque<Integer> gaps = new ArrayDeque<>();
    private int ticksSinceClick;

    @Override
    public Verdict onEvent(PlayerEvent event, PlayerData player) {
        if (event instanceof ClientTick) {
            ticksSinceClick++;
            return Verdict.ok();
        }
        if (!(event instanceof Swing swing) || !swing.leftClick()) {
            return Verdict.ok();
        }

        int gap = ticksSinceClick;
        ticksSinceClick = 0;
        if (gap > LONGEST_GAP_TICKS) {
            gaps.clear();
            return Verdict.ok();
        }
        gaps.addLast(gap);
        if (gaps.size() < clicks) {
            return Verdict.ok();
        }
        double variation = standardDeviation();
        if (variation >= minVariation) {
            gaps.removeFirst();
            return Verdict.ok();
        }
        gaps.clear();
        return Verdict.flag(1, String.format(Locale.ROOT,
                "clicked %d times with almost no variation (%.2f ticks)", clicks, variation));
    }

    private double standardDeviation() {
        double mean = gaps.stream().mapToInt(gap -> gap).average().orElse(0);
        return Math.sqrt(gaps.stream().mapToDouble(gap -> (gap - mean) * (gap - mean)).average().orElse(0));
    }
}
