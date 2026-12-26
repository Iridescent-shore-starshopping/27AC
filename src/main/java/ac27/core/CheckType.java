package ac27.core;

import java.lang.reflect.Constructor;
import java.util.Map;

/**
 * A discovered check, which can make one instance per player.
 *
 * @param settings values that differ from the defaults in the code, by config name
 */
public record CheckType(
        String name,
        String author,
        boolean experimental,
        Constructor<? extends Check> constructor,
        Map<String, Object> settings) {

    public CheckType {
        settings = Map.copyOf(settings);
    }

    public static CheckType of(Class<?> type) {
        var info = type.getAnnotation(CheckInfo.class);
        if (info == null || !Check.class.isAssignableFrom(type)) {
            throw new IllegalArgumentException(type.getName() + " must implement Check and have @CheckInfo");
        }
        try {
            return new CheckType(info.name(), info.author(), info.experimental(),
                    type.asSubclass(Check.class).getConstructor(), Map.of());
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException(
                    type.getName() + " must be public and have a public constructor without parameters", e);
        }
    }

    /** The same check with other settings. */
    public CheckType withSettings(Map<String, Object> newSettings) {
        return new CheckType(name, author, experimental, constructor, newSettings);
    }

    Class<? extends Check> type() {
        return constructor.getDeclaringClass();
    }

    Check create() {
        Check check;
        try {
            check = constructor.newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not create check " + name, e);
        }
        if (!settings.isEmpty()) {
            var fields = CheckSettings.fields(type());
            settings.forEach((key, value) -> {
                var field = fields.get(key);
                if (field == null) {
                    throw new IllegalArgumentException("Check " + name + " has no setting " + key);
                }
                CheckSettings.set(field, check, CheckSettings.convert(field, value));
            });
        }
        return check;
    }
}
