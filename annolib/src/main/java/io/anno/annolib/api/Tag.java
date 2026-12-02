package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Adds an annotated registry entry to one or more item/block tags during
 * datagen.
 *
 * <p>A tag value without a namespace uses the entry's namespace. Common tags
 * use the {@code c} namespace, for example {@code c:gems/ruby}.</p>
 *
 * <pre>{@code
 * @Tag("c:gems/ruby")
 * @Register("ruby")
 * public static final Item RUBY = ...;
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
}
