package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Generates a shapeless crafting recipe for the annotated entry.
 *
 * <pre>{@code
 * @ShapelessRecipe(ingredients = "testmod:ruby_block", count = 9)
 * @Register("ruby")
 * public static final Item RUBY = ...;
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface ShapelessRecipe {
    /**
     * Ingredients. Each value is an item id or a tag prefixed with {@code #}.
     * Repeat a value to require multiple items.
     */
    String[] ingredients();

    /**
     * Result item id. Empty means the annotated entry's id.
     */
    String result() default "";

    /**
     * Result count.
     */
    int count() default 1;

    /**
     * Recipe id. Empty means the result path.
     */
    String id() default "";
}
