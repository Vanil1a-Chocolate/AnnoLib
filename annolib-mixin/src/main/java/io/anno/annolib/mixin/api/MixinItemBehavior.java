package io.anno.annolib.mixin.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class as a behavior interceptor for matching items.
 *
 * <p>The class must implement {@link ItemUseHandler},
 * {@link ItemUseOnHandler}, or both, and have a no-arg constructor.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MixinItemBehavior {
    /**
     * Item namespaces to match. Empty matches every item.
     */
    String[] mods() default {};

    /**
     * Item ids to match. A trailing {@code *} is a prefix wildcard.
     * Empty matches every item.
     */
    String[] items() default {};

    /**
     * Item tags to match, with or without a leading {@code #}.
     * Empty matches every item.
     */
    String[] tags() default {};

    /**
     * Higher priority handlers run first.
     */
    int priority() default 0;
}
