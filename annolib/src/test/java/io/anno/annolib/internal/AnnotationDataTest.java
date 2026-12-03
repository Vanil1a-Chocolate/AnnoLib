package io.anno.annolib.internal;

import io.anno.annolib.api.Compostable;
import io.anno.annolib.api.Flammable;
import io.anno.annolib.api.Fuel;
import io.anno.annolib.api.Model;
import io.anno.annolib.api.ModelType;
import io.anno.annolib.api.ShapedRecipe;
import io.anno.annolib.api.ShapelessRecipe;
import io.anno.annolib.api.SpawnEgg;
import io.anno.annolib.api.Tag;
import io.anno.annolib.api.TagType;
import io.anno.annolib.api.Translation;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnnotationDataTest {
    @Test
    void parsesShapedRecipe() {
        ShapedRecipe annotation = ValidShaped.class.getAnnotation(ShapedRecipe.class);
        List<ScannedEntry.RecipeData> data = ScannedEntry.RecipeData.from(annotation, null,
                "testmod", "ruby_block", "test");

        assertEquals(1, data.size());
        ScannedEntry.ShapedRecipeData recipe = (ScannedEntry.ShapedRecipeData) data.getFirst();
        assertEquals(ResourceLocation.fromNamespaceAndPath("testmod", "ruby_block"), recipe.id());
        assertEquals(List.of("###", "###", "###"), recipe.pattern());
        assertEquals("#", recipe.key().keySet().iterator().next().toString());
        assertEquals("testmod:ruby", recipe.key().get('#'));
    }

    @Test
    void rejectsInvalidShapedRecipes() {
        assertThrows(AnnoLibException.class, () -> ScannedEntry.RecipeData.from(
                InvalidShapedWidth.class.getAnnotation(ShapedRecipe.class), null,
                "testmod", "bad", "test"));
        assertThrows(AnnoLibException.class, () -> ScannedEntry.RecipeData.from(
                InvalidShapedSymbol.class.getAnnotation(ShapedRecipe.class), null,
                "testmod", "bad", "test"));
        assertThrows(AnnoLibException.class, () -> ScannedEntry.RecipeData.from(
                InvalidShapedCount.class.getAnnotation(ShapedRecipe.class), null,
                "testmod", "bad", "test"));
    }

    @Test
    void parsesShapelessRecipe() {
        ShapelessRecipe annotation = ValidShapeless.class.getAnnotation(ShapelessRecipe.class);
        List<ScannedEntry.RecipeData> data = ScannedEntry.RecipeData.from(null, annotation,
                "testmod", "ruby", "test");

        ScannedEntry.ShapelessRecipeData recipe = (ScannedEntry.ShapelessRecipeData) data.getFirst();
        assertEquals(ResourceLocation.fromNamespaceAndPath("testmod", "ruby"), recipe.result());
        assertEquals(List.of("testmod:ruby_block"), recipe.ingredients());
        assertEquals(9, recipe.count());
    }

    @Test
    void rejectsInvalidShapelessRecipe() {
        assertThrows(AnnoLibException.class, () -> ScannedEntry.RecipeData.from(
                null, EmptyShapeless.class.getAnnotation(ShapelessRecipe.class),
                "testmod", "bad", "test"));
    }

    @Test
    void parsesTagsForBothTypes() {
        List<ScannedEntry.TagData> tags = ScannedEntry.TagData.from(
                ValidTags.class.getAnnotation(Tag.class), "test");

        assertEquals(List.of(
                new ScannedEntry.TagData(TagType.ITEM, "c:gems/ruby"),
                new ScannedEntry.TagData(TagType.BLOCK, "c:gems/ruby")
        ), tags);
        assertThrows(AnnoLibException.class, () -> ScannedEntry.TagData.from(
                InvalidTag.class.getAnnotation(Tag.class), "test"));
    }

    @Test
    void parsesSpawnEggData() {
        ScannedEntry.SpawnEggData data = ScannedEntry.SpawnEggData.from(
                ValidSpawnEgg.class.getAnnotation(SpawnEgg.class), "testmod", "ruby_cow", "test");

        assertEquals(ResourceLocation.fromNamespaceAndPath("testmod", "ruby_cow_spawn_egg"), data.id());
        assertEquals(0x8B0000, data.background());
        assertEquals("testmod:main", data.tabId("testmod").toString());
    }

    @Test
    void parsesModelAndTranslationDefaults() {
        ScannedEntry.ModelData model = ScannedEntry.ModelData.from(null);
        assertEquals(ModelType.CUBE_ALL, model.type());
        assertEquals("Ruby Sword", ScannedEntry.TranslationData.from(null, "ruby_sword").en());
    }

    @Test
    void validatesDataMapRanges() {
        assertEquals(1600, ScannedEntry.FuelData.from(
                ValidFuel.class.getAnnotation(Fuel.class), "test").burnTime());
        assertThrows(AnnoLibException.class, () -> ScannedEntry.FuelData.from(
                InvalidFuel.class.getAnnotation(Fuel.class), "test"));

        assertEquals(0.5F, ScannedEntry.CompostableData.from(
                ValidCompostable.class.getAnnotation(Compostable.class), "test").chance());
        assertThrows(AnnoLibException.class, () -> ScannedEntry.CompostableData.from(
                InvalidCompostable.class.getAnnotation(Compostable.class), "test"));

        assertEquals(5, ScannedEntry.FlammableData.from(
                ValidFlammable.class.getAnnotation(Flammable.class), "test").encouragement());
        assertThrows(AnnoLibException.class, () -> ScannedEntry.FlammableData.from(
                InvalidFlammable.class.getAnnotation(Flammable.class), "test"));
        assertNull(ScannedEntry.FlammableData.from(null, "test"));
    }

    @ShapedRecipe(pattern = {"###", "###", "###"}, key = {"#=testmod:ruby"})
    private static final class ValidShaped {
    }

    @ShapedRecipe(pattern = {"#", "##"}, key = {"#=testmod:ruby"})
    private static final class InvalidShapedWidth {
    }

    @ShapedRecipe(pattern = {"#"}, key = {"#=testmod:ruby", "#=testmod:ruby"})
    private static final class InvalidShapedSymbol {
    }

    @ShapedRecipe(pattern = {"#"}, key = {"#=testmod:ruby"}, count = 0)
    private static final class InvalidShapedCount {
    }

    @ShapelessRecipe(ingredients = "testmod:ruby_block", count = 9)
    private static final class ValidShapeless {
    }

    @ShapelessRecipe(ingredients = {})
    private static final class EmptyShapeless {
    }

    @Tag(value = "c:gems/ruby", type = {TagType.ITEM, TagType.BLOCK})
    private static final class ValidTags {
    }

    @Tag("invalid tag")
    private static final class InvalidTag {
    }

    @SpawnEgg(background = 0x8B0000, highlight = 0xFF5555, tab = "testmod:main")
    private static final class ValidSpawnEgg {
    }

    @Fuel(burnTime = 1600)
    private static final class ValidFuel {
    }

    @Fuel(burnTime = 0)
    private static final class InvalidFuel {
    }

    @Compostable(chance = 0.5F)
    private static final class ValidCompostable {
    }

    @Compostable(chance = 1.5F)
    private static final class InvalidCompostable {
    }

    @Flammable(encouragement = 5, flammability = 20)
    private static final class ValidFlammable {
    }

    @Flammable(encouragement = 301)
    private static final class InvalidFlammable {
    }
}
