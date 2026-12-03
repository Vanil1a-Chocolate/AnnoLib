package io.anno.testmod;

import com.mojang.logging.LogUtils;
import io.anno.annolib.AnnoLib;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationIndex;
import io.scannerlib.api.AnnotationScan;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import org.slf4j.Logger;

import java.lang.annotation.ElementType;

@Mod(TestMod.MODID)
public class TestMod {
    public static final String MODID = "testmod";
    private static final Logger LOGGER = LogUtils.getLogger();

    public TestMod(IEventBus modEventBus) {
        modEventBus.addListener(this::onLoadComplete);
        modEventBus.addListener(EntityAttributeCreationEvent.class,
                event -> event.put(ModEntities.RUBY_COW, Cow.createAttributes().build()));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.server.ServerStartedEvent event) ->
                        LOGGER.info("[testmod] diamond sword attributes: {}",
                                new ItemStack(Items.DIAMOND_SWORD).getAttributeModifiers()));
    }

    private void onLoadComplete(FMLLoadCompleteEvent event) {
        RubySword sword = AnnoLib.get(RubySword.class);
        Item blockItem = AnnoLib.getBlockItem(ModBlocks.RUBY_BLOCK);
        LOGGER.info("[testmod] AnnoLib.get(RubySword.class) = {}, auto BlockItem = {}", sword, blockItem);

        LOGGER.info("[testmod] apple max stack: {}", new ItemStack(Items.APPLE).getMaxStackSize());

        AnnotationIndex scanIndex = AnnotationScan.index();
        for (AnnotationHit hit : scanIndex.find(TestEntry.class, ElementType.FIELD)) {
            TestEntry annotation = hit.readAnnotation(TestEntry.class);
            LOGGER.info("[testmod] ScannerLib hit: owner={}, field={}#{}, raw={}, resolved={}",
                    hit.ownerModId(), hit.className(), hit.memberName(),
                    hit.string("value"), annotation == null ? null : annotation.value());
        }
        LOGGER.info("[testmod] ScannerLib indexed annotation types: {}",
                scanIndex.scannedAnnotationNames());
    }
}
