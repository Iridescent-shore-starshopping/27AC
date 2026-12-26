package ac27.testing;

import ac27.core.GameSession;
import ac27.core.client.Cheat;
import ac27.core.client.PlayerInput;
import java.util.List;

/** Presses keys for a while. Inputs always look towards -Z, which is towards the goal. */
public final class Play {
    public static final PlayerInput STAND = PlayerInput.NONE;
    public static final PlayerInput WALK = new PlayerInput(1, 0, false, false, 0, 0);
    public static final PlayerInput WALK_AND_JUMP = new PlayerInput(1, 0, true, false, 0, 0);
    public static final PlayerInput JUMP = new PlayerInput(0, 0, true, false, 0, 0);

    private Play() {}

    public static void hold(GameSession session, PlayerInput input, int ticks, Cheat... cheats) {
        for (int i = 0; i < ticks; i++) {
            session.tick(input, List.of(cheats));
        }
    }
}
