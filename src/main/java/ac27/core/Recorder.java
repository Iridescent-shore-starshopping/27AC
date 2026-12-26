package ac27.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Records one player until it is saved. */
final class Recorder {

    /** Five minutes, so a forgotten recording can't grow forever. */
    static final int MAX_TICKS = 5 * 60 * 20;

    private final Path file;
    private final RecordingWriter writer = new RecordingWriter();
    private final Map<String, Integer> flags = new TreeMap<>();
    private int ticks;

    Recorder(Path file) {
        this.file = file;
    }

    void add(Step step, List<PlayerSession.Result> results) {
        writer.add(step);
        if (step instanceof Step.Tick) {
            ticks++;
        }
        results.forEach(result -> flags.merge(result.check().name(), 1, Integer::sum));
    }

    boolean isFull() {
        return ticks >= MAX_TICKS;
    }

    /** Saves the file and returns a summary for the player. Never replaces an existing file. */
    String save() throws IOException {
        if (ticks == 0) {
            return "Nothing was recorded.";
        }
        Files.createDirectories(file.getParent());
        Files.writeString(file, writer.text(), StandardOpenOption.CREATE_NEW);
        String flagged = flags.isEmpty() ? "none" : flags.entrySet().stream()
                .map(entry -> entry.getKey() + " x" + entry.getValue())
                .collect(Collectors.joining(", "));
        // Without the file ending, because Paper would turn "name.jsonl" into a web link.
        String name = file.getFileName().toString().replaceFirst("\\.jsonl$", "");
        return "Saved recording " + name + " (" + ticks / 20 + " seconds, flags: " + flagged + ")";
    }
}
