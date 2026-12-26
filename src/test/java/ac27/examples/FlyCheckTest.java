package ac27.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.ClientTick;
import ac27.core.PlayerSession;
import ac27.core.Position;
import ac27.core.Surroundings;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Plays short movements over flat ground at height 0. */
class FlyCheckTest {

    private static final double JUMP_SPEED = 0.42;

    private final PlayerSession session = new PlayerSession(List.of(new FlyCheck()));
    private final List<PlayerSession.Result> flags = new ArrayList<>();

    @BeforeEach
    void standUntilJoinGraceEnds() {
        for (int i = 0; i < 80; i++) {
            at(0);
        }
        assertTrue(flags.isEmpty());
    }

    @Test
    void normalJumpIsIgnored() {
        for (int i = 0; i < 10; i++) {
            fall(0, JUMP_SPEED);
        }
        assertTrue(flags.isEmpty());
    }

    @Test
    void fallingOffACliffIsIgnored() {
        fall(100, 0);
        assertTrue(flags.isEmpty());
    }

    @Test
    void hoveringIsFlagged() {
        for (int i = 0; i < 40; i++) {
            at(5);
        }
        assertFalse(flags.isEmpty());
        assertEquals("hovered in the air for one second", flags.getFirst().flag().reason());
    }

    @Test
    void risingIsFlagged() {
        for (int i = 1; i <= 40; i++) {
            at(i * 0.4);
        }
        assertFalse(flags.isEmpty());
        assertTrue(flags.getFirst().flag().reason().startsWith("rose 8.0 blocks"));
    }

    @Test
    void briefHoverIsNotEnough() {
        for (int i = 0; i < FlyCheck.WINDOW_TICKS; i++) {
            at(5);
        }
        assertTrue(flags.isEmpty());
    }

    @Test
    void climbingALadderIsIgnored() {
        for (int i = 0; i < 100; i++) {
            handle(i * 0.12, new Surroundings(false, true, false), null);
        }
        assertTrue(flags.isEmpty());
    }

    @Test
    void creativeFlightIsIgnored() {
        for (int i = 0; i < 100; i++) {
            handle(5, new Surroundings(false, false, false), "allowed to fly");
        }
        assertTrue(flags.isEmpty());
    }

    @Test
    void highSlimeBounceIsIgnored() {
        handle(0, new Surroundings(true, false, true), null);
        fall(0, 1.8);
        assertTrue(flags.isEmpty());
    }

    @Test
    void knockbackIsIgnoredUntilLanding() {
        session.launch();
        for (int i = 0; i < 5; i++) {
            at(0); // the push needs time to reach the client
        }
        fall(0, 1.8);
        assertTrue(flags.isEmpty());
    }

    @Test
    void hoveringAfterKnockbackIsStillCaught() {
        session.launch();
        for (int i = 0; i < 200; i++) {
            at(5);
        }
        assertFalse(flags.isEmpty());
    }

    @Test
    void teleportIntoTheAirGetsTimeToFall() {
        session.grace();
        fall(100, 0);
        assertTrue(flags.isEmpty());
    }

    /** Vanilla gravity until the ground is reached. */
    private void fall(double height, double speed) {
        do {
            height += speed;
            speed = (speed - 0.08) * 0.98;
            at(Math.max(height, 0));
        } while (height > 0);
    }

    private void at(double height) {
        handle(height, new Surroundings(height <= 0.55, false, false), null);
    }

    private void handle(double height, Surroundings surroundings, String altered) {
        flags.addAll(session.handle(new ClientTick(new Position(0, height, 0), false), surroundings, altered));
    }
}
