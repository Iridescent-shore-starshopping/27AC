package ac27.core;

/**
 * What the server's world looks like around a player.
 *
 * @param support something to stand on is at most half a block below the feet
 * @param slowsFalling the player touches a liquid, a ladder, a cobweb or similar
 * @param bouncy the support is a slime block or a bed
 */
public record Surroundings(boolean support, boolean slowsFalling, boolean bouncy) {
}
