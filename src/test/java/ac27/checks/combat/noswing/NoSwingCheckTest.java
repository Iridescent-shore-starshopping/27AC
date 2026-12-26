package ac27.checks.combat.noswing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.Attack;
import ac27.core.Swing;
import ac27.testing.FakePlayer;
import ac27.testing.Replay;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class NoSwingCheckTest {

    private final FakePlayer player = new FakePlayer(NoSwingCheck.class);

    @Test
    void swingingInTheSameTickIsIgnored() {
        for (int i = 0; i < 20; i++) {
            player.event(new Attack(1, 2, 3, 0));
            player.event(new Swing(true));
            player.stand(1);
        }
        assertHonest();
    }

    @Test
    void theOrderDoesNotMatter() {
        for (int i = 0; i < 20; i++) {
            player.event(new Swing(true));
            player.event(new Attack(1, 2, 3, 0));
            player.stand(1);
        }
        assertHonest();
    }

    @Test
    void neverSwingingIsFlagged() {
        for (int i = 0; i < 3; i++) {
            player.event(new Attack(1, 2, 3, 0));
            player.stand(10);
        }
        assertCaught();
    }

    @Test
    void replayMatchesTheLiveServer() throws IOException {
        // The server raised exactly 2 flags while this was recorded.
        assertEquals(2, Replay.flags(NoSwingCheck.class, "no-swing/simulated").size());
    }

    private void assertHonest() {
        assertTrue(player.flags().isEmpty(), () -> player.flags().toString());
    }

    private void assertCaught() {
        assertFalse(player.flags().isEmpty());
    }
}
