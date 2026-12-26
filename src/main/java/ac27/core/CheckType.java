package ac27.core;

import java.lang.reflect.Constructor;

/** A discovered check, which can make one instance per player. */
public record CheckType(String name, String author, Constructor<? extends Check> constructor) {

    public static CheckType of(Class<?> type) {
        var info = type.getAnnotation(CheckInfo.class);
        if (info == null || !Check.class.isAssignableFrom(type)) {
            throw new IllegalArgumentException(type.getName() + " must implement Check and have @CheckInfo");
        }
        try {
            return new CheckType(info.name(), info.author(), type.asSubclass(Check.class).getConstructor());
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException(
                    type.getName() + " must be public and have a public constructor without parameters", e);
        }
    }

    Check create() {
        try {
            return constructor.newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not create check " + name, e);
        }
    }
}
