package io.anno.annolib.mixin.api;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Context for an {@link ItemUseHandler}.
 */
public record MixinUseContext(
        Item item,
        ItemStack stack,
        Level level,
        Player player,
        InteractionHand hand
) {
}
