package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Copies a static PNG texture into the generated resources for an annotated
 * item or block entry.
 *
 * <pre>{@code
 * @Register("ruby")
 * @Model
 * @Texture(source = "assets/testmod/textures/item/ruby_source.png")
 * public static final Item RUBY = ...;
 * }</pre>
 *
 * <p>{@link #source()} is relative to {@code src/main/resources}; if the file
 * is not found there, {@code src/main/animations} is also tried. Empty
 * {@link #target()} uses {@code item/<id>} for items and {@code block/<id>}
 * for blocks.</p>
 *
 * <p>Generated output is written to
 * {@code assets/<namespace>/textures/<target>.png}. If {@code @Model} has no
 * explicit texture, it uses the same target.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface Texture {
    /**
     * Source PNG path relative to {@code src/main/resources} (or
     * {@code src/main/animations}).
     */
    String source();

    /**
     * Target texture path, for example {@code item/ruby} or
     * {@code textures/item/ruby.png}. Empty uses {@code item/<id>} or
     * {@code block/<id>} based on the annotated entry.
     */
    String target() default "";
}
