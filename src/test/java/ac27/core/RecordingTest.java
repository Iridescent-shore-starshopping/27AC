package ac27.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RecordingTest {

    private static final Movement SPRINTING = new Movement(true, false, false, false, true, 0.13, 0.6, 87);

    @Test
    void everyStepSurvivesWritingAndReading() {
        var steps = List.<Step>of(
                tick(0.25, 64, 0.5, 0, Surroundings.of(Contact.GROUND, Contact.ICE), Movement.WALKING, Set.of()),
                new Step.Teleported(),
                new Step.ServerLagged(),
                new Step.Happened(new Knockback(0.1, 0.4, -0.2, true, Knockback.Stage.ARRIVING)),
                new Step.Happened(new Swing(true)),
                new Step.Happened(new Attack(7, 3.25, 3, 12.5)),
                new Step.Happened(new BlockBroken(0.75, 6)),
                new Step.Happened(new BlockPlaced(2.5, 4.5)),
                new Step.Happened(new SlotChange(8)),
                new Step.Happened(new InventoryClick(false)),
                tick(1.1, 64.41999998688698, -3.7, 50, Surroundings.of(), SPRINTING, Set.of(Exemption.VEHICLE)),
                tick(1.2, 65, -3.7, 101, Surroundings.of(), SPRINTING, Set.of(Exemption.VEHICLE)));
        assertEquals(steps, Recording.parse(write(steps)).steps());
    }

    @Test
    void whereAndWhenItHappenedIsNotWritten() {
        String text = write(List.of(
                tick(-48213.5, 64, 91827.25, 1766780000000L, Surroundings.of(), Movement.WALKING, Set.of()),
                tick(-48212.5, 64, 91827.25, 1766780000050L, Surroundings.of(), Movement.WALKING, Set.of())));
        assertFalse(text.contains("4821"), text);
        assertFalse(text.contains("9182"), text);
        assertFalse(text.contains("17667"), text);
        var second = (Step.Tick) Recording.parse(text).steps().get(1);
        assertEquals(new Position(1.5, 64, 0.25), second.tick().position());
        assertEquals(50, second.tick().receivedAtMillis());
    }

    @Test
    void brokenFilesSayWhichLineIsWrong() {
        String good = write(List.of(new Step.Teleported()));
        assertProblem("", "empty");
        assertProblem("{}", "line 1");
        assertProblem("hello", "line 1");
        assertProblem(good.replace("\"version\":2", "\"version\":1"), "version 1");
        assertProblem(good + "{\"step\":\"dance\"}", "line 3");
        assertProblem(good + "{\"step\":\"tick\",\"ms\":0,\"x\":0,\"y\":0,\"z\":0,\"ground\":true}", "line 3");
        assertProblem(good + "{\"step\":\"event\",\"type\":\"Dance\",\"data\":{}}", "unknown event Dance");
        assertProblem(good + "{\"step\":\"event\",\"type\":\"SlotChange\",\"data\":{}}", "SlotChange needs slot");
        assertProblem(good + "\n", "line 3");
    }

    /** A new event type that this test forgets would otherwise go unnoticed. */
    @Test
    void everyEventTypeIsCovered() {
        assertEquals(8, PlayerEvent.class.getPermittedSubclasses().length,
                "Add the new event to everyStepSurvivesWritingAndReading");
    }

    @Test
    void savingNeverReplacesAFile(@TempDir Path folder) throws IOException {
        var file = folder.resolve("recordings/mine.jsonl");
        assertEquals("Nothing was recorded.", new Recorder(file).save());
        assertFalse(Files.exists(file));

        recorder(file).save();
        assertEquals(1, Recording.read(file).steps().size());
        assertThrows(FileAlreadyExistsException.class, () -> recorder(file).save());
    }

    @Test
    void recordingsHaveALimit() {
        var recorder = new Recorder(Path.of("unused"));
        for (int i = 0; i < Recorder.MAX_TICKS; i++) {
            assertFalse(recorder.isFull());
            recorder.add(tick(0, 0, 0, i, Surroundings.of(), Movement.WALKING, Set.of()), List.of());
        }
        assertTrue(recorder.isFull());
    }

    private static Recorder recorder(Path file) {
        var recorder = new Recorder(file);
        recorder.add(tick(0, 0, 0, 0, Surroundings.of(), Movement.WALKING, Set.of()), List.of());
        return recorder;
    }

    private static void assertProblem(String text, String expected) {
        var error = assertThrows(IllegalArgumentException.class, () -> Recording.parse(text));
        assertTrue(error.getMessage().contains(expected), error.getMessage());
    }

    private static String write(List<Step> steps) {
        var writer = new RecordingWriter();
        steps.forEach(writer::add);
        return writer.text();
    }

    private static Step tick(double x, double y, double z, long millis,
            Surroundings surroundings, Movement movement, Set<Exemption> causes) {
        return new Step.Tick(new ClientTick(new Position(x, y, z), 370.5f, -12.25f, false, millis),
                new Snapshot(surroundings, movement, causes));
    }
}
