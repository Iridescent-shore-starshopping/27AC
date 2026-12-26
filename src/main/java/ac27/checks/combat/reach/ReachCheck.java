package ac27.checks.combat.reach;

import ac27.core.Attack;
import ac27.core.Check;
import ac27.core.CheckInfo;
import ac27.core.Exemption;
import ac27.core.PlayerData;
import ac27.core.PlayerEvent;
import ac27.core.Setting;
import ac27.core.Verdict;
import java.util.Locale;

/** Flags players who hit things that are too far away, even after allowing for ping. */
@CheckInfo(name = "reach", author = "27AC")
public final class ReachCheck implements Check {

    @Setting(value = "Extra blocks allowed on top of the normal reach of 3.", max = 10)
    private double extraBlocks = 0.3;

    @Setting(value = "Flag after this many hits that are too long in a row.", min = 1, max = 100)
    private int minHits = 2;

    private int tooLong;

    @Override
    public Verdict onEvent(PlayerEvent event, PlayerData player) {
        if (!(event instanceof Attack attack)) {
            return Verdict.ok();
        }
        // These make the position of the attacker unreliable. Ice or a potion doesn't.
        if (player.isExemptIgnoring(Exemption.LAUNCH, Exemption.ICE, Exemption.SLIME, Exemption.SPEED_EFFECT,
                Exemption.FALL_EFFECT, Exemption.FLIGHT_ALLOWED)) {
            tooLong = 0;
            return Verdict.ok();
        }
        if (attack.distance() <= attack.reach() + extraBlocks) {
            tooLong = 0;
            return Verdict.ok();
        }
        if (++tooLong < minHits) {
            return Verdict.ok();
        }
        return Verdict.flag(attack.distance() - attack.reach(), String.format(Locale.ROOT,
                "hit from %.2f blocks away, %.1f is normal", attack.distance(), attack.reach()));
    }
}
