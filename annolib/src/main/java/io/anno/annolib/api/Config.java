package io.anno.annolib.api;

import net.neoforged.fml.config.ModConfig;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Registers a static {@link net.neoforged.neoforge.common.ModConfigSpec} field
 * with the owning mod's config container.
 *
 * <pre>{@code
 * public final class TestConfig {
 *     @Config(type = ModConfig.Type.COMMON)
 *     public static final ModConfigSpec SPEC = new ModConfigSpec.Builder()
 *             .define("ruby_enabled", true)
 *             .build();
 * }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Config {
    /**
     * Config type: {@code COMMON}, {@code CLIENT} or {@code SERVER}.
     */
    ModConfig.Type type() default ModConfig.Type.COMMON;

    /**
     * Optional config file name. Empty uses NeoForge's default name.
     */
    String fileName() default "";
}
