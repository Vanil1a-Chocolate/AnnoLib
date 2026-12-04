package io.anno.testmod;

import io.anno.annolib.api.EntityAttributes;
import io.anno.annolib.api.EntityAttributesHandler;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;

@EntityAttributes(entities = "testmod:ruby_cow")
public final class TestRubyCowAttributes implements EntityAttributesHandler {
    @Override
    public AttributeSupplier.Builder create(EntityType<? extends LivingEntity> entityType) {
        return Cow.createAttributes().add(Attributes.MAX_HEALTH, 30.0D);
    }
}
