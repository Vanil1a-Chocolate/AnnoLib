package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Modifies default data components of matching items, including vanilla and
 * other mods' items.
 *
 * <p>The annotated class must implement {@link ItemComponentsHandler} and have
 * a no-arg constructor.</p>
 *
 * <pre>{@code
 * @ItemComponents(items = "minecraft:apple")
 * public final class AppleComponents implements ItemComponentsHandler {
 *     @Override
 *     public void modify(Item item, DataComponentPatch.Builder builder) {
 *         builder.set(DataComponents.MAX_STACK_SIZE, 16);
 *     }
 * }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ItemComponents {
    /**
     * Item namespaces to match. Empty matches every item.
     */
    String[] mods() default {};

    /**
     * Item ids to match. A trailing {@code *} acts as a prefix wildcard.
     * Empty matches every item.
     */
    String[] items() default {};
}
