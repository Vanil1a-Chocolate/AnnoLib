package io.anno.annolib.internal.feature;

import io.anno.annolib.api.ItemTooltip;
import io.anno.annolib.api.ItemTooltipHandler;
import io.anno.annolib.internal.AnnoLibException;
import io.anno.annolib.internal.ItemMatcher;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationScan;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.ElementType;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Scans and dispatches {@link ItemTooltip} handlers.
 */
public final class ItemTooltipService {
    private static final Logger LOGGER = LoggerFactory.getLogger("AnnoLib");
    private static final List<ScannedItemTooltip> ITEM_TOOLTIPS = new ArrayList<>();

    private ItemTooltipService() {
    }

    public static void scan() {
        ITEM_TOOLTIPS.clear();
        for (AnnotationHit hit : AnnotationScan.index().find(ItemTooltip.class, ElementType.TYPE)) {
            ItemTooltip annotation = hit.readAnnotation(ItemTooltip.class);
            if (annotation == null) {
                continue;
            }
            Class<?> type = hit.loadClass();
            if (!ItemTooltipHandler.class.isAssignableFrom(type)) {
                throw new AnnoLibException("@ItemTooltip class " + hit.source()
                        + " must implement " + ItemTooltipHandler.class.getName());
            }

            ItemTooltipHandler handler;
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                if (!constructor.trySetAccessible()) {
                    throw new AnnoLibException("Cannot access the no-arg constructor of " + hit.source());
                }
                handler = (ItemTooltipHandler) constructor.newInstance();
            } catch (AnnoLibException e) {
                throw e;
            } catch (NoSuchMethodException e) {
                throw new AnnoLibException("@ItemTooltip class " + hit.source()
                        + " needs a no-arg constructor", e);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause() == null ? e : e.getCause();
                throw new AnnoLibException("Constructor of " + hit.source() + " threw " + cause, cause);
            } catch (ReflectiveOperationException e) {
                throw new AnnoLibException("Cannot instantiate @ItemTooltip class " + hit.source(), e);
            }

            ITEM_TOOLTIPS.add(new ScannedItemTooltip(annotation.mods(), annotation.items(),
                    parseTags(annotation.tags(), hit.ownerModId(), hit.source()),
                    annotation.priority(), handler, hit.source()));
        }
        ITEM_TOOLTIPS.sort(Comparator.comparingInt(ScannedItemTooltip::priority).reversed()
                .thenComparing(ScannedItemTooltip::source));
        if (!ITEM_TOOLTIPS.isEmpty()) {
            LOGGER.info("[AnnoLib] Loaded {} item tooltip handlers", ITEM_TOOLTIPS.size());
        }
    }

    public static void onItemTooltip(ItemTooltipEvent event) {
        if (ITEM_TOOLTIPS.isEmpty()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        for (ScannedItemTooltip tooltip : ITEM_TOOLTIPS) {
            if (!tooltip.matches(stack)) {
                continue;
            }
            try {
                tooltip.handler().append(event);
            } catch (Throwable throwable) {
                LOGGER.error("[AnnoLib] ItemTooltipHandler {} failed for {}", tooltip.source(),
                        BuiltInRegistries.ITEM.getKey(stack.getItem()), throwable);
            }
        }
    }

    private static List<ResourceLocation> parseTags(String[] tags, String defaultNamespace, String source) {
        List<ResourceLocation> result = new ArrayList<>();
        for (String raw : tags) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String value = raw.trim();
            if (value.startsWith("#")) {
                value = value.substring(1);
            }
            try {
                result.add(value.contains(":")
                        ? ResourceLocation.parse(value)
                        : ResourceLocation.fromNamespaceAndPath(defaultNamespace, value));
            } catch (Exception e) {
                throw new AnnoLibException("Invalid tag \"" + raw + "\" on " + source, e);
            }
        }
        return List.copyOf(result);
    }

    private record ScannedItemTooltip(
            String[] mods,
            String[] items,
            List<ResourceLocation> tags,
            int priority,
            ItemTooltipHandler handler,
            String source
    ) {
        private boolean matches(ItemStack stack) {
            return ItemMatcher.matches(mods, items, stack) && ItemMatcher.matchesTags(tags, stack);
        }
    }
}
