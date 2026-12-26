package ac27.core;

import java.util.HashMap;
import java.util.Map;

/** Lets one alert per check through every few seconds, so staff chat stays readable. */
final class AlertThrottle {

    private final Map<String, Integer> lastAlert = new HashMap<>();
    private final int intervalTicks;

    AlertThrottle(int intervalTicks) {
        this.intervalTicks = intervalTicks;
    }

    boolean allow(String check, int serverTick) {
        Integer last = lastAlert.get(check);
        if (last != null && serverTick - last < intervalTicks) {
            return false;
        }
        lastAlert.put(check, serverTick);
        return true;
    }
}
