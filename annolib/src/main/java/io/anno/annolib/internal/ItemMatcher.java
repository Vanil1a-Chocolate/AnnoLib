package io.anno.annolib.internal;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Shared filtering for annotations that target already-registered items.
 */
public final class ItemMatcher {
    private ItemMatcher() {
    }

    public static boolean matches(String[] mods, String[] items, ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return matches(mods, items, id);
    }

    public static boolean matches(String[] mods, String[] items, Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        return matches(mods, items, id);
    }

    public static boolean matches(String[] mods, String[] items, ResourceLocation id) {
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
                if (pattern != null && !pattern.isBlank() && matchesId(pattern, id)) {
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

    public static boolean matchesTags(List<ResourceLocation> tags, ItemStack stack) {
        if (tags.isEmpty()) {
            return true;
        }
        for (ResourceLocation id : tags) {
            if (stack.is(TagKey.create(Registries.ITEM, id))) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesId(String pattern, ResourceLocation id) {
        if (pattern.endsWith("*")) {
            return id.toString().startsWith(pattern.substring(0, pattern.length() - 1));
        }
        return pattern.equals(id.toString());
    }
}
