package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares arbitrary translation keys for datagen, without requiring a
 * {@code @Register} entry.
 *
 * <p>The annotation can declare one key directly, or multiple keys with
 * {@link #entries()}:</p>
 *
 * <pre>{@code
 * @Lang(key = "tooltip.testmod.mana", en = "Mana", zhCn = "魔力")
 * public final class WeaponLang {
 * }
 *
 * @Lang(entries = {
 *         @Lang.Entry(key = "tooltip.testmod.mana", en = "Mana", zhCn = "魔力"),
 *         @Lang.Entry(key = "tooltip.testmod.attack", en = "Attack", zhCn = "攻击")
 * })
 * public final class WeaponLang {
 * }
 * }</pre>
 *
 * <p>Additional locales use {@code locale=text} entries in {@link #other()}.
 * A key without an {@code en} value falls back to a humanized form of its last
 * segment.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface Lang {
    /**
     * A single translation key. Leave empty when using {@link #entries()}.
     */
    String key() default "";

    /**
     * English text for {@link #key()}. Defaults to a humanized key.
     */
    String en() default "";

    /**
     * Simplified Chinese text for {@link #key()}.
     */
    String zhCn() default "";

    /**
     * Additional locales for {@link #key()} in {@code locale=text} form.
     */
    String[] other() default {};

    /**
     * Multiple translation entries. The direct {@link #key()} form and this
     * array can be used together.
     */
    Entry[] entries() default {};

    /**
     * One translation key and its text.
     */
    @Retention(RetentionPolicy.RUNTIME)
    @Target({})
    @interface Entry {
        String key();

        String en() default "";

        String zhCn() default "";

        String[] other() default {};
    }
}
