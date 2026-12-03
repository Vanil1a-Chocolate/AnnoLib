package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Adds an annotated registry entry, or explicit target ids, to one or more
 * item/block tags during datagen.
 *
 * <p>A tag value without a namespace uses the entry's namespace. Common tags
 * use the {@code c} namespace, for example {@code c:gems/ruby}.</p>
 *
 * <pre>{@code
 * @Tag("c:gems/ruby")
 * @Register("ruby")
 * public static final Item RUBY = ...;
 *
 * @Tag(value = "c:gems", targets = {"minecraft:diamond", "othermod:ruby"})
 * public final class GemTags {
 * }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface Tag {
    /**
     * Tag ids. A value without a colon uses the entry's namespace.
     */
    String[] value();

    /**
     * Tag kinds to generate. Defaults to item tags.
     */
    TagType[] type() default {TagType.ITEM};

    /**
     * Explicit item/block ids to add to the tag. When non-empty, this can be
     * used on a marker class without {@code @Register}; target ids without a
     * namespace use the owning mod's namespace.
     */
    String[] targets() default {};
}
