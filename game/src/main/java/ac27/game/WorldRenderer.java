package ac27.game;

import ac27.core.Vec3;
import ac27.core.physics.PhysicsConstants;
import ac27.core.world.Block;
import ac27.core.world.BlockPos;
import ac27.core.world.World;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Draws the map as plain coloured cubes, seen through the player's eyes. */
final class WorldRenderer {
    private static final Color SKY = new Color(0.53f, 0.72f, 0.88f, 1);

    private final PerspectiveCamera camera = new PerspectiveCamera(75, 1, 1);
    private final ModelBatch batch = new ModelBatch();
    private final Environment light = new Environment();
    private final Map<Color, Model> cubes = new HashMap<>();
    private final List<ModelInstance> blocks = new ArrayList<>();

    WorldRenderer(World world) {
        camera.near = 0.05f;
        camera.far = 200;
        light.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.55f, 0.55f, 0.6f, 1));
        light.add(new DirectionalLight().set(0.6f, 0.6f, 0.55f, -0.5f, -1, -0.3f));
        world.blocks().forEach(this::addBlock);
    }

    private void addBlock(BlockPos pos, Block block) {
        Model cube = cubes.computeIfAbsent(color(pos, block), WorldRenderer::cube);
        blocks.add(new ModelInstance(cube, pos.x() + 0.5f, pos.y() + 0.5f, pos.z() + 0.5f));
    }

    /** Neighbouring blocks alternate between two shades so that single blocks are easy to count. */
    private static Color color(BlockPos pos, Block block) {
        boolean dark = Math.floorMod(pos.x() + pos.y() + pos.z(), 2) == 0;
        return switch (block) {
            case GOAL -> new Color(dark ? 0x2fae5aff : 0x3cc96bff);
            case STONE, AIR -> new Color(dark ? 0x7d8594ff : 0x8e96a5ff);
        };
    }

    private static Model cube(Color color) {
        return new ModelBuilder().createBox(1, 1, 1,
                new Material(ColorAttribute.createDiffuse(color)), Usage.Position | Usage.Normal);
    }

    void render(Vec3 feet, double yaw, double pitch) {
        camera.position.set((float) feet.x(), (float) (feet.y() + PhysicsConstants.EYE_HEIGHT), (float) feet.z());
        camera.direction.set(
                (float) (Math.sin(yaw) * Math.cos(pitch)),
                (float) Math.sin(pitch),
                (float) (-Math.cos(yaw) * Math.cos(pitch)));
        camera.up.set(0, 1, 0);
        camera.update();

        Gdx.gl.glClearColor(SKY.r, SKY.g, SKY.b, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        batch.begin(camera);
        batch.render(blocks, light);
        batch.end();
    }

    void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
    }

    void dispose() {
        batch.dispose();
        cubes.values().forEach(Model::dispose);
    }
}
