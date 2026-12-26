package ac27.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Counts one player's flags since they joined. */
final class FlagHistory {

    private record Entry(int count, String lastReason, long lastMillis) {
    }

    private final Map<String, Entry> entries = new TreeMap<>();

    void add(String check, String reason, long nowMillis) {
        var old = entries.get(check);
        entries.put(check, new Entry(old == null ? 1 : old.count() + 1, reason, nowMillis));
    }

    /** One line per check. Empty if there are no flags. */
    List<String> describe(long nowMillis) {
        var lines = new ArrayList<String>();
        entries.forEach((check, entry) -> lines.add(check + ": " + entry.count() + (entry.count() == 1 ? " flag" : " flags") + ", last one "
                + (nowMillis - entry.lastMillis()) / 1000 + " s ago (" + entry.lastReason() + ")"));
        return lines;
    }
}
