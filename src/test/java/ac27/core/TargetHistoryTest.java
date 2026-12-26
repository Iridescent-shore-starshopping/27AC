package ac27.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class TargetHistoryTest {

    private static final Box HERE = new Box(0, 0, 0, 1, 2, 1);
    private static final Box THERE = new Box(5, 0, 0, 6, 2, 1);

    private final TargetHistory history = new TargetHistory();

    @Test
    void slowConnectionsSeeFurtherBack() {
        history.add(1, 100, HERE);
        history.add(1, 115, THERE);
        assertEquals(List.of(THERE), history.visible(1, 115, 0));
        assertEquals(List.of(HERE, THERE), history.visible(1, 115, 350));
        assertEquals(List.of(), history.visible(2, 115, 350));
    }

    @Test
    void oldPlacesAreForgotten() {
        history.add(1, 100, HERE);
        history.forgetOld(100 + TargetHistory.MAX_TICKS + 1);
        assertEquals(List.of(), history.visible(1, 100, 1_000_000));
    }

    @Test
    void boxesMeasureDistanceAndAngle() {
        assertEquals(0, HERE.distance(0.5, 1, 0.5));
        assertEquals(4, THERE.distance(1, 1, 0.5));
        assertEquals(5, HERE.distance(4, 1, 5), 1e-9);
        assertEquals(0, HERE.angle(0.5, 1, -3, 0, 0), 1e-4); // yaw 0 looks towards positive z
        assertEquals(180, HERE.angle(0.5, 1, -3, 180, 0), 1e-4);
        assertEquals(90, HERE.angle(0.5, 1, -3, 0, 90), 1e-4);
        assertEquals(0, HERE.angle(0.5, 1, 0.5, 77, 13));
    }
}
