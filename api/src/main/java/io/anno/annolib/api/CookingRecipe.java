package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Generates a cooking recipe during datagen. The annotation can be placed on a
 * marker class, or on an item field; the result item must be specified with
 * {@link #result()}.
 *
 * <pre>{@code
 * @CookingRecipe(
 *         type = CookingRecipe.Type.SMELTING,
 *         input = "minecraft:raw_iron",
 *         result = "minecraft:iron_ingot",
 *         experience = 0.7F,
 *         cookingTime = 200
 * )
 * public final class IronSmeltingRecipe {
 * }
 * }</pre>
 *
 * <p>Recipe ids are derived from the result, input and type when {@link #id()}
 * is empty.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface CookingRecipe {
    /**
     * Cooking station type.
     */
    Type type() default Type.SMELTING;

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
     * Experience awarded by the recipe, 0.0-1.0.
     */
    float experience() default 0.1F;

    /**
     * Cooking time in ticks. Values below 1 use the type default:
     * smelting 200, blasting 100, smoking 100, campfire 600.
     */
    int cookingTime() default -1;

    /**
     * Optional recipe group.
     */
    String group() default "";

    /**
     * Explicit recipe id. Empty derives an id from result, input and type.
     */
    String id() default "";

    enum Type {
        SMELTING,
        BLASTING,
        SMOKING,
        CAMPFIRE
    }
}
