package ac27.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.cheats.Fly;
import ac27.core.GameSession;
import ac27.core.GameSession.Status;
import ac27.core.level.LevelLoader;
import ac27.testing.Play;
import java.util.List;
import org.junit.jupiter.api.Test;

class HeightLimitTest {
    private final GameSession session = new GameSession(LevelLoader.load("gap"), List.of(new HeightLimit()));

    @Test
    void legitJumpingIsFine() {
        Play.hold(session, Play.JUMP, 100);
        assertEquals(Status.RUNNING, session.status());
    }

    @Test
    void flyingUpIsFlagged() {
        Play.hold(session, Play.JUMP, 40, new Fly());
        assertEquals(Status.FLAGGED, session.status());
        assertEquals("example-height-limit", session.flags().getFirst().checkId());
        assertTrue(session.flags().getFirst().verdict().reason().contains("above spawn"));
    }

    /** The hole this check leaves open on purpose. */
    @Test
    void flyingLowIsNotNoticed() {
        Play.hold(session, Play.WALK, 200, new Fly());
        assertEquals(Status.WON, session.status());
    }
}
