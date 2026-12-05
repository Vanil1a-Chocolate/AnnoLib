package io.anno.annolib;

import com.mojang.logging.LogUtils;
import io.anno.annolib.client.AnnoLibKeyMappings;
import io.anno.annolib.internal.AnnotationScanner;
import io.anno.annolib.internal.AnnoLibException;
import io.anno.annolib.internal.ScanResult;
import io.anno.annolib.internal.feature.CommandService;
import io.anno.annolib.internal.feature.ConfigService;
import io.anno.annolib.internal.feature.EntityAttributeService;
import io.anno.annolib.internal.feature.FlammableService;
import io.anno.annolib.internal.feature.InterceptorService;
import io.anno.annolib.internal.feature.ItemAttributeService;
import io.anno.annolib.internal.feature.ItemComponentService;
import io.anno.annolib.internal.feature.ItemTooltipService;
import io.anno.annolib.internal.feature.RegistrationService;
import io.anno.annolib.internal.network.AnnoLibNetwork;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * AnnoLib composition root.
 *
 * <p>Scanning is coordinated here; registration, datagen, and the individual
 * feature handlers live in their own services.</p>
 */
@Mod(AnnoLib.MODID)
public class AnnoLib {
    public static final String MODID = "annolib";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static volatile ScanResult scanResult = ScanResult.empty();
    private static volatile boolean scanned;

    public AnnoLib(IEventBus modEventBus) {
        try {
            AnnoLibNetwork.install();
        } catch (Throwable throwable) {
            LOGGER.warn("[AnnoLib] Automatic packet registration setup failed; "
                    + "call AnnoLibNetwork.register(modEventBus, MODID) manually", throwable);
        }
        modEventBus.addListener(this::onConstruct);
        modEventBus.addListener(RegistrationService::onRegister);
        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(RegistrationService::onBuildTabContents);
        modEventBus.addListener(this::onLoadComplete);
        modEventBus.addListener(ItemComponentService::onModifyDefaultComponents);
        modEventBus.addListener(EntityAttributeService::onEntityAttributeCreation);
        NeoForge.EVENT_BUS.addListener(CommandService::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(ItemAttributeService::onItemAttributeModifier);
        NeoForge.EVENT_BUS.addListener(ItemTooltipService::onItemTooltip);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            AnnoLibKeyMappings.install(modEventBus);
        }
    }

    private void onConstruct(FMLConstructModEvent event) {
        if (scanned) {
            return;
        }

        try {
            ScanResult result = AnnotationScanner.scan();
            InterceptorService.scan();
            EntityAttributeService.scan();
            ItemAttributeService.scan();
            ItemComponentService.scan();
            ItemTooltipService.scan();
            RegistrationService.initialize(result);

            LOGGER.info("[AnnoLib] Scanned {} entries, {} creative tabs, {} lang keys and {} standalone recipes from loaded mods",
                    result.entries().size(), result.tabs().size(), result.langs().size(), result.recipes().size());
            scanResult = result;
            scanned = true;
        } catch (AnnoLibException e) {
            throw e;
        } catch (Throwable t) {
            throw new AnnoLibException("Annotation scan failed", t);
        }

        ConfigService.register();
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> FlammableService.apply(RegistrationService.entries()));
    }

    private void onLoadComplete(FMLLoadCompleteEvent event) {
        RegistrationService.logSummary();
    }

    /**
     * Returns the registered value for a class-level {@code @Register} entry.
     * Field entries are available through the field itself.
     */
    public static <T> T get(Class<T> annotatedClass) {
        return RegistrationService.get(annotatedClass);
    }

    /** Returns the auto-generated BlockItem for a block entry, or {@code null}. */
    public static Item getBlockItem(Block block) {
        return RegistrationService.getBlockItem(block);
    }

    /** Internal accessor used by the datagen integration. */
    public static ScanResult scanResult() {
        if (!scanned) {
            return ScanResult.empty();
        }
        return scanResult;
    }
}
