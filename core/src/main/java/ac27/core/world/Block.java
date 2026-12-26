package ac27.core.world;

public enum Block {
    AIR(false),
    STONE(true),
    /** Standing on one of these wins the level. */
    GOAL(true);

    private final boolean solid;

    Block(boolean solid) {
        this.solid = solid;
    }

    public boolean isSolid() {
        return solid;
    }
}
