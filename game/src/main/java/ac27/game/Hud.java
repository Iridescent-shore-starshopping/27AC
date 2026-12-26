package ac27.game;

import ac27.core.GameSession;
import ac27.core.level.Level;
import ac27.core.physics.PhysicsConstants;
import ac27.core.server.Flag;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import java.util.List;
import java.util.Locale;

/** Everything drawn on top of the world. Large text, because it has to be readable in a phone video. */
final class Hud {
    private static final Color RED = new Color(0xd63a3aff);
    private static final Color GREEN = new Color(0x2fae5aff);
    private static final Color PANEL = new Color(0, 0, 0, 0.55f);
    private static final float MARGIN = 20;
    private static final float LINE = 36;

    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final BitmapFont font = new BitmapFont();
    private final GlyphLayout layout = new GlyphLayout();
    private int width = 1;
    private int height = 1;

    Hud() {
        font.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
    }

    void render(Level level, GameSession session, List<String> checkIds, String cheat, boolean cheatOn) {
        double climbed = session.client().motion().position().y() - level.world().spawn().y();

        box(width / 2f - 2, height / 2f - 2, 4, 4, Color.WHITE);
        text(level.name(), MARGIN, height - MARGIN, 2, Color.WHITE);
        text(String.format(Locale.ROOT, "Height %.1f   Time %.1f s", climbed,
                session.ticks() / (double) PhysicsConstants.TICKS_PER_SECOND), MARGIN, height - MARGIN - LINE, 1.5f, Color.WHITE);
        text("WASD move   Space jump / fly up   Shift fly down   F fly cheat   R restart   Esc free mouse",
                MARGIN, MARGIN + 15, 1, Color.WHITE);

        String cheatText = cheat + " cheat " + (cheatOn ? "ON" : "OFF");
        box(MARGIN, height - MARGIN - 3 * LINE - 10, measure(cheatText, 2) + 24, 42, cheatOn ? RED : PANEL);
        text(cheatText, MARGIN + 12, height - MARGIN - 2 * LINE - 11, 2, Color.WHITE);

        drawChecks(session, checkIds);
        switch (session.status()) {
            case RUNNING -> { }
            case FLAGGED -> {
                Flag flag = session.flags().getFirst();
                banner("FLAGGED", flag.checkId() + ": " + flag.verdict().reason(), RED);
            }
            case FELL -> banner("YOU FELL", "Legit jumps can't cross this. Try the fly cheat.", PANEL);
            case WON -> banner("YOU MADE IT", "The anticheat saw nothing. Think you can patch it? Send a PR.", GREEN);
        }
    }

    private void drawChecks(GameSession session, List<String> checkIds) {
        float y = height - MARGIN;
        right("Anticheat checks", y, 1.5f, Color.WHITE);
        for (String id : checkIds) {
            y -= 26;
            boolean flagged = session.flags().stream().anyMatch(flag -> flag.checkId().equals(id));
            right(id, y, 1.2f, flagged ? RED : Color.WHITE);
        }
    }

    private void banner(String title, String detail, Color color) {
        float middle = height * 0.66f;
        box(0, middle - 75, width, 150, color);
        centered(title, middle + 58, 3.5f);
        centered(detail, middle, 1.6f);
        centered("Press R to try again", middle - 38, 1.3f);
    }

    private void centered(String text, float y, float scale) {
        text(text, (width - measure(text, scale)) / 2, y, scale, Color.WHITE);
    }

    private void right(String text, float y, float scale, Color color) {
        text(text, width - MARGIN - measure(text, scale), y, scale, color);
    }

    private float measure(String text, float scale) {
        font.getData().setScale(scale);
        layout.setText(font, text);
        return layout.width;
    }

    private void text(String text, float x, float y, float scale, Color color) {
        font.getData().setScale(scale);
        batch.begin();
        // A dark copy underneath keeps the text readable against the sky.
        font.setColor(0, 0, 0, 0.7f);
        font.draw(batch, text, x + 1.5f, y - 1.5f);
        font.setColor(color);
        font.draw(batch, text, x, y);
        batch.end();
    }

    private void box(float x, float y, float w, float h, Color color) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(color);
        shapes.rect(x, y, w, h);
        shapes.end();
    }

    void resize(int width, int height) {
        this.width = width;
        this.height = height;
        batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
        shapes.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
        shapes.updateMatrices();
    }

    void dispose() {
        batch.dispose();
        shapes.dispose();
        font.dispose();
    }
}
