package io.anno.annolib.api;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

/**
 * Callback used by {@link EntityAttributes} to build an entity type's default
 * attributes.
 *
 * <p>Returning {@code null} skips the handler. Throwing an exception is logged
 * and does not prevent other handlers from running.</p>
 */
@FunctionalInterface
public interface EntityAttributesHandler {
    AttributeSupplier.Builder create(EntityType<? extends LivingEntity> entityType);
}
