package ac27.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class FlagHistoryTest {

    @Test
    void countsPerCheckAndKeepsTheLastReason() {
        var history = new FlagHistory();
        assertEquals(List.of(), history.describe(0));
        history.add("speed", "first", 1000);
        history.add("speed", "second", 3000);
        history.add("fly", "hover", 5000);
        assertEquals(List.of(
                "fly: 1 flag, last one 0 s ago (hover)",
                "speed: 2 flags, last one 2 s ago (second)"), history.describe(5500));
    }
}
