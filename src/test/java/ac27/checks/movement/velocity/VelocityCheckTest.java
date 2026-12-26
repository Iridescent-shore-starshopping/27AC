package ac27.checks.movement.velocity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.Contact;
import ac27.core.Knockback;
import ac27.testing.FakePlayer;
import ac27.testing.Replay;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class VelocityCheckTest {

    private final FakePlayer player = new FakePlayer(VelocityCheck.class);

    @Test
    void takingKnockbackIsIgnored() {
        for (int i = 0; i < 10; i++) {
            player.knockback(0.4, 0.4, 0);
            player.fall(0.4);
            player.stand(5);
        }
        assertHonest();
    }

    @Test
    void ignoringKnockbackIsFlagged() {
        for (int i = 0; i < 2; i++) {
            player.knockback(0.4, 0.4, 0);
            player.stand(10);
        }
        assertCaught();
    }

    @Test
    void ignoringItOnceIsNotEnough() {
        player.knockback(0.4, 0.4, 0);
        player.stand(10);
        assertHonest();
    }

    @Test
    void slowConnectionsGetTime() {
        for (int i = 0; i < 5; i++) {
            player.event(new Knockback(0.4, 0.4, 0, false, Knockback.Stage.SENT));
            player.stand(15);
            player.event(new Knockback(0.4, 0.4, 0, false, Knockback.Stage.ARRIVING));
            player.event(new Knockback(0.4, 0.4, 0, false, Knockback.Stage.ARRIVED));
            player.fall(0.4);
        }
        assertHonest();
    }

    @Test
    void aPushThatMovesThePlayerBetweenTheTwoPingsCounts() {
        for (int i = 0; i < 5; i++) {
            player.event(new Knockback(0.4, 0.4, 0, false, Knockback.Stage.SENT));
            player.event(new Knockback(0.4, 0.4, 0, false, Knockback.Stage.ARRIVING));
            player.fall(0.4);
            player.event(new Knockback(0.4, 0.4, 0, false, Knockback.Stage.ARRIVED));
            player.stand(10);
        }
        assertHonest();
    }

    @Test
    void lowCeilingsAndWaterAreIgnored() {
        for (Contact contact : new Contact[] {Contact.CEILING, Contact.LIQUID, Contact.STICKY}) {
            for (int i = 0; i < 5; i++) {
                player.knockback(0.4, 0.4, 0);
                for (int tick = 0; tick < 10; tick++) {
                    player.moveTouching(0, 0, 0, Contact.GROUND, contact);
                }
            }
        }
        assertHonest();
    }

    @Test
    void sidewaysPushesAreIgnored() {
        for (int i = 0; i < 5; i++) {
            player.knockback(0.4, 0, 0);
            player.stand(10);
        }
        assertHonest();
    }

    @Test
    void replayMatchesTheLiveServer() throws IOException {
        // The server raised exactly 3 flags while this was recorded.
        assertEquals(3, Replay.flags(VelocityCheck.class, "velocity/simulated").size());
    }

    private void assertHonest() {
        assertTrue(player.flags().isEmpty(), () -> player.flags().toString());
    }

    private void assertCaught() {
        assertFalse(player.flags().isEmpty());
    }
}
