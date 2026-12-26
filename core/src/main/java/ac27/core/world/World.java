package ac27.core.world;

import ac27.core.Vec3;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** The mutable map. Checks only ever receive it as a {@link WorldView}. */
public final class World implements WorldView {
    private final Map<BlockPos, Block> blocks = new LinkedHashMap<>();
    private final Map<Integer, Vec3> targets = new LinkedHashMap<>();
    private final Vec3 spawn;

    public World(Vec3 spawn) {
        this.spawn = spawn;
    }

    @Override
    public Block blockAt(BlockPos pos) {
        return blocks.getOrDefault(pos, Block.AIR);
    }

    @Override
    public Vec3 spawn() {
        return spawn;
    }

    @Override
    public Optional<Vec3> targetPosition(int targetId) {
        return Optional.ofNullable(targets.get(targetId));
    }

    public void setBlock(BlockPos pos, Block block) {
        if (block == Block.AIR) {
            blocks.remove(pos);
        } else {
            blocks.put(pos, block);
        }
    }

    public void setTarget(int targetId, Vec3 position) {
        targets.put(targetId, position);
    }

    /** Every block that is not air, in a stable order. */
    public Map<BlockPos, Block> blocks() {
        return Collections.unmodifiableMap(blocks);
    }

    /** Gives checks a view they cannot cast back to a mutable world. */
    public WorldView readOnly() {
        World world = this;
        return new WorldView() {
            @Override
            public Block blockAt(BlockPos pos) {
                return world.blockAt(pos);
            }

            @Override
            public Vec3 spawn() {
                return world.spawn();
            }

            @Override
            public Optional<Vec3> targetPosition(int targetId) {
                return world.targetPosition(targetId);
            }
        };
    }
}
