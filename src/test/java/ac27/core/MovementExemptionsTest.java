package ac27.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class MovementExemptionsTest {

    private static final Surroundings GROUND = Surroundings.of(Contact.GROUND);
    private static final Surroundings AIR = Surroundings.of();

    private final MovementExemptions exemptions = new MovementExemptions();

    @Test
    void nothingAppliesByDefault() {
        assertEquals(Set.of(), exemptions.tick(GROUND, Set.of()));
    }

    @ParameterizedTest
    @CsvSource({"ICE,ICE", "BOUNCY,SLIME", "UNLOADED_CHUNK,UNLOADED_CHUNK"})
    void contactsCauseExemptions(Contact contact, Exemption expected) {
        assertEquals(Set.of(expected), exemptions.tick(Surroundings.of(contact), Set.of()));
    }

    @ParameterizedTest
    @EnumSource
    void everyExemptionLastsWhileItsCauseDoes(Exemption cause) {
        for (int i = 0; i < 300; i++) {
            assertEquals(Set.of(cause), exemptions.tick(GROUND, Set.of(cause)));
        }
    }

    @ParameterizedTest
    @EnumSource
    void everyExemptionEndsEvenInTheAir(Exemption cause) {
        exemptions.tick(AIR, Set.of(cause));
        for (int i = 0; i < Exemption.MAX_TICKS; i++) {
            exemptions.tick(AIR, Set.of());
        }
        assertEquals(Set.of(), exemptions.tick(AIR, Set.of()));
    }

    @Test
    void landingEndsALaunchButNotTooEarly() {
        exemptions.start(Exemption.LAUNCH);
        for (int i = 0; i < Exemption.MIN_TICKS; i++) {
            assertTrue(exemptions.tick(GROUND, Set.of()).contains(Exemption.LAUNCH));
        }
        assertFalse(exemptions.tick(GROUND, Set.of()).contains(Exemption.LAUNCH));
    }
}
