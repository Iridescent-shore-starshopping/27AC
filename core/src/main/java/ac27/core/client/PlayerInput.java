package ac27.core.client;

/**
 * What the player is pressing during one tick.
 *
 * @param forward 1 for forwards, -1 for backwards, 0 for neither
 * @param strafe 1 for right, -1 for left, 0 for neither
 * @param up the jump key, which some cheats also use to rise
 * @param down the descend key, only used by cheats
 * @param yaw view direction in radians: 0 looks towards -Z, positive turns right
 * @param pitch view direction in radians: positive looks up
 */
public record PlayerInput(int forward, int strafe, boolean up, boolean down, double yaw, double pitch) {
    public static final PlayerInput NONE = new PlayerInput(0, 0, false, false, 0, 0);
}
