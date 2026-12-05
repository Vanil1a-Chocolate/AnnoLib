package io.anno.annolib.client;

import io.anno.annolib.AnnoLib;
import io.anno.annolib.datagen.AnnoLibDatagen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforgespi.language.IModInfo;

/**
 * Client-only hooks. Datagen is a client run in NeoForge, and its event is
 * fired on every mod's event bus, so AnnoLib attaches its data provider to the
 * bus of each loaded mod.
 */
@Mod(value = AnnoLib.MODID, dist = Dist.CLIENT)
public final class AnnoLibClient {
    public AnnoLibClient(ModContainer container) {
        for (IModInfo info : ModList.get().getMods()) {
            String modId = info.getModId();
            if ("minecraft".equals(modId) || "neoforge".equals(modId)) {
                continue;
            }
            ModList.get().getModContainerById(modId).ifPresent(mod -> {
                IEventBus bus = mod.getEventBus();
                if (bus != null) {
                    // Run after the owning mod's own GatherDataEvent listeners so language
                    // merging sees their providers first.
                    bus.addListener(EventPriority.LOWEST, AnnoLibDatagen::onGatherData);
                }
            });
        }
    }
}
