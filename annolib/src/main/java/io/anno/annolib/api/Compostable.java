package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Adds the annotated item to NeoForge's compostable data map.
 *
 * <pre>{@code
 * @Compostable(chance = 0.65F, villager = true)
 * @Register("ruby_apple")
 * public static final Item RUBY_APPLE = ...;
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface Compostable {
    /**
     * Chance, between 0 and 1, that using the item adds a compost layer.
     */
    float chance();

    /**
     * Whether farmer villagers can compost the item.
     */
    boolean villager() default false;
}
