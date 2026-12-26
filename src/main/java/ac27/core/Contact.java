package ac27.core;

/** Something in the server's world that touches the player, or nearly does. */
public enum Contact {
    /** Something to stand on, at most half a block below the feet. */
    GROUND,
    /** The ground is ice of any kind. */
    ICE,
    /** The ground is a slime block or a bed. */
    BOUNCY,
    /** The body is in a block that holds water or lava. */
    LIQUID,
    /** There is water or lava in the block under the feet, at most half a block down. */
    LIQUID_BELOW,
    /** A ladder, vine, scaffolding or similar. */
    CLIMBABLE,
    /** Cobweb, powder snow, honey or a berry bush. */
    STICKY,
    /** A solid block right beside the body. */
    WALL,
    /** A solid block at most half a block above the head. */
    CEILING,
    /** The body is inside a solid block. */
    INSIDE_BLOCK,
    /** The chunk isn't loaded, so nothing else is known. */
    UNLOADED_CHUNK
}
