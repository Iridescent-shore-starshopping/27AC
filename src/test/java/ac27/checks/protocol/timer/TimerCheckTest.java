package ac27.checks.protocol.timer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.Exemption;
import ac27.testing.FakePlayer;
import ac27.testing.Replay;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class TimerCheckTest {

    private final FakePlayer player = new FakePlayer(TimerCheck.class);

    @Test
    void normalSpeedIsIgnored() {
        player.stand(5000);
        assertHonest();
    }

    @Test
    void aFasterGameIsFlagged() {
        player.setMillisPerTick(40); // 25% faster
        player.stand(120);
        assertCaught();
    }

    @Test
    void catchingUpAfterAStallIsIgnored() {
        for (int i = 0; i < 10; i++) {
            player.lag(3000);
            player.setMillisPerTick(0);
            player.stand(60);
            player.setMillisPerTick(50);
            player.stand(40);
        }
        assertHonest();
    }

    @Test
    void aStallCannotBeSavedUpForever() {
        player.lag(60_000);
        player.setMillisPerTick(25);
        player.stand(400);
        assertCaught();
    }

    @Test
    void aChangedServerSpeedIsIgnored() {
        player.setExemptionCauses(Exemption.TICK_RATE);
        player.setMillisPerTick(10);
        player.stand(1000);
        assertHonest();
    }

    @Test
    void replayMatchesTheLiveServer() throws IOException {
        // The server raised exactly 2 flags while this was recorded.
        assertEquals(2, Replay.flags(TimerCheck.class, "timer/simulated").size());
    }

    private void assertHonest() {
        assertTrue(player.flags().isEmpty(), () -> player.flags().toString());
    }

    private void assertCaught() {
        assertFalse(player.flags().isEmpty());
    }
}
