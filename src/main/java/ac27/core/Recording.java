package ac27.core;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Real or simulated play that can be run through checks again, without Minecraft. */
public record Recording(List<Step> steps) {

    private static final Gson GSON = new Gson();

    public Recording {
        steps = List.copyOf(steps);
    }

    public static Recording read(Path file) throws IOException {
        try {
            return parse(Files.readString(file));
        } catch (IllegalArgumentException e) {
            throw new IOException(file.getFileName() + ": " + e.getMessage(), e);
        }
    }

    /** Runs the checks over the whole recording and returns every flag in order. */
    public List<PlayerSession.Result> replay(List<CheckType> checks) {
        var session = new PlayerSession(checks, (check, error) -> {
            throw new IllegalStateException("Check " + check.name() + " crashed", error);
        });
        var results = new ArrayList<PlayerSession.Result>();
        steps.forEach(step -> results.addAll(session.handle(step)));
        return results;
    }

    static Recording parse(String text) {
        var lines = text.lines().toList();
        var steps = new ArrayList<Step>();
        var reader = new StepReader();
        for (int i = 0; i < lines.size(); i++) {
            try {
                var json = GSON.fromJson(lines.get(i), JsonObject.class);
                if (i == 0) {
                    requireSupported(json);
                } else {
                    steps.add(reader.read(json));
                }
            } catch (RuntimeException e) {
                throw new IllegalArgumentException("line " + (i + 1) + " is not valid: " + e.getMessage(), e);
            }
        }
        if (steps.isEmpty()) {
            throw new IllegalArgumentException("the recording is empty");
        }
        return new Recording(steps);
    }

    private static void requireSupported(JsonObject header) {
        if (header == null || !header.has("format")
                || !header.get("format").getAsString().equals(RecordingWriter.FORMAT)) {
            throw new IllegalArgumentException("this is not a 27AC recording");
        }
        int version = header.get("version").getAsInt();
        if (version != RecordingWriter.VERSION) {
            throw new IllegalArgumentException("version " + version + " is not supported");
        }
    }

    /** Fills in what the writer left out because it hadn't changed. */
    private static final class StepReader {

        private Surroundings surroundings;
        private Movement movement;
        private Set<Exemption> causes;

        Step read(JsonObject json) {
            String step = json.get("step").getAsString();
            return switch (step) {
                case "tick" -> readTick(json);
                case "event" -> new Step.Happened(
                        (PlayerEvent) record(json.getAsJsonObject("data"), eventType(json.get("type").getAsString())));
                case "teleport" -> new Step.Teleported();
                case "server-lag" -> new Step.ServerLagged();
                default -> throw new IllegalArgumentException("unknown step " + step);
            };
        }

        private Step readTick(JsonObject json) {
            if (json.has("contacts")) {
                surroundings = new Surroundings(names(json, "contacts", Contact.class));
            }
            if (json.has("movement")) {
                movement = record(json.getAsJsonObject("movement"), Movement.class);
            }
            if (json.has("exempt")) {
                causes = names(json, "exempt", Exemption.class);
            }
            if (surroundings == null || movement == null || causes == null) {
                throw new IllegalArgumentException("the first tick needs contacts, movement and exempt");
            }
            var position = new Position(number(json, "x"), number(json, "y"), number(json, "z"));
            return new Step.Tick(
                    new ClientTick(position, json.get("yaw").getAsFloat(), json.get("pitch").getAsFloat(),
                            json.get("ground").getAsBoolean(), json.get("ms").getAsLong()),
                    new Snapshot(surroundings, movement, causes));
        }

        private static Class<?> eventType(String name) {
            for (Class<?> type : PlayerEvent.class.getPermittedSubclasses()) {
                if (type.getSimpleName().equals(name)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("unknown event " + name);
        }

        /** Gson would quietly use 0 for anything missing, so this looks first. */
        private static <T> T record(JsonObject json, Class<T> type) {
            for (var part : type.getRecordComponents()) {
                if (!json.has(part.getName())) {
                    throw new IllegalArgumentException(type.getSimpleName() + " needs " + part.getName());
                }
            }
            return GSON.fromJson(json, type);
        }

        private static double number(JsonObject json, String key) {
            return json.get(key).getAsDouble();
        }

        private static <E extends Enum<E>> Set<E> names(JsonObject json, String key, Class<E> type) {
            var values = new HashSet<E>();
            json.getAsJsonArray(key).forEach(name -> values.add(Enum.valueOf(type, name.getAsString())));
            return Set.copyOf(values);
        }
    }
}
