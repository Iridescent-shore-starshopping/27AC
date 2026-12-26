package ac27.checks.combat.reach;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.Attack;
import ac27.core.Exemption;
import ac27.testing.FakePlayer;
import ac27.testing.Replay;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class ReachCheckTest {

    private final FakePlayer player = new FakePlayer(ReachCheck.class);

    @Test
    void normalHitsAreIgnored() {
        hit(2.9, 20);
        hit(3.2, 20);
        assertHonest();
    }

    @Test
    void longHitsAreFlagged() {
        hit(3.8, 2);
        assertCaught();
    }

    @Test
    void oneLongHitIsNotEnough() {
        hit(3.8, 1);
        hit(2.5, 1);
        hit(3.8, 1);
        assertHonest();
    }

    @Test
    void creativePlayersMayReachFurther() {
        player.setExemptionCauses(Exemption.FLIGHT_ALLOWED);
        for (int i = 0; i < 10; i++) {
            player.event(new Attack(1, 4.8, 5, 0));
            player.stand(1);
        }
        assertHonest();
    }

    @Test
    void unknownDistancesVehiclesAndLagAreIgnored() {
        hit(0, 10);
        for (int i = 0; i < 10; i++) {
            player.lag(500);
            player.stand(1);
            hit(4, 1);
        }
        player.setExemptionCauses(Exemption.VEHICLE);
        player.stand(1);
        hit(6, 10);
        assertHonest();
    }

    private void hit(double distance, int times) {
        for (int i = 0; i < times; i++) {
            player.event(new Attack(1, distance, 3, 0));
            player.stand(1);
        }
    }

    @Test
    void replayMatchesTheLiveServer() throws IOException {
        // The server raised exactly 7 flags while this was recorded.
        assertEquals(7, Replay.flags(ReachCheck.class, "reach/simulated").size());
    }

    private void assertHonest() {
        assertTrue(player.flags().isEmpty(), () -> player.flags().toString());
    }

    private void assertCaught() {
        assertFalse(player.flags().isEmpty());
    }
}
