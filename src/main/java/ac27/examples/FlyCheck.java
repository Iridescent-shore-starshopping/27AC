package ac27.examples;

import ac27.core.Check;
import ac27.core.ClientTick;
import ac27.core.PlayerData;
import ac27.core.PlayerEvent;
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
public final class FlyCheck implements Check {

    /** One second. */
    static final int WINDOW_TICKS = 20;
    static final double MIN_DROP = 2.0;

    /** Heights during the current time in the air, oldest first. */
    private final ArrayDeque<Double> heights = new ArrayDeque<>();

    @Override
    public String name() {
        return "fly";
    }

    @Override
    public Verdict onEvent(PlayerEvent event, PlayerData player) {
        if (!(event instanceof ClientTick tick)) {
            return Verdict.ok();
        }
        var around = player.surroundings();
        if (around.support() || around.slowsFalling() || player.movementExemption().isPresent()) {
            heights.clear();
            return Verdict.ok();
        }

        heights.addLast(tick.position().y());
        if (heights.size() <= WINDOW_TICKS) {
            return Verdict.ok();
        }
        double drop = heights.removeFirst() - tick.position().y();
        if (drop >= MIN_DROP) {
            return Verdict.ok();
        }
        return Verdict.flag(1, describe(drop));
    }

    private static String describe(double drop) {
        if (drop < -0.5) {
            return String.format(Locale.ROOT, "rose %.1f blocks in one second without touching the ground", -drop);
        }
        if (drop <= 0.5) {
            return "hovered in the air for one second";
        }
        return String.format(Locale.ROOT, "fell only %.1f blocks in one second", drop);
    }
}
