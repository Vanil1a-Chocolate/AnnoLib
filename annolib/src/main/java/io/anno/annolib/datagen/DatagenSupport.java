package io.anno.annolib.datagen;

import io.anno.annolib.AnnoLib;
import io.anno.annolib.internal.AnnoLibException;
import io.anno.annolib.internal.ScannedEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Map;

/**
 * Shared helpers used by AnnoLib's datagen providers.
 */
final class DatagenSupport {
    private DatagenSupport() {
    }

    static Item itemForDataMap(ScannedEntry entry) {
        if (entry.value() instanceof Item item) {
            return item;
        }
        if (entry.value() instanceof net.minecraft.world.level.block.Block) {
            Item item = entry.blockItemValue();
            if (item == null) {
                AnnoLib.LOGGER.warn("[AnnoLib] Skipping data map entry for {}: blockItem is disabled", entry);
            }
            return item;
        }
        AnnoLib.LOGGER.warn("[AnnoLib] Skipping data map entry for {}: value is not an Item or Block", entry);
        return null;
    }

    static Item itemForTag(ScannedEntry entry) {
        if (entry.value() instanceof Item item) {
            return item;
        }
        if (entry.value() instanceof net.minecraft.world.level.block.Block) {
            Item item = entry.blockItemValue();
            if (item == null) {
                AnnoLib.LOGGER.warn("[AnnoLib] Skipping item tags for {}: blockItem is disabled", entry);
            }
            return item;
        }
        AnnoLib.LOGGER.warn("[AnnoLib] Skipping item tags for {}: value is not an Item or Block", entry);
        return null;
    }

    static ResourceLocation resolveTagId(ScannedEntry entry, String raw) {
        return resolveTagId(entry.namespace(), raw);
    }

    static ResourceLocation resolveTagId(String namespace, String raw) {
        String value = raw.trim();
        try {
            return value.contains(":")
                    ? ResourceLocation.parse(value)
                    : ResourceLocation.fromNamespaceAndPath(namespace, value);
        } catch (Exception e) {
            throw new AnnoLibException("Invalid tag id \"" + raw + "\"", e);
        }
    }

    static ResourceLocation resolveTargetId(String namespace, String raw, String source) {
        String value = raw.trim();
        try {
            return value.contains(":")
                    ? ResourceLocation.parse(value)
                    : ResourceLocation.fromNamespaceAndPath(namespace, value);
        } catch (Exception e) {
            throw new AnnoLibException("Invalid @Tag target \"" + raw + "\" on " + source, e);
        }
    }

    static void put(Map<String, Map<String, String>> byLocale, String locale, String key, String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        byLocale.computeIfAbsent(locale, ignored -> new java.util.LinkedHashMap<>()).put(key, value);
    }
}
