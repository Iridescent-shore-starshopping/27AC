package ac27.checks.combat.noswing;

import ac27.core.Attack;
import ac27.core.Check;
import ac27.core.CheckInfo;
import ac27.core.ClientTick;
import ac27.core.PlayerData;
import ac27.core.PlayerEvent;
import ac27.core.Setting;
import ac27.core.Swing;
import ac27.core.Verdict;

/** Flags players who hit without swinging their arm. */
@CheckInfo(name = "no-swing", author = "27AC")
public final class NoSwingCheck implements Check {

    @Setting(value = "Flag after this many ticks in a row with a hit but no swing.", min = 1, max = 100)
    private int minHits = 3;

    private boolean attacked;
    private boolean swung;
    private int missing;

    @Override
    public Verdict onEvent(PlayerEvent event, PlayerData player) {
        switch (event) {
            case Attack attack -> attacked = true;
            case Swing swing -> swung = true;
            case ClientTick tick -> {
                return endTick();
            }
            default -> {
            }
        }
        return Verdict.ok();
    }

    private Verdict endTick() {
        boolean missed = attacked && !swung;
        boolean normal = attacked && swung;
        attacked = false;
        swung = false;
        if (normal) {
            missing = 0;
        }
        if (!missed || ++missing < minHits) {
            return Verdict.ok();
        }
        int hits = missing;
        missing = 0;
        return Verdict.flag(1, "hit " + hits + " times without swinging");
    }
}
