package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Generates a stonecutting recipe during datagen. The annotation can be placed
 * on a marker class, or on an item field; the result item must be specified
 * with {@link #result()}.
 *
 * <pre>{@code
 * @StonecuttingRecipe(
 *         input = "testmod:ruby_block",
 *         result = "testmod:ruby_slab",
 *         count = 2
 * )
 * public final class RubySlabStonecuttingRecipe {
 * }
 * }</pre>
 *
 * <p>Recipe ids are derived from the result and input when {@link #id()} is
 * empty.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface StonecuttingRecipe {
    /**
     * Input item id, or a tag prefixed with {@code #}. A value without a
     * namespace uses the owning mod's namespace.
     */
    String input();

    /**
     * Result item id. A value without a namespace uses the owning mod's
     * namespace.
     */
    String result();

    /**
     * Result count, 1-99.
     */
    int count() default 1;

    /**
     * Optional recipe group.
     */
    String group() default "";

    /**
     * Explicit recipe id. Empty derives an id from result and input.
     */
    String id() default "";
}
