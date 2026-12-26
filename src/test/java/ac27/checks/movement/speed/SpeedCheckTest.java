package ac27.checks.movement.speed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.Contact;
import ac27.core.Exemption;
import ac27.core.Movement;
import ac27.testing.FakePlayer;
import ac27.testing.Replay;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class SpeedCheckTest {

    private final FakePlayer player = new FakePlayer(SpeedCheck.class);

    @Test
    void sprintJumpingIsIgnored() {
        run(0.36, 200);
        assertHonest();
    }

    @Test
    void runningTwiceAsFastIsFlagged() {
        run(0.72, 40);
        assertCaught();
    }

    @Test
    void oneLongStepIsIgnored() {
        run(0.28, 40);
        player.move(3, 0, 0);
        run(0.28, 40);
        assertHonest();
    }

    @Test
    void aFasterAttributeAllowsMore() {
        player.setMovement(new Movement(true, false, false, false, false, 0.26, 0.6, 50));
        run(0.72, 100);
        assertHonest();
    }

    @Test
    void iceVehiclesAndPotionsAreIgnored() {
        for (int i = 0; i < 100; i++) {
            player.moveTouching(0.8, 0, 0, Contact.GROUND, Contact.ICE);
        }
        for (Exemption cause : new Exemption[] {Exemption.VEHICLE, Exemption.SPEED_EFFECT, Exemption.GLIDING}) {
            player.setExemptionCauses(cause);
            run(0.8, 100);
        }
        assertHonest();
    }

    @Test
    void laggingDoesNotHideSpeed() {
        for (int i = 0; i < 40; i++) {
            player.lag(500);
            player.move(0.8, 0, 0);
        }
        assertCaught();
    }

    private void run(double blocksPerTick, int ticks) {
        for (int i = 0; i < ticks; i++) {
            player.move(blocksPerTick, 0, 0);
        }
    }

    @Test
    void replayMatchesTheLiveServer() throws IOException {
        // The server raised exactly 2 flags while this was recorded.
        assertEquals(2, Replay.flags(SpeedCheck.class, "speed/simulated").size());
    }

    private void assertHonest() {
        assertTrue(player.flags().isEmpty(), () -> player.flags().toString());
    }

    private void assertCaught() {
        assertFalse(player.flags().isEmpty());
    }
}
