package ac27.checks.movement.nofall;

import ac27.core.Check;
import ac27.core.CheckInfo;
import ac27.core.ClientTick;
import ac27.core.Contact;
import ac27.core.Exemption;
import ac27.core.PlayerData;
import ac27.core.PlayerEvent;
import ac27.core.Setting;
import ac27.core.Verdict;
import java.util.Locale;

/** Flags players who claim to stand on the ground in the middle of a fall, to avoid the damage. */
@CheckInfo(name = "no-fall", author = "27AC")
public final class NoFallCheck implements Check {

    @Setting(value = "Only look at falls longer than this many blocks. Shorter ones do no damage.", min = 1, max = 100)
    private double minFall = 3;

    @Setting(value = "How often a player must claim ground in one fall before being flagged.", min = 1, max = 100)
    private int minClaims = 2;

    private boolean falling;
    private double highest;
    private int claims;

    @Override
    public Verdict onEvent(PlayerEvent event, PlayerData player) {
        if (!(event instanceof ClientTick tick)) {
            return Verdict.ok();
        }
        boolean caught = player.surroundings().hasAny(Contact.GROUND, Contact.LIQUID, Contact.LIQUID_BELOW,
                Contact.CLIMBABLE, Contact.STICKY, Contact.INSIDE_BLOCK);
        if (caught || player.isExemptIgnoring(Exemption.LAG, Exemption.ICE, Exemption.SPEED_EFFECT)) {
            falling = false;
            return Verdict.ok();
        }

        double height = tick.position().y();
        if (!falling) {
            falling = true;
            highest = height;
            claims = 0;
        }
        highest = Math.max(highest, height);
        double fallen = highest - height;
        if (fallen <= minFall || !tick.claimsOnGround() || ++claims < minClaims) {
            return Verdict.ok();
        }
        claims = 0;
        return Verdict.flag(1, String.format(Locale.ROOT,
                "claimed to be on the ground after falling %.1f blocks through the air", fallen));
    }
}
