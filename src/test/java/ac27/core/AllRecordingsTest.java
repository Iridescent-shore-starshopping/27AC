package ac27.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ac27.testing.Replay;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Runs every check on every recording, including checks and recordings added later. */
class AllRecordingsTest {

    private static List<CheckType> checks;

    @BeforeAll
    static void findChecks() throws Exception {
        var classes = Path.of(Check.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        checks = CheckFinder.find(classes, Check.class.getClassLoader());
    }

    static List<Path> all() throws IOException {
        return Replay.files("");
    }

    static List<Path> honest() throws IOException {
        return Replay.files("honest");
    }

    @ParameterizedTest
    @MethodSource("all")
    void replayingTwiceGivesTheSameVerdicts(Path file) throws IOException {
        assertEquals(verdicts(file), verdicts(file));
    }

    @ParameterizedTest
    @MethodSource("honest")
    void honestPlayIsNeverFlagged(Path file) throws IOException {
        assertEquals(List.of(), verdicts(file));
    }

    private static List<String> verdicts(Path file) throws IOException {
        return Recording.read(file).replay(checks).stream()
                .map(result -> result.check().name() + ": " + result.flag())
                .toList();
    }
}
