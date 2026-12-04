package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Adds an annotation-driven tooltip handler for matching items.
 *
 * <p>The annotated class must implement {@link ItemTooltipHandler} and have a
 * no-arg constructor. The handler runs on the client when item tooltips are
 * gathered.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ItemTooltip {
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
