package io.anno.annolib.mixin.mixin;

import io.anno.annolib.mixin.MixinBehaviorRegistry;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void annolib$use(Level level, Player player, InteractionHand hand,
                             CallbackInfoReturnable<InteractionResultHolder<ItemStack>> callback) {
        ItemStack stack = player.getItemInHand(hand);
        InteractionResultHolder<ItemStack> result = MixinBehaviorRegistry.use(
                (Item) (Object) this, stack, level, player, hand);
        if (result != null) {
            callback.setReturnValue(result);
        }
    }

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void annolib$useOn(UseOnContext context,
                               CallbackInfoReturnable<InteractionResult> callback) {
        InteractionResult result = MixinBehaviorRegistry.useOn((Item) (Object) this, context);
        if (result != null) {
            callback.setReturnValue(result);
        }
    }
}
