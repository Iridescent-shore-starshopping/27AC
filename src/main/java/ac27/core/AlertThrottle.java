package ac27.core;

import java.util.HashMap;
import java.util.Map;

/** Lets one alert per check through every few seconds, so staff chat stays readable. */
final class AlertThrottle {

    static final int INTERVAL_TICKS = 60;

    private final Map<String, Integer> lastAlert = new HashMap<>();

    boolean allow(String check, int serverTick) {
        Integer last = lastAlert.get(check);
        if (last != null && serverTick - last < INTERVAL_TICKS) {
            return false;
        }
        lastAlert.put(check, serverTick);
        return true;
    }
}
