package ac27.checks.protocol.badpackets;

import ac27.core.Check;
import ac27.core.CheckInfo;
import ac27.core.ClientTick;
import ac27.core.PlayerData;
import ac27.core.PlayerEvent;
import ac27.core.SlotChange;
import ac27.core.Verdict;
import java.util.Locale;

/** Flags values that an unmodified client never sends. */
@CheckInfo(name = "bad-packets", author = "27AC")
public final class BadPacketsCheck implements Check {

    private static final int LAST_SLOT = 8;
    private static final float STRAIGHT_DOWN = 90;

    @Override
    public Verdict onEvent(PlayerEvent event, PlayerData player) {
        if (event instanceof SlotChange change && (change.slot() < 0 || change.slot() > LAST_SLOT)) {
            return Verdict.flag(1, "selected hotbar slot " + change.slot() + ", which doesn't exist");
        }
        if (event instanceof ClientTick tick && Math.abs(tick.pitch()) > STRAIGHT_DOWN) {
            return Verdict.flag(1, String.format(Locale.ROOT,
                    "looked %.1f degrees up or down, but 90 is the limit", Math.abs(tick.pitch())));
        }
        return Verdict.ok();
    }
}
