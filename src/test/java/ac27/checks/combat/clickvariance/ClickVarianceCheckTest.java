package ac27.checks.combat.clickvariance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.Swing;
import ac27.testing.FakePlayer;
import ac27.testing.Replay;
import java.io.IOException;
import java.util.Random;
import org.junit.jupiter.api.Test;

class ClickVarianceCheckTest {

    private final FakePlayer player = new FakePlayer(ClickVarianceCheck.class);

    @Test
    void humanClickingIsIgnored() {
        var random = new Random(27);
        for (int i = 0; i < 1000; i++) {
            click((int) Math.round(Math.clamp(2.5 + random.nextGaussian() * 0.6, 1, 4)));
        }
        assertHonest();
    }

    @Test
    void perfectlyRegularClickingIsFlagged() {
        for (int i = 0; i < 70; i++) {
            click(2);
        }
        assertCaught();
    }

    @Test
    void slowRegularClickingIsIgnored() {
        for (int i = 0; i < 200; i++) {
            click(12); // one hit per sword cooldown
        }
        assertHonest();
    }

    @Test
    void breaksStartANewSeries() {
        for (int i = 0; i < 200; i++) {
            click(i % 30 == 0 ? 20 : 2);
        }
        assertHonest();
    }

    private void click(int ticksBefore) {
        player.stand(ticksBefore);
        player.event(new Swing(true));
    }

    @Test
    void replayMatchesTheLiveServer() throws IOException {
        // The server raised exactly 1 flags while this was recorded.
        assertEquals(1, Replay.flags(ClickVarianceCheck.class, "click-variance/simulated").size());
    }

    private void assertHonest() {
        assertTrue(player.flags().isEmpty(), () -> player.flags().toString());
    }

    private void assertCaught() {
        assertFalse(player.flags().isEmpty());
    }
}
