package ac27.checks.world.fastbreak;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.BlockBroken;
import ac27.testing.FakePlayer;
import ac27.testing.Replay;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class FastBreakCheckTest {

    private final FakePlayer player = new FakePlayer(FastBreakCheck.class);

    @Test
    void normalMiningIsIgnored() {
        mine(1.0, 20);
        mine(0.85, 20); // slightly early, because the server and client disagree a little
        assertHonest();
    }

    @Test
    void miningInHalfTheTimeIsFlagged() {
        mine(0.5, 2);
        assertCaught();
    }

    @Test
    void oneFastBlockIsNotEnough() {
        mine(0.5, 1);
        mine(1.0, 1);
        mine(0.5, 1);
        assertHonest();
    }

    private void mine(double progress, int blocks) {
        for (int i = 0; i < blocks; i++) {
            player.stand(8);
            player.event(new BlockBroken(progress, 8));
        }
    }

    @Test
    void replayMatchesTheLiveServer() throws IOException {
        // The server raised exactly 3 flags while this was recorded.
        assertEquals(3, Replay.flags(FastBreakCheck.class, "fast-break/simulated").size());
    }

    private void assertHonest() {
        assertTrue(player.flags().isEmpty(), () -> player.flags().toString());
    }

    private void assertCaught() {
        assertFalse(player.flags().isEmpty());
    }
}
