package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Model generation options for an item or block entry.
 *
 * <p>Items without an explicit {@link #texture()} use
 * {@code <namespace>:item/<id>}. Blocks use {@code <namespace>:block/<id>}.
 * If the texture does not exist, the model is skipped with a warning instead
 * of failing datagen.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface Model {
    /** Whether to generate a model/blockstate. Defaults to {@code true}. */
    boolean generate() default true;

    /** For items: use the {@code item/handheld} parent instead of {@code item/generated}. */
    boolean handheld() default false;

    /** Block model shape. Items ignore this value. */
    ModelType type() default ModelType.CUBE_ALL;

    /**
     * Custom texture path, without the {@code textures/} prefix and without
     * the {@code .png} extension. A value without a namespace uses the entry's namespace.
     */
    String texture() default "";
}
