package ac27.checks.protocol.badpackets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.SlotChange;
import ac27.testing.FakePlayer;
import ac27.testing.Replay;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class BadPacketsCheckTest {

    private final FakePlayer player = new FakePlayer(BadPacketsCheck.class);

    @Test
    void everyNormalValueIsIgnored() {
        for (int slot = 0; slot <= 8; slot++) {
            player.event(new SlotChange(slot));
        }
        for (float pitch : new float[] {-90, 0, 90}) {
            player.look(pitch);
            player.stand(1);
        }
        assertHonest();
    }

    @Test
    void lookingTooFarDownIsFlagged() {
        player.look(90.5f);
        player.stand(1);
        assertCaught();
    }

    @Test
    void unknownSlotsAreFlagged() {
        player.event(new SlotChange(9));
        player.event(new SlotChange(-1));
        assertEquals(2, player.flags().size());
    }

    @Test
    void replayMatchesTheLiveServer() throws IOException {
        // The server raised exactly 3 flags while this was recorded.
        assertEquals(3, Replay.flags(BadPacketsCheck.class, "bad-packets/simulated").size());
    }

    private void assertHonest() {
        assertTrue(player.flags().isEmpty(), () -> player.flags().toString());
    }

    private void assertCaught() {
        assertFalse(player.flags().isEmpty());
    }
}
