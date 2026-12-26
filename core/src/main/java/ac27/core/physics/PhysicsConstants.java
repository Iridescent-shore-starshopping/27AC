package ac27.core.physics;

/** Every physics number in the game. Distances are in blocks, times in ticks. */
public final class PhysicsConstants {
    public static final int TICKS_PER_SECOND = 20;

    public static final double GRAVITY = 0.08;
    public static final double VERTICAL_DRAG = 0.98;
    public static final double JUMP_VELOCITY = 0.42;
    public static final double WALK_SPEED = 0.215;

    public static final double PLAYER_WIDTH = 0.6;
    public static final double PLAYER_HEIGHT = 1.8;
    public static final double EYE_HEIGHT = 1.62;

    private PhysicsConstants() {}
}
