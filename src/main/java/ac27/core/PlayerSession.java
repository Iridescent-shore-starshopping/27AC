package ac27.core;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/** Runs every check for one player. Knows nothing about the server, so tests can drive it. */
public final class PlayerSession {

    /** A longer silence between two client ticks counts as lag. */
    static final long LAG_MILLIS = 250;

    /** A flag together with the check that raised it. */
    public record Result(CheckType check, Verdict.Flag flag) {
    }

    private final PlayerData data = new PlayerData();
    private final MovementExemptions exemptions = new MovementExemptions();
    private final Map<CheckType, Check> checks = new LinkedHashMap<>();
    private final BiConsumer<CheckType, RuntimeException> onCrash;

    /** @param onCrash told when a check throws; that check then stops running for this player */
    public PlayerSession(List<CheckType> types, BiConsumer<CheckType, RuntimeException> onCrash) {
        types.forEach(type -> checks.put(type, type.create()));
        this.onCrash = onCrash;
        teleported();
    }

    /** Feeds one step to the checks and returns their flags. */
    public List<Result> handle(Step step) {
        return switch (step) {
            case Step.Tick(ClientTick tick, Snapshot snapshot) -> onTick(tick, snapshot);
            case Step.Happened(PlayerEvent event) -> {
                if (event instanceof Knockback) {
                    exemptions.start(Exemption.LAUNCH);
                }
                yield runChecks(event);
            }
            case Step.Teleported() -> {
                teleported();
                yield List.of();
            }
            case Step.ServerLagged() -> {
                exemptions.start(Exemption.LAG);
                yield List.of();
            }
        };
    }

    private void teleported() {
        exemptions.start(Exemption.TELEPORT);
        data.forgetHistory();
    }

    private List<Result> onTick(ClientTick tick, Snapshot snapshot) {
        var causes = EnumSet.noneOf(Exemption.class);
        causes.addAll(snapshot.exemptionCauses());
        data.ticksAgo(0)
                .filter(last -> tick.receivedAtMillis() - last.receivedAtMillis() > LAG_MILLIS)
                .ifPresent(last -> causes.add(Exemption.LAG));
        data.tick(tick, snapshot, exemptions.tick(snapshot.surroundings(), causes));
        return runChecks(tick);
    }

    private List<Result> runChecks(PlayerEvent event) {
        var results = new ArrayList<Result>();
        for (var entry : List.copyOf(checks.entrySet())) {
            try {
                if (entry.getValue().onEvent(event, data) instanceof Verdict.Flag flag) {
                    results.add(new Result(entry.getKey(), flag));
                }
            } catch (RuntimeException e) {
                checks.remove(entry.getKey());
                onCrash.accept(entry.getKey(), e);
            }
        }
        return results;
    }
}
