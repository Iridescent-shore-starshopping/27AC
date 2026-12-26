package ac27.core.level;

import ac27.core.Vec3;
import ac27.core.world.Block;
import ac27.core.world.BlockPos;
import ac27.core.world.World;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/** Reads the map files in {@code levels/}. The format is described in {@code levels/README.md}. */
public final class LevelLoader {
    private LevelLoader() {}

    /** Loads {@code levels/<id>.level}. */
    public static Level load(String id) {
        String path = "/levels/" + id + ".level";
        try (InputStream in = LevelLoader.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalArgumentException("No such level: " + path);
            }
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static Level parse(String text) {
        String name = null;
        World world = null;
        boolean hasGoal = false;
        int lineNumber = 0;
        for (String rawLine : text.lines().toList()) {
            lineNumber++;
            String line = rawLine.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] words = line.split("\\s+");
            try {
                switch (words[0]) {
                    case "name" -> name = line.substring("name".length()).strip();
                    case "spawn" -> world = new World(new Vec3(
                            Double.parseDouble(words[1]), Double.parseDouble(words[2]), Double.parseDouble(words[3])));
                    case "fill" -> {
                        if (world == null) {
                            throw new IllegalArgumentException("spawn must come before the first fill");
                        }
                        Block block = Block.valueOf(words[1]);
                        fill(world, block, words);
                        hasGoal |= block == Block.GOAL;
                    }
                    default -> throw new IllegalArgumentException("unknown command \"" + words[0] + "\"");
                }
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                throw new IllegalArgumentException("Level line " + lineNumber + ": " + line, e);
            }
        }
        if (name == null || world == null || !hasGoal) {
            throw new IllegalArgumentException("A level needs a name, a spawn and at least one GOAL block");
        }
        return new Level(name, world);
    }

    private static void fill(World world, Block block, String[] words) {
        int[] n = new int[6];
        for (int i = 0; i < 6; i++) {
            n[i] = Integer.parseInt(words[i + 2]);
        }
        for (int x = Math.min(n[0], n[3]); x <= Math.max(n[0], n[3]); x++) {
            for (int y = Math.min(n[1], n[4]); y <= Math.max(n[1], n[4]); y++) {
                for (int z = Math.min(n[2], n[5]); z <= Math.max(n[2], n[5]); z++) {
                    world.setBlock(new BlockPos(x, y, z), block);
                }
            }
        }
    }
}
