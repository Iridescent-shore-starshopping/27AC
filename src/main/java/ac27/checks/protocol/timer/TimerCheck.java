package ac27.checks.protocol.timer;

import ac27.core.Check;
import ac27.core.CheckInfo;
import ac27.core.ClientTick;
import ac27.core.Exemption;
import ac27.core.PlayerData;
import ac27.core.PlayerEvent;
import ac27.core.Setting;
import ac27.core.Verdict;

/** Flags clients whose game runs faster than real time. */
@CheckInfo(name = "timer", author = "27AC")
public final class TimerCheck implements Check {

    private static final int MILLIS_PER_TICK = 50;

    @Setting(value = "How far a client may get ahead of real time, in milliseconds.", min = 200, max = 60_000)
    private int maxAheadMillis = 1000;

    @Setting(value = "Longest connection stall that a client may catch up on, in milliseconds.", max = 60_000)
    private int maxStallMillis = 5000;

    /** Game time minus real time. Above 0 means that the client is ahead. */
    private long ahead;

    @Override
    public Verdict onEvent(PlayerEvent event, PlayerData player) {
        if (!(event instanceof ClientTick tick)) {
            return Verdict.ok();
        }
        var previous = player.ticksAgo(1);
        if (previous.isEmpty() || player.exemptions().contains(Exemption.TELEPORT)
                || player.exemptions().contains(Exemption.TICK_RATE)) {
            ahead = 0;
            return Verdict.ok();
        }

        ahead += MILLIS_PER_TICK - (tick.receivedAtMillis() - previous.get().receivedAtMillis());
        ahead = Math.max(ahead, -maxStallMillis);
        if (ahead <= maxAheadMillis) {
            return Verdict.ok();
        }
        ahead = 0;
        return Verdict.flag(1, "game ran more than " + maxAheadMillis + " ms ahead of real time");
    }
}
