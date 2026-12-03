package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class as an interceptor for entries registered by AnnoLib.
 *
 * <p>The class must implement {@link EntryInterceptor} and have a no-arg
 * constructor. Interceptors only see entries declared with {@code @Register};
 * they cannot affect vanilla or third-party entries registered outside
 * AnnoLib.</p>
 *
 * <pre>{@code
 * @Intercept(mods = "mymod", ids = "mymod:ruby_sword")
 * public final class RubySwordInterceptor implements EntryInterceptor {
 *     @Override
 *     public void beforeRegister(EntryContext context) {
 *         // mutate context.value() in place
 *     }
 * }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Intercept {
    /**
     * Owner mod ids or namespaces to match. Empty matches every mod.
     */
    String[] mods() default {};

    /**
     * Entry ids to match. A trailing {@code *} acts as a prefix wildcard.
     * Empty matches every entry.
     */
    String[] ids() default {};

    /**
     * Registry ids to match, for example {@code minecraft:item} or {@code item}.
     * Empty matches every registry.
     */
    String[] registries() default {};

    /**
     * Higher priority interceptors run first in {@code beforeRegister}.
     * {@code afterRegister} runs in the reverse order.
     */
    int priority() default 0;
}
