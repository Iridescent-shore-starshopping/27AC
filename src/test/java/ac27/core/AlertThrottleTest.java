package ac27.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AlertThrottleTest {

    @Test
    void repeatsWaitButOtherChecksDoNot() {
        var throttle = new AlertThrottle(60);
        assertTrue(throttle.allow("fly", 100));
        assertFalse(throttle.allow("fly", 159));
        assertTrue(throttle.allow("reach", 101));
        assertTrue(throttle.allow("fly", 160));
    }
}
