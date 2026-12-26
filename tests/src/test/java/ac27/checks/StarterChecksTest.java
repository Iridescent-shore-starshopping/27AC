package ac27.checks;

import static ac27.testing.CheckRunner.emptyWorld;
import static ac27.testing.CheckRunner.moveTo;
import static ac27.testing.CheckRunner.run;
import static org.junit.jupiter.api.Assertions.assertEquals;

import ac27.checks.blocks.StarterPlaceDistance;
import ac27.checks.combat.StarterAttackDistance;
import ac27.checks.movement.StarterMoveDistance;
import ac27.checks.network.StarterFiniteNumbers;
import ac27.core.Vec3;
import ac27.core.packet.AttackPacket;
import ac27.core.packet.MovePacket;
import ac27.core.packet.PlaceBlockPacket;
import ac27.core.world.BlockPos;
import ac27.core.world.World;
import org.junit.jupiter.api.Test;

class StarterChecksTest {
    @Test
    void moveDistance() {
        var check = new StarterMoveDistance();
        assertEquals(0, run(check, emptyWorld(), moveTo(0.215, 0, 0), moveTo(0.43, 0, 0)).size());
        assertEquals(1, run(check, emptyWorld(), moveTo(0.215, 0, 0), moveTo(5, 0, 0)).size());
    }

    @Test
    void attackDistance() {
        var check = new StarterAttackDistance();
        World world = emptyWorld();
        world.setTarget(1, new Vec3(2, 0, 0));
        world.setTarget(2, new Vec3(20, 0, 0));
        assertEquals(0, run(check, world, new AttackPacket(1)).size());
        assertEquals(1, run(check, world, new AttackPacket(2)).size());
        assertEquals(1, run(check, world, new AttackPacket(99)).size());
    }

    @Test
    void placeDistance() {
        var check = new StarterPlaceDistance();
        assertEquals(0, run(check, emptyWorld(), new PlaceBlockPacket(new BlockPos(2, 0, 0))).size());
        assertEquals(1, run(check, emptyWorld(), new PlaceBlockPacket(new BlockPos(20, 0, 0))).size());
    }

    @Test
    void finiteNumbers() {
        var check = new StarterFiniteNumbers();
        assertEquals(0, run(check, emptyWorld(), moveTo(1, 2, 3)).size());
        assertEquals(1, run(check, emptyWorld(), moveTo(Double.NaN, 0, 0)).size());
        assertEquals(1, run(check, emptyWorld(),
                new MovePacket(Vec3.ZERO, Double.POSITIVE_INFINITY, 0, true)).size());
    }
}
