package ac27.game;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        new Lwjgl3Application(new Game(), windowSettings());
    }

    static Lwjgl3ApplicationConfiguration windowSettings() {
        var config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("27AC");
        config.setWindowedMode(1280, 720);
        config.useVsync(true);
        config.setForegroundFPS(120);
        config.setBackBufferConfig(8, 8, 8, 8, 24, 0, 4);
        return config;
    }
}
