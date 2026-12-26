package ac27.checks.movement.velocity;

import ac27.core.Check;
import ac27.core.CheckInfo;
import ac27.core.ClientTick;
import ac27.core.Contact;
import ac27.core.Exemption;
import ac27.core.Knockback;
import ac27.core.PlayerData;
import ac27.core.PlayerEvent;
import ac27.core.Setting;
import ac27.core.Verdict;
import java.util.Locale;

/**
 * Flags players who ignore knockback almost completely.
 *
 * <p>Only looks at the upward part, because players can't cancel that by walking against it.
 */
@CheckInfo(name = "velocity", author = "27AC")
public final class VelocityCheck implements Check {

    /** How long to keep watching after the client has the knockback for certain. */
    private static final int WATCH_TICKS = 3;

    @Setting(value = "Players who take less than this share of the knockback are suspicious. 0.1 is 10%.", max = 0.9)
    private double minShare = 0.1;

    @Setting(value = "Flag after this many ignored knockbacks in a row.", min = 1, max = 100)
    private int minIgnored = 2;

    @Setting(value = "Skip knockbacks that push up less than this, in blocks per tick. A normal hit is 0.4.",
            min = 0.1, max = 10)
    private double minUpward = 0.2;

    /** The upward speed we are waiting for, or 0 if we aren't watching. */
    private double expected;
    private double best;
    private int ticksLeft;
    private boolean arrived;
    private int ignored;

    @Override
    public Verdict onEvent(PlayerEvent event, PlayerData player) {
        if (event instanceof Knockback knockback) {
            onKnockback(knockback);
        } else if (event instanceof ClientTick tick && expected > 0) {
            return onTick(tick, player);
        }
        return Verdict.ok();
    }

    private void onKnockback(Knockback knockback) {
        switch (knockback.stage()) {
            case SENT -> {
            }
            case ARRIVING -> {
                boolean clear = !knockback.addsToCurrentSpeed() && knockback.y() >= minUpward;
                expected = clear ? knockback.y() : 0;
                best = 0;
                arrived = false;
                ticksLeft = WATCH_TICKS;
            }
            case ARRIVED -> arrived = true;
        }
    }

    private Verdict onTick(ClientTick tick, PlayerData player) {
        boolean disturbed = player.surroundings().hasAny(Contact.LIQUID, Contact.LIQUID_BELOW, Contact.CLIMBABLE,
                Contact.STICKY, Contact.CEILING, Contact.INSIDE_BLOCK, Contact.UNLOADED_CHUNK);
        var previous = player.ticksAgo(1);
        if (disturbed || previous.isEmpty()
                || player.isExemptIgnoring(Exemption.LAUNCH, Exemption.ICE, Exemption.SPEED_EFFECT)) {
            expected = 0;
            return Verdict.ok();
        }

        best = Math.max(best, tick.position().y() - previous.get().position().y());
        if (!arrived || --ticksLeft > 0) {
            return Verdict.ok();
        }
        double share = best / expected;
        expected = 0;
        if (share >= minShare) {
            ignored = 0;
            return Verdict.ok();
        }
        if (++ignored < minIgnored) {
            return Verdict.ok();
        }
        return Verdict.flag(1, String.format(Locale.ROOT,
                "took %.0f%% of the knockback, %d times in a row", share * 100, ignored));
    }
}
