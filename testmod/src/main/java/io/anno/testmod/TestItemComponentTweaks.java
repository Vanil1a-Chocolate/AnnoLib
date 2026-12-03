package io.anno.testmod;

import io.anno.annolib.api.ItemComponents;
import io.anno.annolib.api.ItemComponentsHandler;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;

@ItemComponents(items = "minecraft:apple")
public final class TestItemComponentTweaks implements ItemComponentsHandler {
    @Override
    public void modify(Item item, DataComponentPatch.Builder builder) {
        builder.set(DataComponents.MAX_STACK_SIZE, 16);
    }
}
