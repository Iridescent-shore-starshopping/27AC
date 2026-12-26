package ac27.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PlayerSessionTest {

    @CheckInfo(name = "spy", author = "test")
    public static final class SpyCheck implements Check {
        static PlayerData seen;
        static PlayerEvent lastEvent;

        @Override
        public Verdict onEvent(PlayerEvent event, PlayerData player) {
            seen = player;
            lastEvent = event;
            return Verdict.flag(1, "seen");
        }
    }

    @CheckInfo(name = "broken", author = "test")
    public static final class BrokenCheck implements Check {
        @Override
        public Verdict onEvent(PlayerEvent event, PlayerData player) {
            throw new IllegalStateException("oops");
        }
    }

    private final List<String> crashes = new ArrayList<>();
    private final PlayerSession session = new PlayerSession(
            List.of(CheckType.of(BrokenCheck.class), CheckType.of(SpyCheck.class)),
            (check, error) -> crashes.add(check.name()));
    private long clock;

    @Test
    void aCrashingCheckStopsAloneAndIsReportedOnce() {
        assertEquals(1, tick(0, 50).size());
        assertEquals(1, tick(0, 50).size());
        assertEquals(List.of("broken"), crashes);
    }

    @Test
    void historyGoesBackTwoSecondsAndNoFurther() {
        for (int i = 0; i < 100; i++) {
            tick(i, 50);
        }
        assertEquals(99, xTicksAgo(0));
        assertEquals(59, xTicksAgo(PlayerData.HISTORY_TICKS));
        assertTrue(SpyCheck.seen.ticksAgo(PlayerData.HISTORY_TICKS + 1).isEmpty());
        assertTrue(SpyCheck.seen.ticksAgo(-1).isEmpty());
    }

    @Test
    void teleportingClearsHistory() {
        tick(1, 50);
        session.handle(new Step.Teleported());
        tick(100, 50);
        assertTrue(SpyCheck.seen.ticksAgo(1).isEmpty());
        assertTrue(SpyCheck.seen.exemptions().contains(Exemption.TELEPORT));
    }

    @Test
    void stallsCountAsLagButNormalJitterDoesNot() {
        tick(0, 50);
        tick(0, PlayerSession.LAG_MILLIS);
        assertFalse(SpyCheck.seen.exemptions().contains(Exemption.LAG));
        tick(0, PlayerSession.LAG_MILLIS + 1);
        assertTrue(SpyCheck.seen.exemptions().contains(Exemption.LAG));
    }

    @Test
    void aStalledServerCountsAsLag() {
        session.handle(new Step.ServerLagged());
        tick(0, 50);
        assertTrue(SpyCheck.seen.exemptions().contains(Exemption.LAG));
    }

    @Test
    void checksSeeKnockbackAndGetTheExemption() {
        var knockback = new Knockback(0.4, 0.4, 0, false, Knockback.Stage.SENT);
        session.handle(new Step.Happened(knockback));
        assertEquals(knockback, SpyCheck.lastEvent);
        tick(0, 50);
        assertTrue(SpyCheck.seen.exemptions().contains(Exemption.LAUNCH));
    }

    @Test
    void ignoringAnExemptionOnlyIgnoresThatOne() {
        for (int i = 0; i < 70; i++) {
            tick(0, 50);
        }
        assertFalse(SpyCheck.seen.isExempt());
        session.handle(new Step.Tick(new ClientTick(new Position(0, 0, 0), 0, 0, true, clock += 50), new Snapshot(
                Surroundings.of(Contact.GROUND), Movement.WALKING, Set.of(Exemption.GLIDING, Exemption.VEHICLE))));
        assertTrue(SpyCheck.seen.isExemptIgnoring(Exemption.GLIDING));
        assertFalse(SpyCheck.seen.isExemptIgnoring(Exemption.GLIDING, Exemption.VEHICLE));
    }

    private static double xTicksAgo(int ticks) {
        return SpyCheck.seen.ticksAgo(ticks).orElseThrow().position().x();
    }

    private List<PlayerSession.Result> tick(double x, long millisLater) {
        clock += millisLater;
        return session.handle(new Step.Tick(new ClientTick(new Position(x, 0, 0), 0, 0, true, clock),
                new Snapshot(Surroundings.of(Contact.GROUND), Movement.WALKING, Set.of())));
    }
}
