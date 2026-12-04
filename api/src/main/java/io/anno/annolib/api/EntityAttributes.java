package io.anno.annolib.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Registers default attributes for one or more entity types.
 *
 * <p>The annotated class must implement {@link EntityAttributesHandler} and
 * have a no-arg constructor. Higher {@link #priority()} values run first; only
 * the first matching handler is applied to an entity type. The target entity
 * type must not already have a default attribute supplier; NeoForge rejects
 * duplicate suppliers.</p>
 *
 * <pre>{@code
 * @EntityAttributes(entities = "testmod:ruby_cow")
 * public final class RubyCowAttributes implements EntityAttributesHandler {
 *     @Override
 *     public AttributeSupplier.Builder create(EntityType<? extends LivingEntity> type) {
 *         return Cow.createAttributes().add(Attributes.MAX_HEALTH, 30.0D);
 *     }
 * }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface EntityAttributes {
    /**
     * Entity type ids to configure. A value without a namespace uses the
     * owning mod's namespace.
     */
    String[] entities();

    /**
     * Higher priority handlers run first.
     */
    int priority() default 0;
}
