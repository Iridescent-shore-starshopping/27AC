package ac27.checks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.GameSession;
import ac27.core.GameSession.Status;
import ac27.core.check.CheckLoader;
import ac27.core.level.LevelLoader;
import ac27.testing.Play;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Rules that every check has to follow, including ones added later. */
class AllChecksTest {
    private final GameSession session = new GameSession(LevelLoader.load("gap"), CheckLoader.loadAll());

    @Test
    void checksAreDiscoveredWithoutAList() {
        var ids = CheckLoader.loadAll().stream().map(check -> check.id()).toList();
        assertTrue(ids.contains("example-height-limit"), ids.toString());
        assertTrue(ids.contains("starter-move-distance"), ids.toString());
        assertEquals(ids.stream().sorted().toList(), ids);
    }

    @Test
    void legitPlayIsNeverFlagged() {
        Play.hold(session, Play.STAND, 20);
        Play.hold(session, Play.JUMP, 60);
        Play.hold(session, Play.WALK_AND_JUMP, 200);
        assertEquals(Status.FELL, session.status(), () -> session.flags().toString());
    }

    @Test
    void checksDoNotLookAtTheClient() throws IOException {
        for (String root : System.getProperty("ac27.checkSources").split(File.pathSeparator)) {
            try (Stream<Path> files = Files.walk(Path.of(root))) {
                for (Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                    String source = Files.readString(file);
                    assertFalse(source.contains("ac27.core.client") || source.contains("ac27.cheats"),
                            file + " must judge packets only, not the client or its cheats");
                }
            }
        }
    }
}
