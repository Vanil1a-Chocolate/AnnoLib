package io.anno.annolib.mixin;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(AnnoLibMixin.MODID)
public final class AnnoLibMixin {
    public static final String MODID = "annolib_mixin";

    public AnnoLibMixin(IEventBus modEventBus) {
        modEventBus.addListener(this::onCommonSetup);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(MixinBehaviorRegistry::scan);
    }
}
