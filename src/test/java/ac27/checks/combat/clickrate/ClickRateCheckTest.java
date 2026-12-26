package ac27.checks.combat.clickrate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.Swing;
import ac27.testing.FakePlayer;
import ac27.testing.Replay;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class ClickRateCheckTest {

    private final FakePlayer player = new FakePlayer(ClickRateCheck.class);

    @Test
    void fastHumanClickingIsIgnored() {
        click(3, 4, 200); // 15 per second
        assertHonest();
    }

    @Test
    void impossibleClickingIsFlagged() {
        click(3, 2, 60); // 30 per second
        assertCaught();
    }

    @Test
    void aShortBurstIsIgnored() {
        click(2, 1, 15);
        player.stand(40);
        click(2, 1, 15);
        assertHonest();
    }

    @Test
    void diggingIsNotClicking() {
        for (int i = 0; i < 200; i++) {
            player.event(new Swing(false));
            player.event(new Swing(false));
            player.stand(1);
        }
        assertHonest();
    }

    private void click(int clicks, int everyTicks, int ticks) {
        for (int i = 0; i < ticks; i++) {
            for (int click = 0; i % everyTicks == 0 && click < clicks; click++) {
                player.event(new Swing(true));
            }
            player.stand(1);
        }
    }

    @Test
    void replayMatchesTheLiveServer() throws IOException {
        // The server raised exactly 2 flags while this was recorded.
        assertEquals(2, Replay.flags(ClickRateCheck.class, "click-rate/simulated").size());
    }

    private void assertHonest() {
        assertTrue(player.flags().isEmpty(), () -> player.flags().toString());
    }

    private void assertCaught() {
        assertFalse(player.flags().isEmpty());
    }
}
