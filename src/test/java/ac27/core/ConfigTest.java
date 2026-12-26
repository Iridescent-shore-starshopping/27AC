package ac27.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigTest {

    @CheckInfo(name = "sample", author = "test")
    public static final class SampleCheck implements Check {
        @Setting(value = "How many blocks.", min = 1, max = 10)
        private double maxBlocks = 2.5;
        @Setting("How many ticks.")
        private int ticks = 20;
        @Setting("Be strict.")
        private boolean strict = true;

        @Override
        public Verdict onEvent(PlayerEvent event, PlayerData player) {
            return Verdict.ok();
        }
    }

    @CheckInfo(name = "wrong", author = "test")
    public static final class WrongCheck implements Check {
        @Setting("Text isn't supported.")
        private String text = "";

        @Override
        public Verdict onEvent(PlayerEvent event, PlayerData player) {
            return Verdict.ok();
        }
    }

    @TempDir
    private Path folder;
    private Path file;
    private final List<String> warnings = new ArrayList<>();

    @BeforeEach
    void chooseFile() {
        file = folder.resolve("27AC/config.yml");
    }

    @Test
    void aNewFileListsEverySettingWithItsComment() throws IOException {
        var config = load();
        String text = Files.readString(file);
        assertTrue(text.contains("max-blocks: 2.5"), text);
        assertTrue(text.contains("# How many blocks."), text);
        assertTrue(text.contains("ticks: 20"), text);
        assertTrue(text.contains("strict: true"), text);
        assertEquals(60, config.alertIntervalTicks());
        assertEquals(1, config.checks().size());
        assertEquals(List.of(), warnings);
    }

    @Test
    void ownerValuesReachTheCheckAndStayInTheFile() throws IOException {
        write("""
                # my note
                alert-interval-seconds: 0.5
                checks:
                  sample:
                    max-blocks: 4
                    strict: false
                """);
        var config = load();
        var check = (SampleCheck) config.checks().getFirst().create();
        assertEquals(4, check.maxBlocks);
        assertEquals(20, check.ticks);
        assertEquals(false, check.strict);
        assertEquals(10, config.alertIntervalTicks());

        String text = Files.readString(file);
        assertTrue(text.contains("# my note"), text);
        assertTrue(text.contains("max-blocks: 4"), text);
        assertTrue(text.contains("ticks: 20"), text);
        assertEquals(List.of(), warnings);
    }

    @Test
    void aCheckCanBeTurnedOff() throws IOException {
        write("checks: {sample: {enabled: false}}");
        assertEquals(List.of(), load().checks());
    }

    @Test
    void wrongValuesWarnAndFallBackToTheDefault() throws IOException {
        write("""
                alert-interval-seconds: often
                checks:
                  sample: {enabled: maybe, max-blocks: 99, ticks: 1.5, strict: 3}
                """);
        var config = load();
        var check = (SampleCheck) config.checks().getFirst().create();
        assertEquals(2.5, check.maxBlocks);
        assertEquals(20, check.ticks);
        assertEquals(true, check.strict);
        assertEquals(60, config.alertIntervalTicks());
        assertEquals(5, warnings.size(), warnings.toString());
        assertTrue(Files.readString(file).contains("99"));
    }

    @Test
    void aBrokenFileIsNeverOverwritten() throws IOException {
        String broken = "checks:\n  sample: [oops\n";
        write(broken);
        assertEquals(1, load().checks().size());
        assertEquals(broken, Files.readString(file));
        assertEquals(1, warnings.size());
    }

    @Test
    void mistakesInCodeAreExplained() {
        assertThrows(IllegalArgumentException.class, () -> CheckSettings.fields(WrongCheck.class));
        var unknown = CheckType.of(SampleCheck.class).withSettings(Map.of("nope", 1));
        assertThrows(IllegalArgumentException.class, unknown::create);
    }

    private Config load() throws IOException {
        return Config.load(file, List.of(CheckType.of(SampleCheck.class)), warnings::add);
    }

    private void write(String text) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }
}
