package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Registers a static {@code net.minecraft.client.KeyMapping} field when the
 * client starts.
 *
 * <pre>{@code
 * @KeyMapping
 * public static final KeyMapping RUBY_KEY = new KeyMapping(
 *         "key.testmod.ruby", KeyConflictContext.IN_GAME,
 *         InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R,
 *         "key.categories.testmod");
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface KeyMapping {
}
