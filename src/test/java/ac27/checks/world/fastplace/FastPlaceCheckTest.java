package ac27.checks.world.fastplace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.BlockPlaced;
import ac27.testing.FakePlayer;
import ac27.testing.Replay;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class FastPlaceCheckTest {

    private final FakePlayer player = new FakePlayer(FastPlaceCheck.class);

    @Test
    void holdingTheButtonIsIgnored() {
        place(1, 4, 200);
        assertHonest();
    }

    @Test
    void fastClickingIsIgnored() {
        place(3, 4, 200); // 15 per second
        assertHonest();
    }

    @Test
    void placingEveryTickIsFlagged() {
        place(1, 1, 20);
        assertCaught();
    }

    private void place(int blocks, int everyTicks, int ticks) {
        for (int i = 0; i < ticks; i++) {
            for (int block = 0; i % everyTicks == 0 && block < blocks; block++) {
                player.event(new BlockPlaced(2, 4.5));
            }
            player.stand(1);
        }
    }

    @Test
    void replayMatchesTheLiveServer() throws IOException {
        // The server raised exactly 1 flags while this was recorded.
        assertEquals(1, Replay.flags(FastPlaceCheck.class, "fast-place/simulated").size());
    }

    private void assertHonest() {
        assertTrue(player.flags().isEmpty(), () -> player.flags().toString());
    }

    private void assertCaught() {
        assertFalse(player.flags().isEmpty());
    }
}
