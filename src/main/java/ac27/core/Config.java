package ac27.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * What the server owner chose in {@code config.yml}.
 *
 * @param checks the checks that are turned on, with their settings
 */
record Config(int alertIntervalTicks, List<CheckType> checks) {

    private static final String ALERT_INTERVAL = "alert-interval-seconds";
    private static final int DEFAULT_ALERT_SECONDS = 3;

    /**
     * Reads the file and adds whatever is missing, so new checks show up by themselves. A wrong
     * value is reported and replaced by its default, but the file keeps it.
     */
    static Config load(Path file, List<CheckType> available, Consumer<String> warn) throws IOException {
        var yaml = new YamlConfiguration();
        boolean readable = true;
        if (Files.exists(file)) {
            try {
                yaml.loadFromString(Files.readString(file));
            } catch (InvalidConfigurationException e) {
                // Saving now would erase the owner's settings because of one typo.
                readable = false;
                warn.accept("config.yml has a mistake, so 27AC uses the defaults: " + e.getMessage());
            }
        }

        boolean changed = false;
        if (!yaml.isSet(ALERT_INTERVAL)) {
            yaml.set(ALERT_INTERVAL, DEFAULT_ALERT_SECONDS);
            yaml.setComments(ALERT_INTERVAL, List.of("Shortest time between two alerts for the same player and check."));
            changed = true;
        }
        var enabled = new ArrayList<CheckType>();
        for (CheckType check : available) {
            changed |= addMissing(yaml, check);
            if (isEnabled(yaml, check, warn)) {
                enabled.add(configure(yaml, check, warn));
            }
        }
        if (readable && changed) {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, yaml.saveToString());
        }
        return new Config(alertIntervalTicks(yaml, warn), List.copyOf(enabled));
    }

    private static boolean addMissing(YamlConfiguration yaml, CheckType check) {
        boolean changed = false;
        String enabled = path(check, "enabled");
        if (!yaml.isSet(enabled)) {
            yaml.set(enabled, true);
            changed = true;
        }
        Check defaults = check.create();
        for (var entry : CheckSettings.fields(check.type()).entrySet()) {
            String path = path(check, entry.getKey());
            if (!yaml.isSet(path)) {
                yaml.set(path, CheckSettings.get(entry.getValue(), defaults));
                yaml.setComments(path, List.of(entry.getValue().getAnnotation(Setting.class).value()));
                changed = true;
            }
        }
        return changed;
    }

    private static boolean isEnabled(YamlConfiguration yaml, CheckType check, Consumer<String> warn) {
        String path = path(check, "enabled");
        if (yaml.get(path) instanceof Boolean enabled) {
            return enabled;
        }
        warn.accept(path + " in config.yml must be true or false. Using true.");
        return true;
    }

    private static CheckType configure(YamlConfiguration yaml, CheckType check, Consumer<String> warn) {
        var values = new HashMap<String, Object>();
        CheckSettings.fields(check.type()).forEach((key, field) -> {
            String path = path(check, key);
            try {
                values.put(key, CheckSettings.convert(field, yaml.get(path)));
            } catch (IllegalArgumentException e) {
                warn.accept(path + " in config.yml " + e.getMessage() + ". Using the default.");
            }
        });
        return check.withSettings(values);
    }

    private static int alertIntervalTicks(YamlConfiguration yaml, Consumer<String> warn) {
        if (yaml.get(ALERT_INTERVAL) instanceof Number number
                && number.doubleValue() >= 0 && number.doubleValue() <= 3600) {
            return (int) Math.round(number.doubleValue() * 20);
        }
        warn.accept(ALERT_INTERVAL + " in config.yml must be between 0 and 3600. Using the default.");
        return DEFAULT_ALERT_SECONDS * 20;
    }

    private static String path(CheckType check, String key) {
        return "checks." + check.name() + "." + key;
    }
}
