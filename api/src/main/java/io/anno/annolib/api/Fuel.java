package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Adds the annotated item to NeoForge's furnace fuel data map.
 *
 * <pre>{@code
 * @Fuel(burnTime = 1600)
 * @Register("ruby")
 * public static final Item RUBY = ...;
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface Fuel {
    /**
     * Burn time in ticks. One item smelted every 200 ticks.
     */
    int burnTime();
}
