package ac27.core;

/**
 * How the server says the player is moving.
 *
 * @param usingItem eating, drinking, blocking, drawing a bow and so on
 * @param speedAttribute the movement speed attribute, including sprinting and Speed potions
 * @param stepHeight how high the player can step up without jumping, in blocks
 * @param pingMillis the player's latest ping
 */
public record Movement(
        boolean sprinting,
        boolean sneaking,
        boolean swimming,
        boolean gliding,
        boolean usingItem,
        double speedAttribute,
        double stepHeight,
        int pingMillis) {

    /** An ordinary player who is walking. */
    public static final Movement WALKING = new Movement(false, false, false, false, false, 0.1, 0.6, 50);
}
