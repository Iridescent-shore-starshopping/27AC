package ac27.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.client.Client;
import ac27.core.client.PlayerInput;
import ac27.core.world.Block;
import ac27.core.world.BlockPos;
import ac27.core.world.World;
import java.util.List;
import org.junit.jupiter.api.Test;

class MovementTest {
    private final World world = new World(new Vec3(0.5, 1, 0.5));
    private final Client client = new Client(world.readOnly());

    MovementTest() {
        for (int x = -10; x <= 10; x++) {
            for (int z = -10; z <= 10; z++) {
                world.setBlock(new BlockPos(x, 0, z), Block.STONE);
            }
        }
    }

    private void hold(PlayerInput input, int ticks) {
        for (int i = 0; i < ticks; i++) {
            client.tick(input, List.of());
        }
    }

    @Test
    void standingStillStaysOnTheGround() {
        hold(PlayerInput.NONE, 50);
        assertEquals(world.spawn(), client.motion().position());
        assertTrue(client.motion().onGround());
    }

    @Test
    void aJumpRisesAboutOneAndAQuarterBlocksAndLands() {
        double highest = 0;
        client.tick(new PlayerInput(0, 0, true, false, 0, 0), List.of());
        assertFalse(client.motion().onGround());
        for (int i = 0; i < 20; i++) {
            hold(PlayerInput.NONE, 1);
            highest = Math.max(highest, client.motion().position().y() - 1);
        }
        assertEquals(1.25, highest, 0.01);
        assertEquals(1, client.motion().position().y(), 1e-9);
    }

    @Test
    void walkingFollowsTheViewDirection() {
        hold(new PlayerInput(1, 0, false, false, 0, 0), 10);
        assertEquals(0.5 - 2.15, client.motion().position().z(), 1e-6);
        hold(new PlayerInput(1, 0, false, false, Math.PI / 2, 0), 10);
        assertEquals(0.5 + 2.15, client.motion().position().x(), 1e-6);
    }

    @Test
    void diagonalWalkingIsNotFaster() {
        hold(new PlayerInput(1, 1, false, false, 0, 0), 10);
        assertEquals(2.15, client.motion().position().minus(world.spawn()).horizontalLength(), 1e-6);
    }

    @Test
    void wallsStopThePlayer() {
        for (int x = -10; x <= 10; x++) {
            world.setBlock(new BlockPos(x, 1, -3), Block.STONE);
        }
        hold(new PlayerInput(1, 1, false, false, 0, 0), 30);
        // The wall's near face is at z = -2 and the player is 0.6 wide. Sliding along it still works.
        assertEquals(-1.7, client.motion().position().z(), 1e-9);
        assertTrue(client.motion().position().x() > 3);
    }

    @Test
    void ceilingsStopAJump() {
        world.setBlock(new BlockPos(0, 3, 0), Block.STONE);
        client.tick(new PlayerInput(0, 0, true, false, 0, 0), List.of());
        assertEquals(1.2, client.motion().position().y(), 1e-9);
    }
}
