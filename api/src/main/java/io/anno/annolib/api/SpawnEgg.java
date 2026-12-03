package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Registers a spawn egg item for an annotated {@code EntityType} entry.
 *
 * <pre>{@code
 * @SpawnEgg(background = 0x8B0000, highlight = 0xFF5555, tab = "mymod:main")
 * @Register("ruby_cow")
 * public static final EntityType<Cow> RUBY_COW = ...;
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface SpawnEgg {
    /**
     * Spawn egg item path. Empty means {@code <entity path>_spawn_egg}.
     */
    String value() default "";

    /**
     * Spawn egg background color as 0xRRGGBB.
     */
    int background() default 0xFFFFFF;

    /**
     * Spawn egg highlight color as 0xRRGGBB.
     */
    int highlight() default 0xFFFFFF;

    /**
     * Optional creative tab id for the spawn egg.
     */
    String tab() default "";
}
