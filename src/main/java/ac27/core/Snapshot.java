package ac27.core;

import java.util.Set;

/**
 * What the server knows about a player at one moment.
 *
 * @param exemptionCauses reasons to be exempt that apply right now
 */
public record Snapshot(Surroundings surroundings, Movement movement, Set<Exemption> exemptionCauses) {
}
