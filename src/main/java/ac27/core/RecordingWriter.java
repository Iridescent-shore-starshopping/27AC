package ac27.core;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Set;
import java.util.TreeSet;

/**
 * Turns steps into text, one JSON object per line.
 *
 * <p>Recordings end up in a public repository, so they hold no name, UUID, IP address, date or
 * world position: time starts at 0, and x and z are counted from the block where it started.
 */
final class RecordingWriter {

    static final String FORMAT = "27ac-recording";
    static final int VERSION = 2;

    private static final Gson GSON = new Gson();

    private final StringBuilder text = new StringBuilder();
    private boolean started;
    private double originX;
    private double originZ;
    private long startMillis;
    private Snapshot last;

    RecordingWriter() {
        var header = new JsonObject();
        header.addProperty("format", FORMAT);
        header.addProperty("version", VERSION);
        line(header);
    }

    void add(Step step) {
        var json = new JsonObject();
        switch (step) {
            case Step.Tick(ClientTick tick, Snapshot snapshot) -> {
                json.addProperty("step", "tick");
                addTick(json, tick);
                addSnapshot(json, snapshot);
            }
            case Step.Happened(PlayerEvent event) -> {
                json.addProperty("step", "event");
                json.addProperty("type", event.getClass().getSimpleName());
                json.add("data", GSON.toJsonTree(event));
            }
            case Step.Teleported() -> json.addProperty("step", "teleport");
            case Step.ServerLagged() -> json.addProperty("step", "server-lag");
        }
        line(json);
    }

    String text() {
        return text.toString();
    }

    private void addTick(JsonObject json, ClientTick tick) {
        if (!started) {
            started = true;
            originX = Math.floor(tick.position().x());
            originZ = Math.floor(tick.position().z());
            startMillis = tick.receivedAtMillis();
        }
        json.addProperty("ms", tick.receivedAtMillis() - startMillis);
        json.addProperty("x", tick.position().x() - originX);
        json.addProperty("y", tick.position().y());
        json.addProperty("z", tick.position().z() - originZ);
        json.addProperty("yaw", tick.yaw());
        json.addProperty("pitch", tick.pitch());
        json.addProperty("ground", tick.claimsOnGround());
    }

    /** Only writes what changed since the previous tick. */
    private void addSnapshot(JsonObject json, Snapshot now) {
        if (last == null || !last.surroundings().equals(now.surroundings())) {
            json.add("contacts", names(now.surroundings().contacts()));
        }
        if (last == null || !last.movement().equals(now.movement())) {
            json.add("movement", GSON.toJsonTree(now.movement()));
        }
        if (last == null || !last.exemptionCauses().equals(now.exemptionCauses())) {
            json.add("exempt", names(now.exemptionCauses()));
        }
        last = now;
    }

    private static <E extends Enum<E>> JsonArray names(Set<E> values) {
        var names = new JsonArray();
        new TreeSet<>(values).forEach(value -> names.add(value.name()));
        return names;
    }

    private void line(JsonObject json) {
        text.append(GSON.toJson(json)).append('\n');
    }
}
