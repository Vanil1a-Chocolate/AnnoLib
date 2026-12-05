package io.anno.annolib.datagen;

import io.anno.annolib.AnnoLib;
import io.anno.annolib.internal.EntryDeclaration;
import io.anno.annolib.internal.ScannedEntry;
import io.anno.annolib.internal.ScannedRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Generates annotated crafting, cooking, and stonecutting recipes.
 */
final class AnnoRecipeProvider extends RecipeProvider {
    private final List<ScannedEntry> entries;
    private final List<ScannedRecipe> standalone;
    private final Set<ResourceLocation> seen = new HashSet<>();

    AnnoRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                       List<ScannedEntry> entries, List<ScannedRecipe> standalone) {
        super(output, registries);
        this.entries = entries;
        this.standalone = standalone;
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        for (ScannedEntry entry : entries) {
            for (EntryDeclaration.RecipeData recipe : entry.recipes()) {
                if (!markSeen(recipe.id(), entry.source())) {
                    continue;
                }
                Item result = BuiltInRegistries.ITEM.get(recipe.result());
                if (result == Items.AIR) {
                    AnnoLib.LOGGER.warn("[AnnoLib] Skipping recipe {}: result item {} is not registered",
                            recipe.id(), recipe.result());
                    continue;
                }
                if (recipe instanceof EntryDeclaration.ShapedRecipeData shaped) {
                    buildShaped(output, shaped, result);
                } else if (recipe instanceof EntryDeclaration.ShapelessRecipeData shapeless) {
                    buildShapeless(output, shapeless, result);
                }
            }
        }

        for (ScannedRecipe recipe : standalone) {
            if (!markSeen(recipe.id(), recipe.source())) {
                continue;
            }
            Item result = BuiltInRegistries.ITEM.get(recipe.result());
            if (result == Items.AIR) {
                AnnoLib.LOGGER.warn("[AnnoLib] Skipping recipe {}: result item {} is not registered",
                        recipe.id(), recipe.result());
                continue;
            }
            if (recipe instanceof ScannedRecipe.Cooking cooking) {
                buildCooking(output, cooking, result);
            } else if (recipe instanceof ScannedRecipe.Stonecutting stonecutting) {
                buildStonecutting(output, stonecutting, result);
            }
        }
    }

    private boolean markSeen(ResourceLocation id, String source) {
        if (!seen.add(id)) {
            AnnoLib.LOGGER.warn("[AnnoLib] Skipping duplicate recipe id {} from {}", id, source);
            return false;
        }
        return true;
    }

    private void buildShaped(RecipeOutput output, EntryDeclaration.ShapedRecipeData recipe, Item result) {
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(
                RecipeCategory.MISC, result, recipe.count());
        for (String row : recipe.pattern()) {
            builder.pattern(row);
        }
        Ingredient first = null;
        for (Map.Entry<Character, String> entry : recipe.key().entrySet()) {
            Ingredient ingredient = ingredient(entry.getValue());
            if (ingredient == null) {
                return;
            }
            if (first == null) {
                first = ingredient;
            }
            builder.define(entry.getKey(), ingredient);
        }
        builder.unlockedBy("has_ingredient", has(firstItem(first, result)));
        builder.save(output, recipe.id());
    }

    private void buildShapeless(RecipeOutput output, EntryDeclaration.ShapelessRecipeData recipe, Item result) {
        ShapelessRecipeBuilder builder = ShapelessRecipeBuilder.shapeless(
                RecipeCategory.MISC, result, recipe.count());
        Ingredient first = null;
        for (String raw : recipe.ingredients()) {
            Ingredient ingredient = ingredient(raw);
            if (ingredient == null) {
                return;
            }
            if (first == null) {
                first = ingredient;
            }
            builder.requires(ingredient);
        }
        builder.unlockedBy("has_ingredient", has(firstItem(first, result)));
        builder.save(output, recipe.id());
    }

    private void buildCooking(RecipeOutput output, ScannedRecipe.Cooking recipe, Item result) {
        Ingredient ingredient = ingredient(recipe.input());
        if (ingredient == null) {
            return;
        }
        SimpleCookingRecipeBuilder builder = switch (recipe.type()) {
            case SMELTING -> SimpleCookingRecipeBuilder.smelting(
                    ingredient, RecipeCategory.MISC, result, recipe.experience(), recipe.cookingTime());
            case BLASTING -> SimpleCookingRecipeBuilder.blasting(
                    ingredient, RecipeCategory.MISC, result, recipe.experience(), recipe.cookingTime());
            case SMOKING -> SimpleCookingRecipeBuilder.smoking(
                    ingredient, RecipeCategory.MISC, result, recipe.experience(), recipe.cookingTime());
            case CAMPFIRE -> SimpleCookingRecipeBuilder.campfireCooking(
                    ingredient, RecipeCategory.MISC, result, recipe.experience(), recipe.cookingTime());
        };
        if (!recipe.group().isEmpty()) {
            builder.group(recipe.group());
        }
        builder.unlockedBy("has_ingredient", has(firstItem(ingredient, result)));
        builder.save(output, recipe.id());
    }

    private void buildStonecutting(RecipeOutput output, ScannedRecipe.Stonecutting recipe, Item result) {
        Ingredient ingredient = ingredient(recipe.input());
        if (ingredient == null) {
            return;
        }
        SingleItemRecipeBuilder builder = SingleItemRecipeBuilder.stonecutting(
                ingredient, RecipeCategory.MISC, result, recipe.count());
        if (!recipe.group().isEmpty()) {
            builder.group(recipe.group());
        }
        builder.unlockedBy("has_ingredient", has(firstItem(ingredient, result)));
        builder.save(output, recipe.id());
    }

    private Ingredient ingredient(String raw) {
        if (raw.startsWith("#")) {
            ResourceLocation tag = ResourceLocation.parse(raw.substring(1));
            return Ingredient.of(TagKey.create(Registries.ITEM, tag));
        }
        ResourceLocation id = ResourceLocation.parse(raw);
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item == Items.AIR) {
            AnnoLib.LOGGER.warn("[AnnoLib] Skipping recipe ingredient {}: item is not registered", id);
            return null;
        }
        return Ingredient.of(item);
    }

    private Item firstItem(Ingredient ingredient, Item fallback) {
        if (ingredient == null) {
            return fallback;
        }
        for (var stack : ingredient.getItems()) {
            if (!stack.isEmpty()) {
                return stack.getItem();
            }
        }
        return fallback;
    }
}
