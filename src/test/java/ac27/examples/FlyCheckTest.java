package ac27.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.Contact;
import ac27.core.Exemption;
import ac27.testing.FakePlayer;
import ac27.testing.Replay;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class FlyCheckTest {

    private final FakePlayer player = new FakePlayer(FlyCheck.class);

    @Test
    void normalJumpIsIgnored() {
        for (int i = 0; i < 10; i++) {
            player.jump();
        }
        assertHonest();
    }

    @Test
    void fallingOffACliffIsIgnored() {
        player.teleport(0, 200, 0);
        player.fall(0);
        assertHonest();
    }

    @Test
    void hoveringIsFlagged() {
        hover(40);
        assertEquals("hovered in the air for 1.0 s", player.flags().getFirst());
    }

    @Test
    void risingIsFlagged() {
        for (int i = 0; i < 40; i++) {
            player.move(0, 0.4, 0);
        }
        assertTrue(player.flags().getFirst().startsWith("rose 8.0 blocks"));
    }

    @Test
    void briefHoverIsNotEnough() {
        hover(20);
        assertHonest();
    }

    @Test
    void climbingAndSwimmingAreIgnored() {
        for (Contact contact : new Contact[] {Contact.CLIMBABLE, Contact.LIQUID, Contact.LIQUID_BELOW}) {
            for (int i = 0; i < 100; i++) {
                player.moveTouching(0, 0.12, 0, contact);
            }
        }
        assertHonest();
    }

    @Test
    void creativeFlightIsIgnored() {
        player.setExemptionCauses(Exemption.FLIGHT_ALLOWED);
        hover(200);
        assertHonest();
    }

    @Test
    void highSlimeBounceIsIgnored() {
        player.moveTouching(0, 0, 0, Contact.GROUND, Contact.BOUNCY);
        player.fall(1.8);
        assertHonest();
    }

    @Test
    void knockbackIsIgnoredUntilLanding() {
        player.knockback(0, 1.8, 0);
        player.stand(5); // the push needs time to reach the client
        player.fall(1.8);
        assertHonest();
    }

    @Test
    void hoveringAfterKnockbackIsStillCaught() {
        player.knockback(0, 1.8, 0);
        hover(200);
        assertFalse(player.flags().isEmpty());
    }

    @Test
    void hoveringWhileLaggingIsStillCaught() {
        player.move(0, 5, 0);
        for (int i = 0; i < 40; i++) {
            player.lag(1000);
            player.move(0, 0, 0);
        }
        assertFalse(player.flags().isEmpty());
    }

    @Test
    void replayMatchesTheLiveServer() throws IOException {
        // The server raised exactly 40 flags while this was recorded.
        assertEquals(40, Replay.flags(FlyCheck.class, "fly/hover-simulated").size());
    }

    private void hover(int ticks) {
        player.move(0, 5, 0);
        for (int i = 1; i < ticks; i++) {
            player.move(0, 0, 0);
        }
    }

    private void assertHonest() {
        assertTrue(player.flags().isEmpty(), () -> player.flags().toString());
    }
}
