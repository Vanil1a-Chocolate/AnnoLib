package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Generates a Minecraft animated texture for an annotated item or block entry.
 *
 * <p>Minecraft does not load separate frame files at runtime. An animated
 * texture is a single vertical PNG strip plus a {@code .png.mcmeta} file. This
 * annotation can either compose the strip from separate frames, copy an
 * existing strip, or only write the metadata for an existing strip:</p>
 *
 * <pre>{@code
 * // Compose from frames
 * @Register("ruby")
 * @Model
 * @AnimatedTexture(
 *         frames = {
 *                 "animations/ruby/0.png",
 *                 "animations/ruby/1.png",
 *                 "animations/ruby/2.png"
 *         },
 *         frametime = 2
 * )
 * public static final Item RUBY = ...;
 *
 * // Copy a pre-composed strip and write .mcmeta
 * @AnimatedTexture(strip = "textures/item/ruby_strip.png", frametime = 2)
 *
 * // Only write .mcmeta next to an existing texture
 * @AnimatedTexture(frametime = 2)
 * }</pre>
 *
 * <p>Frame paths are relative to {@code src/main/resources} (or
 * {@code src/main/animations}). All frames must be square and have the same
 * size. Generated output is written to
 * {@code assets/<namespace>/textures/<target>.png} and
 * {@code .png.mcmeta}.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface AnimatedTexture {
    /**
     * Frame PNG paths, in playback order. Empty means no composition; use
     * {@link #strip()} or an existing target texture instead.
     */
    String[] frames() default {};

    /**
     * Optional pre-composed vertical strip PNG path. Mutually exclusive with
     * {@link #frames()}.
     */
    String strip() default "";

    /**
     * Target texture path, for example {@code item/ruby}. Empty uses
     * {@code item/<id>} or {@code block/<id>} based on the annotated entry.
     */
    String target() default "";

    /**
     * Ticks per frame. 20 ticks = 1 second.
     */
    int frametime() default 2;

    /**
     * Whether Minecraft should interpolate between frames.
     */
    boolean interpolate() default false;
}
