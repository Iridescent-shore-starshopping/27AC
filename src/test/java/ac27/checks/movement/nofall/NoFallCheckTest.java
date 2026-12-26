package ac27.checks.movement.nofall;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.Contact;
import ac27.testing.FakePlayer;
import ac27.testing.Replay;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class NoFallCheckTest {

    private final FakePlayer player = new FakePlayer(NoFallCheck.class);

    @Test
    void anHonestFallIsIgnored() {
        climb(40);
        player.fall(0);
        player.stand(20);
        assertHonest();
    }

    @Test
    void claimingGroundWhileFallingIsFlagged() {
        climb(40);
        player.claimGround(true);
        player.fall(0);
        assertCaught();
    }

    @Test
    void claimingGroundInAShortFallIsIgnored() {
        player.claimGround(true);
        for (int i = 0; i < 20; i++) {
            player.jump();
        }
        assertHonest();
    }

    @Test
    void waterAndLaddersEndTheFall() {
        for (Contact contact : new Contact[] {Contact.LIQUID, Contact.CLIMBABLE, Contact.STICKY}) {
            climb(40);
            player.move(0, -10, 0);
            player.claimGround(true);
            for (int i = 0; i < 20; i++) {
                player.moveTouching(0, -0.5, 0, contact);
            }
            player.claimGround(false);
            player.fall(0);
        }
        assertHonest();
    }

    private void climb(int blocks) {
        for (int i = 0; i < blocks * 2; i++) {
            player.moveTouching(0, 0.5, 0, Contact.CLIMBABLE);
        }
    }

    @Test
    void replayMatchesTheLiveServer() throws IOException {
        // The server raised exactly 3 flags while this was recorded.
        assertEquals(3, Replay.flags(NoFallCheck.class, "no-fall/simulated").size());
    }

    private void assertHonest() {
        assertTrue(player.flags().isEmpty(), () -> player.flags().toString());
    }

    private void assertCaught() {
        assertFalse(player.flags().isEmpty());
    }
}
