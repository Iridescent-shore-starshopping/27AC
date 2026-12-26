package ac27.game;

import ac27.cheats.Fly;
import ac27.core.GameSession;
import ac27.core.GameSession.Status;
import ac27.core.Vec3;
import ac27.core.check.Check;
import ac27.core.check.CheckLoader;
import ac27.core.client.Cheat;
import ac27.core.client.PlayerInput;
import ac27.core.level.Level;
import ac27.core.level.LevelLoader;
import ac27.core.physics.PhysicsConstants;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.MathUtils;
import java.util.List;

/** Reads the keyboard and mouse, runs the session at 20 ticks per second and draws it. */
final class Game extends ApplicationAdapter {
    private static final double TICK_SECONDS = 1.0 / PhysicsConstants.TICKS_PER_SECOND;
    private static final double MAX_FRAME_SECONDS = 0.25;
    private static final double MOUSE_SENSITIVITY = 0.0025;
    private static final double MAX_PITCH = Math.toRadians(89);

    private final Cheat fly = new Fly();
    private Level level;
    private GameSession session;
    private List<String> checkIds;
    private WorldRenderer worldRenderer;
    private Hud hud;

    private boolean flyOn;
    private double yaw;
    private double pitch;
    private double unspentSeconds;
    private Vec3 previousPosition;

    @Override
    public void create() {
        level = LevelLoader.load("gap");
        worldRenderer = new WorldRenderer(level.world());
        hud = new Hud();
        Gdx.input.setCursorCatched(true);
        restart();
    }

    private void restart() {
        List<Check> checks = CheckLoader.loadAll();
        checkIds = checks.stream().map(Check::id).toList();
        session = new GameSession(level, checks);
        previousPosition = session.client().motion().position();
        flyOn = false;
        yaw = 0;
        pitch = 0;
        unspentSeconds = 0;
    }

    @Override
    public void render() {
        handleKeys();
        runTicks();

        double blend = session.status() == Status.RUNNING ? unspentSeconds / TICK_SECONDS : 1;
        Vec3 position = session.client().motion().position();
        Vec3 feet = previousPosition.plus(position.minus(previousPosition).times(blend));
        worldRenderer.render(feet, yaw, pitch);
        hud.render(level, session, checkIds, fly.name(), flyOn);
    }

    private void handleKeys() {
        Input in = Gdx.input;
        if (in.isKeyJustPressed(Input.Keys.ESCAPE)) {
            in.setCursorCatched(false);
        } else if (in.justTouched() && !in.isCursorCatched()) {
            in.setCursorCatched(true);
        } else if (in.isCursorCatched()) {
            yaw += in.getDeltaX() * MOUSE_SENSITIVITY;
            pitch = MathUtils.clamp(pitch - in.getDeltaY() * MOUSE_SENSITIVITY, -MAX_PITCH, MAX_PITCH);
        }
        if (in.isKeyJustPressed(Input.Keys.R)) {
            restart();
        }
        if (in.isKeyJustPressed(Input.Keys.F) && session.status() == Status.RUNNING) {
            flyOn = !flyOn;
        }
    }

    private void runTicks() {
        // After a long freeze the game slows down instead of racing to catch up.
        unspentSeconds += Math.min(Gdx.graphics.getDeltaTime(), MAX_FRAME_SECONDS);
        while (unspentSeconds >= TICK_SECONDS) {
            unspentSeconds -= TICK_SECONDS;
            previousPosition = session.client().motion().position();
            session.tick(readInput(), flyOn ? List.of(fly) : List.of());
        }
    }

    private PlayerInput readInput() {
        return new PlayerInput(
                axis(Input.Keys.W, Input.Keys.S),
                axis(Input.Keys.D, Input.Keys.A),
                Gdx.input.isKeyPressed(Input.Keys.SPACE),
                Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT),
                yaw,
                pitch);
    }

    private static int axis(int positiveKey, int negativeKey) {
        return (Gdx.input.isKeyPressed(positiveKey) ? 1 : 0) - (Gdx.input.isKeyPressed(negativeKey) ? 1 : 0);
    }

    @Override
    public void resize(int width, int height) {
        worldRenderer.resize(width, height);
        hud.resize(width, height);
    }

    @Override
    public void dispose() {
        worldRenderer.dispose();
        hud.dispose();
    }
}
