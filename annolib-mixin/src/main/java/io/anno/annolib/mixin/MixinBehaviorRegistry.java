package io.anno.annolib.mixin;

import io.anno.annolib.mixin.api.ItemUseHandler;
import io.anno.annolib.mixin.api.ItemUseOnHandler;
import io.anno.annolib.mixin.api.MixinItemBehavior;
import io.anno.annolib.mixin.api.MixinUseContext;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationScan;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.ElementType;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Runtime dispatch table for annotation-driven item behavior mixins.
 */
public final class MixinBehaviorRegistry {
    private static final Logger LOGGER = LoggerFactory.getLogger("AnnoLibMixin");
    private static final List<Handler> HANDLERS = new ArrayList<>();
    private static boolean scanned;

    private MixinBehaviorRegistry() {
    }

    public static synchronized void scan() {
        if (scanned) {
            return;
        }
        scanned = true;

        for (AnnotationHit hit : AnnotationScan.index().find(MixinItemBehavior.class, ElementType.TYPE)) {
            MixinItemBehavior annotation = hit.readAnnotation(MixinItemBehavior.class);
            if (annotation == null) {
                continue;
            }
            Class<?> type = hit.loadClass();
            boolean use = ItemUseHandler.class.isAssignableFrom(type);
            boolean useOn = ItemUseOnHandler.class.isAssignableFrom(type);
            if (!use && !useOn) {
                throw new IllegalStateException("@MixinItemBehavior class " + hit.source()
                        + " must implement ItemUseHandler, ItemUseOnHandler, or both");
            }

            Object instance;
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                if (!constructor.trySetAccessible()) {
                    throw new IllegalStateException("Cannot access the no-arg constructor of " + hit.source());
                }
                instance = constructor.newInstance();
            } catch (NoSuchMethodException e) {
                throw new IllegalStateException("@MixinItemBehavior class " + hit.source()
                        + " needs a no-arg constructor", e);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause() == null ? e : e.getCause();
                throw new IllegalStateException("Constructor of " + hit.source() + " threw " + cause, cause);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot instantiate @MixinItemBehavior class " + hit.source(), e);
            }

            List<ResourceLocation> tags = new ArrayList<>();
            for (String raw : annotation.tags()) {
                if (raw == null || raw.isBlank()) {
                    continue;
                }
                String value = raw.trim();
                if (value.startsWith("#")) {
                    value = value.substring(1);
                }
                tags.add(value.contains(":")
                        ? ResourceLocation.parse(value)
                        : ResourceLocation.fromNamespaceAndPath("minecraft", value));
            }

            HANDLERS.add(new Handler(instance, annotation.mods(), annotation.items(),
                    List.copyOf(tags), annotation.priority(), hit.source()));
        }

        HANDLERS.sort(Comparator.comparingInt(Handler::priority).reversed()
                .thenComparing(Handler::source));
        if (!HANDLERS.isEmpty()) {
            LOGGER.info("[AnnoLib Mixin] Loaded {} item behavior interceptor(s)", HANDLERS.size());
        }
    }

    public static InteractionResultHolder<ItemStack> use(Item item, ItemStack stack,
                                                         Level level, Player player, InteractionHand hand) {
        if (HANDLERS.isEmpty()) {
            return null;
        }
        MixinUseContext context = new MixinUseContext(item, stack, level, player, hand);
        for (Handler handler : HANDLERS) {
            if (!(handler.instance() instanceof ItemUseHandler useHandler) || !handler.matches(stack)) {
                continue;
            }
            try {
                InteractionResultHolder<ItemStack> result = useHandler.use(context);
                if (result != null) {
                    return result;
                }
            } catch (Throwable throwable) {
                LOGGER.error("[AnnoLib Mixin] ItemUseHandler {} failed for {}", handler.source(),
                        BuiltInRegistries.ITEM.getKey(item), throwable);
            }
        }
        return null;
    }

    public static InteractionResult useOn(Item item, UseOnContext context) {
        if (HANDLERS.isEmpty()) {
            return null;
        }
        ItemStack stack = context.getItemInHand();
        for (Handler handler : HANDLERS) {
            if (!(handler.instance() instanceof ItemUseOnHandler useOnHandler) || !handler.matches(stack)) {
                continue;
            }
            try {
                InteractionResult result = useOnHandler.useOn(context);
                if (result != null) {
                    return result;
                }
            } catch (Throwable throwable) {
                LOGGER.error("[AnnoLib Mixin] ItemUseOnHandler {} failed for {}", handler.source(),
                        BuiltInRegistries.ITEM.getKey(item), throwable);
            }
        }
        return null;
    }

    private record Handler(
            Object instance,
            String[] mods,
            String[] items,
            List<ResourceLocation> tags,
            int priority,
            String source
    ) {
        private boolean matches(ItemStack stack) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (id == null) {
                return false;
            }
            if (mods.length > 0) {
                boolean matched = false;
                for (String mod : mods) {
                    if (mod != null && !mod.isBlank() && mod.equals(id.getNamespace())) {
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    return false;
                }
            }
            if (items.length > 0) {
                boolean matched = false;
                for (String pattern : items) {
                    if (pattern == null || pattern.isBlank()) {
                        continue;
                    }
                    if (pattern.endsWith("*")
                            ? id.toString().startsWith(pattern.substring(0, pattern.length() - 1))
                            : pattern.equals(id.toString())) {
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    return false;
                }
            }
            if (!tags.isEmpty()) {
                boolean matched = false;
                for (ResourceLocation tag : tags) {
                    if (stack.is(TagKey.create(Registries.ITEM, tag))) {
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    return false;
                }
            }
            return true;
        }
    }
}
