package ac27.core;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Put this on a {@link Check} and 27AC finds and runs it. There is no list to edit. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface CheckInfo {

    /** Short name shown in alerts, such as {@code fly}. */
    String name();

    /** Who wrote the check. */
    String author();

    /** Alerts say so, until the check has proven itself on real servers. */
    boolean experimental() default true;
}
