package io.anno.testmod;

import io.anno.annolib.api.EntryFactory;
import io.anno.annolib.api.EntryFactoryContext;
import net.minecraft.world.item.Item;

public final class RubyItemFactory implements EntryFactory {
    @Override
    public Object create(EntryFactoryContext context) {
        return new WrappedRubyItem(new Item.Properties().stacksTo(16));
    }
}
