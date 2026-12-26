package ac27.core;

import java.util.Optional;

/** What checks may know about a player. Read-only for checks. */
public final class PlayerData {

    private Surroundings surroundings = new Surroundings(true, false, false);
    private String exemption;

    public Surroundings surroundings() {
        return surroundings;
    }

    /** Why normal movement rules don't apply right now, or empty if they do. */
    public Optional<String> movementExemption() {
        return Optional.ofNullable(exemption);
    }

    void update(Surroundings surroundings, String exemption) {
        this.surroundings = surroundings;
        this.exemption = exemption;
    }
}
