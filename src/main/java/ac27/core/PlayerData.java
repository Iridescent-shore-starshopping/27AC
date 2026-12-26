package ac27.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** What checks may know about a player. Read-only for checks. */
public final class PlayerData {

    /** Two seconds. Shorter than the teleport exemption, so a teleport never looks like a move. */
    public static final int HISTORY_TICKS = 40;

    private final List<ClientTick> history = new ArrayList<>();
    private Surroundings surroundings = Surroundings.of(Contact.GROUND);
    private Movement movement = Movement.WALKING;
    private Set<Exemption> exemptions = Set.of(Exemption.TELEPORT);

    public Surroundings surroundings() {
        return surroundings;
    }

    public Movement movement() {
        return movement;
    }

    /**
     * An earlier client tick. 0 is the latest one, 1 the one before it, and so on. Empty if it's
     * older than {@link #HISTORY_TICKS} or from before a teleport.
     */
    public Optional<ClientTick> ticksAgo(int ticks) {
        int index = history.size() - 1 - ticks;
        return ticks >= 0 && index >= 0 ? Optional.of(history.get(index)) : Optional.empty();
    }

    public Set<Exemption> exemptions() {
        return exemptions;
    }

    /** True if the player has any exemption. The safe default for a movement check. */
    public boolean isExempt() {
        return !exemptions.isEmpty();
    }

    /**
     * Like {@link #isExempt()}, but ignores exemptions that don't matter to your check. An elytra
     * check, for example, must ignore {@link Exemption#GLIDING}.
     */
    public boolean isExemptIgnoring(Exemption... ignored) {
        return !Arrays.asList(ignored).containsAll(exemptions);
    }

    void tick(ClientTick tick, Snapshot snapshot, Set<Exemption> exemptions) {
        history.add(tick);
        if (history.size() > HISTORY_TICKS + 1) {
            history.removeFirst();
        }
        this.surroundings = snapshot.surroundings();
        this.movement = snapshot.movement();
        this.exemptions = exemptions;
    }

    void forgetHistory() {
        history.clear();
    }
}
