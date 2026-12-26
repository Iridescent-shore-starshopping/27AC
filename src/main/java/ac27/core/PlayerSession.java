package ac27.core;

import java.util.ArrayList;
import java.util.List;

/** Runs every check for one player. Knows nothing about the server, so tests can drive it. */
public final class PlayerSession {

    /** A flag together with the check that raised it. */
    public record Result(Check check, Verdict.Flag flag) {
    }

    private final PlayerData data = new PlayerData();
    private final MovementExemptions exemptions = new MovementExemptions();
    private final List<Check> checks;

    public PlayerSession(List<Check> checks) {
        this.checks = List.copyOf(checks);
    }

    public void grace() {
        exemptions.grace();
    }

    public void launch() {
        exemptions.launch();
    }

    /** @param altered an effect or state that changes physics right now, or null */
    public List<Result> handle(ClientTick tick, Surroundings surroundings, String altered) {
        data.update(surroundings, exemptions.tick(surroundings, altered));
        var results = new ArrayList<Result>();
        for (Check check : checks) {
            if (check.onEvent(tick, data) instanceof Verdict.Flag flag) {
                results.add(new Result(check, flag));
            }
        }
        return results;
    }
}
