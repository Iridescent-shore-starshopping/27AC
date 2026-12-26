package ac27.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HandsTest {

    private final Hands hands = new Hands();

    @Test
    void honestMiningReachesFullProgress() {
        hands.startDigging(0.125);
        for (int i = 0; i < 8; i++) {
            hands.tick(0.125);
        }
        assertEquals(new BlockBroken(1.0, 8), hands.finishDigging());
        assertNull(hands.finishDigging());
    }

    @Test
    void landingWhileMiningUsesTheFasterSpeed() {
        hands.startDigging(0.05); // in the air
        hands.tick(0.25);
        hands.tick(0.25);
        assertEquals(0.5, hands.finishDigging().progress(), 1e-9);
    }

    @Test
    void instantBlocksAreLeftOut() {
        hands.startDigging(1);
        assertFalse(hands.isDigging());
        assertNull(hands.finishDigging());
    }

    @Test
    void diggingIsNotClicking() {
        assertTrue(hands.swing().leftClick());
        hands.startDigging(0.1);
        assertFalse(hands.swing().leftClick());
        hands.stopDigging();
        assertFalse(hands.swing().leftClick());
        for (int i = 0; i < 8; i++) {
            hands.tick(0);
        }
        assertTrue(hands.swing().leftClick());
    }
}
