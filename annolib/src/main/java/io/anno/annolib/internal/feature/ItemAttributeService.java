package io.anno.annolib.internal.feature;

import io.anno.annolib.api.ItemAttributes;
import io.anno.annolib.internal.AnnoLibException;
import io.anno.annolib.internal.ItemMatcher;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationScan;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.ElementType;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Scans and applies {@link ItemAttributes} modifiers.
 */
public final class ItemAttributeService {
    private static final Logger LOGGER = LoggerFactory.getLogger("AnnoLib");
    private static final List<ScannedItemAttributes> ITEM_ATTRIBUTES = new ArrayList<>();
    private static final Set<ResourceLocation> MISSING_ATTRIBUTES = ConcurrentHashMap.newKeySet();

    private ItemAttributeService() {
    }

    public static void scan() {
        ITEM_ATTRIBUTES.clear();
        for (AnnotationHit hit : AnnotationScan.index().find(ItemAttributes.class, ElementType.TYPE)) {
            ItemAttributes annotation = hit.readAnnotation(ItemAttributes.class);
            if (annotation == null) {
                continue;
            }
            ItemAttributes.Modifier[] rawModifiers = annotation.value();
            if (rawModifiers.length == 0) {
                throw new AnnoLibException("@ItemAttributes has no modifiers on " + hit.source());
            }

            List<ModifierSpec> modifiers = new ArrayList<>();
            int index = 0;
            for (ItemAttributes.Modifier modifier : rawModifiers) {
                String rawAttribute = modifier.attribute().trim();
                if (rawAttribute.isEmpty()) {
                    throw new AnnoLibException("@ItemAttributes has an empty attribute on " + hit.source());
                }
                ResourceLocation attribute = parseId(rawAttribute, "minecraft",
                        "attribute on " + hit.source());
                ResourceLocation customId = null;
                if (!modifier.id().isBlank()) {
                    customId = parseId(modifier.id().trim(), hit.ownerModId(),
                            "modifier id on " + hit.source());
                }
                modifiers.add(new ModifierSpec(attribute, modifier.amount(), modifier.operation(),
                        modifier.slot(), customId, index++));
            }

            ITEM_ATTRIBUTES.add(new ScannedItemAttributes(hit.ownerModId(), annotation.mods(),
                    annotation.items(), parseTags(annotation.tags(), hit.ownerModId(), hit.source()),
                    List.copyOf(modifiers), hit.source()));
        }
        if (!ITEM_ATTRIBUTES.isEmpty()) {
            LOGGER.info("[AnnoLib] Loaded {} item attribute annotations", ITEM_ATTRIBUTES.size());
        }
    }

    public static void onItemAttributeModifier(ItemAttributeModifierEvent event) {
        if (ITEM_ATTRIBUTES.isEmpty()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (itemId == null) {
            return;
        }

        for (ScannedItemAttributes attributes : ITEM_ATTRIBUTES) {
            if (!attributes.matches(stack)) {
                continue;
            }
            for (ModifierSpec spec : attributes.modifiers()) {
                Holder<Attribute> holder = BuiltInRegistries.ATTRIBUTE.getHolder(spec.attribute()).orElse(null);
                if (holder == null) {
                    if (MISSING_ATTRIBUTES.add(spec.attribute())) {
                        LOGGER.warn("[AnnoLib] Skipping item attribute {}: attribute is not registered",
                                spec.attribute());
                    }
                    continue;
                }
                ResourceLocation id = spec.customId() != null
                        ? spec.customId()
                        : generatedAttributeId(attributes, itemId, spec);
                event.replaceModifier(holder, new AttributeModifier(id, spec.amount(), spec.operation()),
                        spec.slot());
                LOGGER.debug("[AnnoLib] Added attribute {} ({}) to {} from {}",
                        spec.attribute(), id, itemId, attributes.source());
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
            result.add(parseId(value, defaultNamespace, "item tag on " + source));
        }
        return List.copyOf(result);
    }

    private static ResourceLocation parseId(String raw, String defaultNamespace, String what) {
        try {
            return raw.contains(":")
                    ? ResourceLocation.parse(raw)
                    : ResourceLocation.fromNamespaceAndPath(defaultNamespace, raw);
        } catch (Exception e) {
            throw new AnnoLibException("Invalid " + what + ": \"" + raw + "\"", e);
        }
    }

    private static ResourceLocation generatedAttributeId(ScannedItemAttributes attributes,
                                                         ResourceLocation itemId, ModifierSpec spec) {
        return ResourceLocation.fromNamespaceAndPath(attributes.ownerModId(),
                "item_attribute/" + itemId.getPath() + "_" + spec.attribute().getPath() + "_" + spec.index());
    }

    private record ScannedItemAttributes(
            String ownerModId,
            String[] mods,
            String[] items,
            List<ResourceLocation> tags,
            List<ModifierSpec> modifiers,
            String source
    ) {
        private boolean matches(ItemStack stack) {
            return ItemMatcher.matches(mods, items, stack) && ItemMatcher.matchesTags(tags, stack);
        }
    }

    private record ModifierSpec(
            ResourceLocation attribute,
            double amount,
            AttributeModifier.Operation operation,
            EquipmentSlotGroup slot,
            ResourceLocation customId,
            int index
    ) {
    }
}
