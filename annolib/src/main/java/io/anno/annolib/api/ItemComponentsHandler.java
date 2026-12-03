package io.anno.annolib.api;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.Item;

/**
 * Callback used by {@link ItemComponents} to patch an item's default data
 * components during NeoForge's default-component event.
 */
@FunctionalInterface
public interface ItemComponentsHandler {
    void modify(Item item, DataComponentPatch.Builder builder);
}
