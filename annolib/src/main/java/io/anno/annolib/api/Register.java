package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a static field or a class as a registry entry.
 *
 * <p>Field form (recommended):</p>
 * <pre>{@code
 * @Register("ruby")
 * public static final Item RUBY = new Item(new Item.Properties());
 * }</pre>
 *
 * <p>Class form:</p>
 * <pre>{@code
 * @Register("ruby_sword")
 * public class RubySword extends SwordItem {
 *     public RubySword() {
 *         super(Tiers.DIAMOND, new Item.Properties());
 *     }
 * }
 * }</pre>
 *
 * <p>The entry is always registered under the mod that owns the annotated class.
 * The namespace can be overridden with {@link #namespace()}.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface Register {
    /**
     * Registry path (the part after {@code namespace:}).
     * When empty, a snake_case name is derived from the field or class name.
     */
    String value() default "";

    /**
     * Namespace override. Defaults to the mod id that owns the annotated class.
     */
    String namespace() default "";

    /**
     * Explicit registry id, for example {@code "minecraft:item"} or {@code "mymod:custom"}.
     * When empty, the registry is inferred from the field type or the class hierarchy.
     */
    String registry() default "";

    /**
     * Explicit registry value type, for example {@code Item.class}.
     * When left as {@code Object.class}, the type is inferred.
     */
    Class<?> type() default Object.class;

    /**
     * Creative tab id to add this entry to. A value without a namespace uses the
     * entry's namespace, for example {@code "main"} or {@code "testmod:main"}.
     * Vanilla tabs can be used with {@code "minecraft:building_blocks"}.
     */
    String tab() default "";

    /**
     * For blocks: automatically register a {@code BlockItem} with the same id.
     * Set to {@code false} when you register the block item yourself.
     */
    boolean blockItem() default true;

    /**
     * Optional factory used to create the final registered value.
     *
     * <p>When set, the annotated field must be empty. Factory entries are
     * field-based; class entries are not supported. This is the safe way to
     * register a wrapper item/block, because only one registry object is ever
     * constructed.</p>
     */
    Class<? extends EntryFactory> factory() default EntryFactory.class;
}
