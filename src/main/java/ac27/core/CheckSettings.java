package ac27.core;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Reads and changes the {@link Setting} fields of checks. */
final class CheckSettings {

    private CheckSettings() {
    }

    /** All settings of a check class by config name. */
    static Map<String, Field> fields(Class<? extends Check> type) {
        var fields = new LinkedHashMap<String, Field>();
        for (Field field : type.getDeclaredFields()) {
            if (!field.isAnnotationPresent(Setting.class)) {
                continue;
            }
            Class<?> kind = field.getType();
            boolean supported = kind == int.class || kind == double.class || kind == boolean.class;
            if (!supported || Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) {
                throw new IllegalArgumentException(type.getName() + "." + field.getName()
                        + ": a @Setting must be an int, double or boolean that isn't static or final");
            }
            field.setAccessible(true);
            fields.put(configName(field.getName()), field);
        }
        return fields;
    }

    static Object get(Field field, Check check) {
        try {
            return field.get(check);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    static void set(Field field, Check check, Object value) {
        try {
            field.set(check, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Turns a value from the config file into the field's type.
     *
     * @throws IllegalArgumentException with a readable reason if the value doesn't fit
     */
    static Object convert(Field field, Object value) {
        if (field.getType() == boolean.class) {
            if (value instanceof Boolean) {
                return value;
            }
            throw new IllegalArgumentException("must be true or false");
        }
        var setting = field.getAnnotation(Setting.class);
        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException("must be a number");
        }
        double amount = number.doubleValue();
        if (!(amount >= setting.min() && amount <= setting.max())) {
            throw new IllegalArgumentException("must be between " + setting.min() + " and " + setting.max());
        }
        if (field.getType() == double.class) {
            return amount;
        }
        if (amount != Math.rint(amount)) {
            throw new IllegalArgumentException("must be a whole number");
        }
        return (int) amount;
    }

    private static String configName(String fieldName) {
        return fieldName.replaceAll("([A-Z])", "-$1").toLowerCase(Locale.ROOT);
    }
}
