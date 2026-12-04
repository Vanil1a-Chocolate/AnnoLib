package io.anno.annolib.mixin.api;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import org.jetbrains.annotations.Nullable;

/**
 * Intercepts {@code Item.useOn} for matching items.
 *
 * <p>Return {@code null} to continue vanilla/mod behavior. Returning a result
 * cancels the original method and uses the returned result.</p>
 */
@FunctionalInterface
public interface ItemUseOnHandler {
    @Nullable
    InteractionResult useOn(UseOnContext context);
}
