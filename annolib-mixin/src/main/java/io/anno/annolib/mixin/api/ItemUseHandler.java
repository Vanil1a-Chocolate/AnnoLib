package io.anno.annolib.mixin.api;

import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Intercepts {@code Item.use} for matching items.
 *
 * <p>Return {@code null} to continue vanilla/mod behavior. Returning a result
 * cancels the original method and uses the returned result.</p>
 */
@FunctionalInterface
public interface ItemUseHandler {
    @Nullable
    InteractionResultHolder<ItemStack> use(MixinUseContext context);
}
