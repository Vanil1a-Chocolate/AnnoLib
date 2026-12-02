package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Makes the annotated block flammable.
 *
 * <p>NeoForge 1.21.1 has no flammable data map, so AnnoLib applies the values
 * to {@code FireBlock} after registration. This affects fire spread and how
 * quickly the block is consumed by fire.</p>
 *
 * <pre>{@code
 * @Flammable(encouragement = 5, flammability = 20)
 * @Register("ruby_fence")
 * public static final Block RUBY_FENCE = ...;
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface Flammable {
    /**
     * How quickly fire spreads to this block. Vanilla planks use 5.
     */
    int encouragement() default 5;

    /**
     * How likely this block is to be consumed by fire. Vanilla planks use 20.
     */
    int flammability() default 20;
}
