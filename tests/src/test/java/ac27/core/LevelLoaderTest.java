package ac27.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ac27.core.level.LevelLoader;
import ac27.core.world.Block;
import ac27.core.world.BlockPos;
import org.junit.jupiter.api.Test;

class LevelLoaderTest {
    @Test
    void readsAMap() {
        var level = LevelLoader.parse("name My level\nspawn 0 1 0\n# floor\nfill STONE 1 0 1 0 0 0\nfill GOAL 5 0 5 5 0 5");
        assertEquals("My level", level.name());
        assertEquals(5, level.world().blocks().size());
        assertEquals(Block.GOAL, level.world().blockAt(new BlockPos(5, 0, 5)));
    }

    @Test
    void namesTheBrokenLine() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> LevelLoader.parse("name x\nspawn 0 1 0\nfill CHEESE 0 0 0 1 1 1"));
        assertTrue(error.getMessage().contains("line 3"), error.getMessage());
    }

    @Test
    void aLevelNeedsAGoal() {
        assertThrows(IllegalArgumentException.class, () -> LevelLoader.parse("name x\nspawn 0 1 0"));
    }
}
