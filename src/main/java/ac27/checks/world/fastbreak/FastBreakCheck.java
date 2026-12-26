package ac27.checks.world.fastbreak;

import ac27.core.BlockBroken;
import ac27.core.Check;
import ac27.core.CheckInfo;
import ac27.core.Exemption;
import ac27.core.PlayerData;
import ac27.core.PlayerEvent;
import ac27.core.Setting;
import ac27.core.Verdict;
import java.util.Locale;

/** Flags players who break blocks faster than their tool allows. */
@CheckInfo(name = "fast-break", author = "27AC")
public final class FastBreakCheck implements Check {

    @Setting(value = "How much of the block must be breakable in the time taken. 1 is exact.", max = 1)
    private double minProgress = 0.8;

    @Setting(value = "Flag after this many blocks in a row that broke too fast.", min = 1, max = 100)
    private int minBlocks = 2;

    private int tooFast;

    @Override
    public Verdict onEvent(PlayerEvent event, PlayerData player) {
        if (!(event instanceof BlockBroken broken)) {
            return Verdict.ok();
        }
        if (broken.progress() >= minProgress) {
            tooFast = 0;
            return Verdict.ok();
        }
        // A stall can hide a tool or effect change from the server.
        if (player.exemptions().contains(Exemption.LAG) || ++tooFast < minBlocks) {
            return Verdict.ok();
        }
        return Verdict.flag(1, String.format(Locale.ROOT,
                "broke a block in %d ticks, enough for only %.0f%% of it",
                broken.ticks(), broken.progress() * 100));
    }
}
