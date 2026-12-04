package io.anno.testmod;

import com.mojang.logging.LogUtils;
import io.anno.annolib.mixin.api.ItemUseHandler;
import io.anno.annolib.mixin.api.ItemUseOnHandler;
import io.anno.annolib.mixin.api.MixinItemBehavior;
import io.anno.annolib.mixin.api.MixinUseContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.slf4j.Logger;

@MixinItemBehavior(items = "minecraft:diamond_sword")
public final class TestMixinItemBehavior implements ItemUseHandler, ItemUseOnHandler {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static boolean useCalled;
    public static boolean useOnCalled;

    @Override
    public InteractionResultHolder<ItemStack> use(MixinUseContext context) {
        useCalled = true;
        LOGGER.info("[testmod] mixin intercepted Item.use for {}", context.stack().getItem());
        return InteractionResultHolder.success(context.stack());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        useOnCalled = true;
        LOGGER.info("[testmod] mixin intercepted Item.useOn for {}", context.getItemInHand().getItem());
        return InteractionResult.SUCCESS;
    }
}
