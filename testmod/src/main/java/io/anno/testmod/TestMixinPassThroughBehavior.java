package io.anno.testmod;

import io.anno.annolib.mixin.api.ItemUseHandler;
import io.anno.annolib.mixin.api.MixinItemBehavior;
import io.anno.annolib.mixin.api.MixinUseContext;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;

@MixinItemBehavior(items = "minecraft:stick")
public final class TestMixinPassThroughBehavior implements ItemUseHandler {
    public static boolean called;

    @Override
    public InteractionResultHolder<ItemStack> use(MixinUseContext context) {
        called = true;
        return null;
    }
}
