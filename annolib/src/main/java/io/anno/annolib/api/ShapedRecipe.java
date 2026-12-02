package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Generates a shaped crafting recipe for the annotated entry.
 *
 * <pre>{@code
 * @ShapedRecipe(
 *     pattern = {"###", "###", "###"},
 *     key = {"#=testmod:ruby"}
 * )
 * @Register("ruby_block")
 * public static final Block RUBY_BLOCK = ...;
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface ShapedRecipe {
    /**
     * Recipe pattern rows. Up to three rows of up to three characters.
     * A space means an empty slot.
     */
    String[] pattern();

    /**
     * Key definitions in {@code symbol=ingredient} form. Ingredient may be an
     * item id or a tag prefixed with {@code #}.
     */
    String[] key();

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
