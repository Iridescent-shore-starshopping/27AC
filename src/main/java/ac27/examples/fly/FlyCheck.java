package ac27.examples.fly;

import ac27.core.Check;
import ac27.core.CheckInfo;
import ac27.core.ClientTick;
import ac27.core.Contact;
import ac27.core.Exemption;
import ac27.core.PlayerData;
import ac27.core.PlayerEvent;
import ac27.core.Setting;
import ac27.core.Verdict;
import java.util.ArrayDeque;
import java.util.Locale;

/**
 * Demo check: catches players who hover or rise with no legitimate reason.
 *
 * <p>The idea: gravity pulls everyone down. One second after a normal jump leaves the ground, the
 * player is about 6 blocks lower. Someone who has been in the air for a second and is less than 2
 * blocks lower isn't falling the way they should.
 *
 * <p>It's crude on purpose. Known holes:
 * <ul>
 *   <li>flying for less than a second at a time
 *   <li>falling slowly, but faster than 2 blocks per second
 *   <li>flying within half a block of the ground
 *   <li>flying right after being hit or launched
 * </ul>
 */
@CheckInfo(name = "fly", author = "27AC")
public final class FlyCheck implements Check {

    @Setting(value = "How long to watch a player in the air, in ticks. 20 is one second.", min = 20, max = 100)
    private int windowTicks = 20;

    @Setting(value = "Players who fall less than this many blocks in that time are flagged.", max = 5)
    private double minDrop = 2.0;

    /** Heights during the current time in the air, oldest first. */
    private final ArrayDeque<Double> heights = new ArrayDeque<>();

    @Override
    public Verdict onEvent(PlayerEvent event, PlayerData player) {
        if (!(event instanceof ClientTick tick)) {
            return Verdict.ok();
        }
        // Ice, lag and Speed potions don't change how fast anyone falls per client tick.
        if (player.isExemptIgnoring(Exemption.ICE, Exemption.LAG, Exemption.SPEED_EFFECT)
                || player.surroundings().hasAny(Contact.GROUND, Contact.LIQUID, Contact.LIQUID_BELOW,
                        Contact.CLIMBABLE, Contact.STICKY)) {
            heights.clear();
            return Verdict.ok();
        }

        heights.addLast(tick.position().y());
        if (heights.size() <= windowTicks) {
            return Verdict.ok();
        }
        double drop = heights.removeFirst() - tick.position().y();
        if (drop >= minDrop) {
            return Verdict.ok();
        }
        return Verdict.flag(1, describe(drop, windowTicks / 20.0));
    }

    private static String describe(double drop, double seconds) {
        if (drop < -0.5) {
            return String.format(Locale.ROOT, "rose %.1f blocks in %.1f s without touching the ground", -drop, seconds);
        }
        if (drop <= 0.5) {
            return String.format(Locale.ROOT, "hovered in the air for %.1f s", seconds);
        }
        return String.format(Locale.ROOT, "fell only %.1f blocks in %.1f s", drop, seconds);
    }
}
