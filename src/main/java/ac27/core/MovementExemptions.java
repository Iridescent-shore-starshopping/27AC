package ac27.core;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/** Tracks which exemptions a player has. Counts client ticks. */
final class MovementExemptions {

    private final Map<Exemption, Integer> ticksSinceCause = new EnumMap<>(Exemption.class);

    void start(Exemption exemption) {
        ticksSinceCause.put(exemption, 0);
    }

    /**
     * @param causes what applies to the player right now
     * @return everything the player is exempt for during this tick
     */
    Set<Exemption> tick(Surroundings surroundings, Set<Exemption> causes) {
        boolean onGround = surroundings.hasAny(Contact.GROUND);
        ticksSinceCause.replaceAll((exemption, ticks) -> ticks + 1);
        ticksSinceCause.entrySet().removeIf(entry -> entry.getKey().isOver(entry.getValue(), onGround));

        causes.forEach(this::start);
        if (surroundings.hasAny(Contact.ICE)) {
            start(Exemption.ICE);
        }
        if (surroundings.hasAny(Contact.BOUNCY)) {
            start(Exemption.SLIME);
        }
        if (surroundings.hasAny(Contact.UNLOADED_CHUNK)) {
            start(Exemption.UNLOADED_CHUNK);
        }
        return Set.copyOf(ticksSinceCause.keySet());
    }
}
