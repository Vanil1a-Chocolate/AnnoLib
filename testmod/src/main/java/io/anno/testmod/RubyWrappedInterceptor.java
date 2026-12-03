package io.anno.testmod;

import com.mojang.logging.LogUtils;
import io.anno.annolib.api.EntryContext;
import io.anno.annolib.api.EntryInterceptor;
import io.anno.annolib.api.Intercept;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;

@Intercept(mods = "testmod", ids = "testmod:ruby_wrapped")
public final class RubyWrappedInterceptor implements EntryInterceptor {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static boolean beforeCalled;
    public static boolean afterCalled;

    @Override
    public void beforeRegister(EntryContext context) {
        beforeCalled = true;
        LOGGER.info("[testmod] beforeRegister {} from {} value={}",
                context.id(), context.source(), context.value().getClass().getName());
    }

    @Override
    public void afterRegister(EntryContext context) {
        afterCalled = true;
        Item item = (Item) context.value();
        LOGGER.info("[testmod] afterRegister {} field={} registered={} same={} maxStack={}",
                context.id(),
                ModItems.RUBY_WRAPPED,
                item,
                ModItems.RUBY_WRAPPED == item,
                item.getDefaultMaxStackSize());
    }
}
