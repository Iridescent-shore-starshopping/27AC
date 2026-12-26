package ac27.core;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Put this on an {@code int}, {@code double} or {@code boolean} field of a {@link Check} and
 * server owners can change it in {@code config.yml}. The field's initial value is the default.
 * A field named {@code minDrop} becomes {@code min-drop}.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Setting {

    /** What it does, for the comment in {@code config.yml}. */
    String value();

    /** Lowest allowed number. */
    double min() default 0;

    /** Highest allowed number. */
    double max() default 1_000_000;
}
