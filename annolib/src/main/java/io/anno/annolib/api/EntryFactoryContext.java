package io.anno.annolib.api;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * Metadata available when a {@link Register#factory()} creates an entry.
 *
 * <p>No value is provided because the factory is responsible for constructing
 * it. Only one instance should be created; discarding a constructed
 * {@code Item} or {@code Block} can leave an unregistered intrusive holder.</p>
 */
public record EntryFactoryContext(
        String modId,
        ResourceLocation id,
        ResourceKey<? extends Registry<?>> registryKey,
        Class<?> declaredType,
        boolean field,
        String source
) {
}
