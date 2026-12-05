package io.anno.annolib.internal.feature;

import io.anno.annolib.api.ItemComponents;
import io.anno.annolib.api.ItemComponentsHandler;
import io.anno.annolib.internal.AnnoLibException;
import io.anno.annolib.internal.ItemMatcher;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationScan;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.ElementType;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

/**
 * Scans and applies {@link ItemComponents} handlers.
 */
public final class ItemComponentService {
    private static final Logger LOGGER = LoggerFactory.getLogger("AnnoLib");
    private static final List<ScannedItemComponents> ITEM_COMPONENTS = new ArrayList<>();
    private static boolean componentsApplied;

    private ItemComponentService() {
    }

    public static void scan() {
        ITEM_COMPONENTS.clear();
        for (AnnotationHit hit : AnnotationScan.index().find(ItemComponents.class, ElementType.TYPE)) {
            ItemComponents annotation = hit.readAnnotation(ItemComponents.class);
            if (annotation == null) {
                continue;
            }
            Class<?> type = hit.loadClass();
            if (!ItemComponentsHandler.class.isAssignableFrom(type)) {
                throw new AnnoLibException("@ItemComponents class " + hit.source()
                        + " must implement " + ItemComponentsHandler.class.getName());
            }

            ItemComponentsHandler handler;
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                if (!constructor.trySetAccessible()) {
                    throw new AnnoLibException("Cannot access the no-arg constructor of " + hit.source());
                }
                handler = (ItemComponentsHandler) constructor.newInstance();
            } catch (AnnoLibException e) {
                throw e;
            } catch (NoSuchMethodException e) {
                throw new AnnoLibException("@ItemComponents class " + hit.source()
                        + " needs a no-arg constructor", e);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause() == null ? e : e.getCause();
                throw new AnnoLibException("Constructor of " + hit.source() + " threw " + cause, cause);
            } catch (ReflectiveOperationException e) {
                throw new AnnoLibException("Cannot instantiate @ItemComponents class " + hit.source(), e);
            }

            ITEM_COMPONENTS.add(new ScannedItemComponents(annotation.mods(), annotation.items(),
                    handler, hit.source()));
        }
        if (!ITEM_COMPONENTS.isEmpty()) {
            LOGGER.info("[AnnoLib] Loaded {} item component handlers", ITEM_COMPONENTS.size());
        }
    }

    public static void onModifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        if (componentsApplied || ITEM_COMPONENTS.isEmpty()) {
            return;
        }
        componentsApplied = true;

        for (Item item : event.getAllItems().toList()) {
            for (ScannedItemComponents components : ITEM_COMPONENTS) {
                if (!components.matches(item)) {
                    continue;
                }
                try {
                    event.modify(item, builder -> components.handler().modify(item, builder));
                } catch (AnnoLibException e) {
                    throw e;
                } catch (Throwable t) {
                    throw new AnnoLibException("Item components handler " + components.source()
                            + " failed for " + BuiltInRegistries.ITEM.getKey(item), t);
                }
                LOGGER.debug("[AnnoLib] Applied item components from {} to {}",
                        components.source(), BuiltInRegistries.ITEM.getKey(item));
            }
        }
    }

    private record ScannedItemComponents(
            String[] mods,
            String[] items,
            ItemComponentsHandler handler,
            String source
    ) {
        private boolean matches(Item item) {
            return ItemMatcher.matches(mods, items, item);
        }
    }
}
