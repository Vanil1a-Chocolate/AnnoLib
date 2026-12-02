package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Translation metadata for a registry entry or a creative tab.
 *
 * <p>English is generated automatically from the registry id when {@link #en()}
 * is empty. Chinese is only generated when {@link #zhCn()} is set. Other locales
 * can be supplied with {@link #value()} using {@code "locale=text"} entries:</p>
 *
 * <pre>{@code
 * @Translation(en = "Ruby", zhCn = "红宝石", value = {"ja_jp=ルビー"})
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface Translation {
    /** English text. Defaults to a humanized registry id. */
    String en() default "";

    /** Simplified Chinese text. */
    String zhCn() default "";

    /**
     * Additional locales in {@code locale=text} form (or {@code locale:text}).
     * Locale names use the Minecraft form, for example {@code ja_jp}.
     */
    String[] value() default {};
}
