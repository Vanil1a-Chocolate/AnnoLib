package io.anno.annolib.internal;

import io.anno.annolib.api.CookingRecipe;
import io.anno.annolib.api.StonecuttingRecipe;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

/**
 * A standalone recipe annotation that is not attached to a {@code @Register}
 * entry.
 */
public sealed interface ScannedRecipe {
    ResourceLocation id();

    ResourceLocation result();

    int count();

    String ownerModId();

    String source();

    static ScannedRecipe cooking(CookingRecipe annotation, String ownerModId, String source) {
        String input = normalizeIngredient(annotation.input(), ownerModId, source, "@CookingRecipe");
        ResourceLocation result = resolveResult(annotation.result(), ownerModId, source, "@CookingRecipe");
        int count = validateCount(annotation.count(), source, "@CookingRecipe");
        float experience = annotation.experience();
        if (Float.isNaN(experience) || experience < 0.0F || experience > 1.0F) {
            throw new AnnoLibException("@CookingRecipe experience must be between 0 and 1 on " + source);
        }
        int cookingTime = annotation.cookingTime() < 1
                ? defaultCookingTime(annotation.type())
                : annotation.cookingTime();
        ResourceLocation id = resolveId(annotation.id(), result, input, typeSuffix(annotation.type()),
                ownerModId, source, "@CookingRecipe");
        return new Cooking(id, result, count, input, annotation.type(), experience, cookingTime,
                annotation.group().trim(), ownerModId, source);
    }

    static ScannedRecipe stonecutting(StonecuttingRecipe annotation, String ownerModId, String source) {
        String input = normalizeIngredient(annotation.input(), ownerModId, source, "@StonecuttingRecipe");
        ResourceLocation result = resolveResult(annotation.result(), ownerModId, source, "@StonecuttingRecipe");
        int count = validateCount(annotation.count(), source, "@StonecuttingRecipe");
        ResourceLocation id = resolveId(annotation.id(), result, input, "stonecutting",
                ownerModId, source, "@StonecuttingRecipe");
        return new Stonecutting(id, result, count, input, annotation.group().trim(), ownerModId, source);
    }

    private static int defaultCookingTime(CookingRecipe.Type type) {
        return switch (type) {
            case SMELTING -> 200;
            case BLASTING, SMOKING -> 100;
            case CAMPFIRE -> 600;
        };
    }

    private static String typeSuffix(CookingRecipe.Type type) {
        return type.name().toLowerCase(Locale.ROOT);
    }

    private static int validateCount(int count, String source, String annotation) {
        if (count < 1 || count > 99) {
            throw new AnnoLibException(annotation + " count must be 1-99 on " + source);
        }
        return count;
    }

    private static String normalizeIngredient(String raw, String namespace, String source, String annotation) {
        String value = raw == null ? "" : raw.trim();
        if (value.isEmpty()) {
            throw new AnnoLibException(annotation + " input must not be empty on " + source);
        }
        boolean tag = value.startsWith("#");
        String id = tag ? value.substring(1) : value;
        ResourceLocation location = parseId(id, namespace, annotation + " input", source);
        return (tag ? "#" : "") + location;
    }

    private static ResourceLocation resolveResult(String raw, String namespace, String source, String annotation) {
        String value = raw == null ? "" : raw.trim();
        if (value.isEmpty()) {
            throw new AnnoLibException(annotation + " result must not be empty on " + source);
        }
        return parseId(value, namespace, annotation + " result", source);
    }

    private static ResourceLocation resolveId(String raw, ResourceLocation result, String input,
                                              String suffix, String idNamespace, String source, String annotation) {
        String value = raw == null ? "" : raw.trim();
        if (!value.isEmpty()) {
            return parseId(value, idNamespace, annotation + " id", source);
        }

        String inputPath = input.startsWith("#") ? input.substring(1) : input;
        ResourceLocation inputId = ResourceLocation.parse(inputPath);
        String path = result.getPath() + "_from_" + inputId.getPath().replace('/', '_') + "_" + suffix;
        return ResourceLocation.fromNamespaceAndPath(idNamespace, path);
    }

    private static ResourceLocation parseId(String raw, String namespace, String description, String source) {
        String value = raw.trim();
        try {
            return value.contains(":")
                    ? ResourceLocation.parse(value)
                    : ResourceLocation.fromNamespaceAndPath(namespace, value);
        } catch (Exception e) {
            throw new AnnoLibException("Invalid " + description + " \"" + raw + "\" on " + source, e);
        }
    }

    record Cooking(
            ResourceLocation id,
            ResourceLocation result,
            int count,
            String input,
            CookingRecipe.Type type,
            float experience,
            int cookingTime,
            String group,
            String ownerModId,
            String source
    ) implements ScannedRecipe {
    }

    record Stonecutting(
            ResourceLocation id,
            ResourceLocation result,
            int count,
            String input,
            String group,
            String ownerModId,
            String source
    ) implements ScannedRecipe {
    }
}
