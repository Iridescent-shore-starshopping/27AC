package ac27.testing;

import ac27.core.Check;
import ac27.core.CheckType;
import ac27.core.Recording;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Runs checks on the files in {@code src/test/resources/recordings}. */
public final class Replay {

    private Replay() {
    }

    /**
     * Replays one recording through one check and returns the reasons of all flags.
     *
     * @param recording folder and name without the ending, such as {@code fly/hover-simulated}
     */
    public static List<String> flags(Class<? extends Check> check, String recording) throws IOException {
        return Recording.read(folder().resolve(recording + ".jsonl"))
                .replay(List.of(CheckType.of(check))).stream()
                .map(result -> result.flag().reason())
                .toList();
    }

    /** Every recording in a folder. An empty name means all of them. */
    public static List<Path> files(String folder) throws IOException {
        try (var files = Files.walk(folder().resolve(folder))) {
            return files.filter(file -> file.toString().endsWith(".jsonl")).sorted().toList();
        }
    }

    private static Path folder() {
        try {
            return Path.of(Replay.class.getResource("/recordings").toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }
}
