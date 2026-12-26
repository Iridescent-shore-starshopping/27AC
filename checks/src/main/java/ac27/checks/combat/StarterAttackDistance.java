package ac27.checks.combat;

import ac27.core.Vec3;
import ac27.core.check.Check;
import ac27.core.check.PlayerState;
import ac27.core.check.Verdict;
import ac27.core.packet.AttackPacket;
import ac27.core.packet.Packet;
import ac27.core.world.WorldView;
import java.util.Locale;
import java.util.Optional;

/**
 * Starter rule: a target must exist and be within 6 blocks.
 *
 * <p>Known holes: 6 blocks is far too generous, and walls, view direction and hit rate are ignored.
 */
public final class StarterAttackDistance implements Check {
    private static final double MAX_DISTANCE = 6;

    @Override
    public String id() {
        return "starter-attack-distance";
    }

    @Override
    public Verdict onPacket(Packet packet, PlayerState observed, WorldView world) {
        if (!(packet instanceof AttackPacket attack)) {
            return Verdict.ok();
        }
        Optional<Vec3> target = world.targetPosition(attack.targetId());
        if (target.isEmpty()) {
            return Verdict.flag(1, "attacked a target that does not exist");
        }
        double distance = target.get().distanceTo(observed.position());
        if (distance > MAX_DISTANCE) {
            return Verdict.flag(1, String.format(Locale.ROOT,
                    "hit a target %.1f blocks away, limit is %.1f", distance, MAX_DISTANCE));
        }
        return Verdict.ok();
    }
}
