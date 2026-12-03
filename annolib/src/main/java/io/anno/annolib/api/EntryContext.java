package io.anno.annolib.api;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * Metadata and current value for one entry passing through an
 * {@link EntryInterceptor}.
 */
public record EntryContext(
        String modId,
        ResourceLocation id,
        ResourceKey<? extends Registry<?>> registryKey,
        Class<?> declaredType,
        boolean field,
        String source,
        Object value
) {
    public EntryContext withValue(Object newValue) {
        return new EntryContext(modId, id, registryKey, declaredType, field, source, newValue);
    }
}
