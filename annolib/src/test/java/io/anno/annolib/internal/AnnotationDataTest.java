package io.anno.annolib.internal;

import io.anno.annolib.api.Compostable;
import io.anno.annolib.api.CookingRecipe;
import io.anno.annolib.api.Flammable;
import io.anno.annolib.api.Fuel;
import io.anno.annolib.api.Lang;
import io.anno.annolib.api.Model;
import io.anno.annolib.api.ModelType;
import io.anno.annolib.api.ShapedRecipe;
import io.anno.annolib.api.ShapelessRecipe;
import io.anno.annolib.api.SpawnEgg;
import io.anno.annolib.api.StonecuttingRecipe;
import io.anno.annolib.api.Tag;
import io.anno.annolib.api.TagType;
import io.anno.annolib.api.Translation;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnnotationDataTest {
    @Test
    void parsesShapedRecipe() {
        ShapedRecipe annotation = ValidShaped.class.getAnnotation(ShapedRecipe.class);
        List<EntryDeclaration.RecipeData> data = EntryDeclaration.RecipeData.from(annotation, null,
                "testmod", "ruby_block", "test");

        assertEquals(1, data.size());
        EntryDeclaration.ShapedRecipeData recipe = (EntryDeclaration.ShapedRecipeData) data.getFirst();
        assertEquals(ResourceLocation.fromNamespaceAndPath("testmod", "ruby_block"), recipe.id());
        assertEquals(List.of("###", "###", "###"), recipe.pattern());
        assertEquals("#", recipe.key().keySet().iterator().next().toString());
        assertEquals("testmod:ruby", recipe.key().get('#'));
    }

    @Test
    void rejectsInvalidShapedRecipes() {
        assertThrows(AnnoLibException.class, () -> EntryDeclaration.RecipeData.from(
                InvalidShapedWidth.class.getAnnotation(ShapedRecipe.class), null,
                "testmod", "bad", "test"));
        assertThrows(AnnoLibException.class, () -> EntryDeclaration.RecipeData.from(
                InvalidShapedSymbol.class.getAnnotation(ShapedRecipe.class), null,
                "testmod", "bad", "test"));
        assertThrows(AnnoLibException.class, () -> EntryDeclaration.RecipeData.from(
                InvalidShapedCount.class.getAnnotation(ShapedRecipe.class), null,
                "testmod", "bad", "test"));
    }

    @Test
    void parsesShapelessRecipe() {
        ShapelessRecipe annotation = ValidShapeless.class.getAnnotation(ShapelessRecipe.class);
        List<EntryDeclaration.RecipeData> data = EntryDeclaration.RecipeData.from(null, annotation,
                "testmod", "ruby", "test");

        EntryDeclaration.ShapelessRecipeData recipe = (EntryDeclaration.ShapelessRecipeData) data.getFirst();
        assertEquals(ResourceLocation.fromNamespaceAndPath("testmod", "ruby"), recipe.result());
        assertEquals(List.of("testmod:ruby_block"), recipe.ingredients());
        assertEquals(9, recipe.count());
    }

    @Test
    void rejectsInvalidShapelessRecipe() {
        assertThrows(AnnoLibException.class, () -> EntryDeclaration.RecipeData.from(
                null, EmptyShapeless.class.getAnnotation(ShapelessRecipe.class),
                "testmod", "bad", "test"));
    }

    @Test
    void parsesTagsForBothTypes() {
        List<EntryDeclaration.TagData> tags = EntryDeclaration.TagData.from(
                ValidTags.class.getAnnotation(Tag.class), "test");

        assertEquals(List.of(
                new EntryDeclaration.TagData(TagType.ITEM, "c:gems/ruby"),
                new EntryDeclaration.TagData(TagType.BLOCK, "c:gems/ruby")
        ), tags);
        assertThrows(AnnoLibException.class, () -> EntryDeclaration.TagData.from(
                InvalidTag.class.getAnnotation(Tag.class), "test"));
    }

    @Test
    void parsesSpawnEggData() {
        EntryDeclaration.SpawnEggData data = EntryDeclaration.SpawnEggData.from(
                ValidSpawnEgg.class.getAnnotation(SpawnEgg.class), "testmod", "ruby_cow", "test");

        assertEquals(ResourceLocation.fromNamespaceAndPath("testmod", "ruby_cow_spawn_egg"), data.id());
        assertEquals(0x8B0000, data.background());
        assertEquals("testmod:main", data.tabId("testmod").toString());
    }

    @Test
    void parsesModelAndTranslationDefaults() {
        EntryDeclaration.ModelData model = EntryDeclaration.ModelData.from(null);
        assertEquals(ModelType.CUBE_ALL, model.type());
        assertEquals("Ruby Sword", EntryDeclaration.TranslationData.from(null, "ruby_sword").en());
    }

    @Test
    void parsesCookingAndStonecuttingRecipes() {
        ScannedRecipe.Cooking smelting = (ScannedRecipe.Cooking) ScannedRecipe.cooking(
                ValidCooking.class.getAnnotation(CookingRecipe.class), "testmod", "test");
        assertEquals(ResourceLocation.fromNamespaceAndPath("testmod", "redstone_from_ruby_smelting"),
                smelting.id());
        assertEquals(ResourceLocation.fromNamespaceAndPath("minecraft", "redstone"), smelting.result());
        assertEquals("testmod:ruby", smelting.input());
        assertEquals(200, smelting.cookingTime());
        assertEquals(0.7F, smelting.experience());
        assertEquals(CookingRecipe.Type.SMELTING, smelting.type());

        ScannedRecipe.Cooking campfire = (ScannedRecipe.Cooking) ScannedRecipe.cooking(
                CampfireCooking.class.getAnnotation(CookingRecipe.class), "testmod", "test");
        assertEquals(600, campfire.cookingTime());

        ScannedRecipe.Stonecutting stonecutting = (ScannedRecipe.Stonecutting) ScannedRecipe.stonecutting(
                ValidStonecutting.class.getAnnotation(StonecuttingRecipe.class), "testmod", "test");
        assertEquals(ResourceLocation.fromNamespaceAndPath("testmod",
                "ruby_slab_from_ruby_block_stonecutting"), stonecutting.id());
        assertEquals(2, stonecutting.count());
    }

    @Test
    void rejectsInvalidCookingAndStonecuttingRecipes() {
        assertThrows(AnnoLibException.class, () -> ScannedRecipe.cooking(
                EmptyCookingInput.class.getAnnotation(CookingRecipe.class), "testmod", "test"));
        assertThrows(AnnoLibException.class, () -> ScannedRecipe.cooking(
                EmptyCookingResult.class.getAnnotation(CookingRecipe.class), "testmod", "test"));
        assertThrows(AnnoLibException.class, () -> ScannedRecipe.cooking(
                InvalidCookingCount.class.getAnnotation(CookingRecipe.class), "testmod", "test"));
        assertThrows(AnnoLibException.class, () -> ScannedRecipe.cooking(
                InvalidCookingExperience.class.getAnnotation(CookingRecipe.class), "testmod", "test"));
        assertThrows(AnnoLibException.class, () -> ScannedRecipe.stonecutting(
                InvalidStonecuttingCount.class.getAnnotation(StonecuttingRecipe.class), "testmod", "test"));
    }

    @Test
    void parsesArbitraryLangFallbacks() {
        EntryDeclaration.TranslationData data = EntryDeclaration.TranslationData.from(
                "", "", new String[]{"ja_jp=マナ", "zh_cn=魔力"}, "mana");
        assertEquals("Mana", data.en());
        assertEquals("魔力", data.zhCn());
        assertTrue(data.others().containsKey("ja_jp"));

        assertThrows(AnnoLibException.class, () -> EntryDeclaration.TranslationData.from(
                "", "", new String[]{"bad locale=text"}, "mana"));
    }

    @Test
    void readsLangAnnotationEntries() {
        Lang lang = ValidLang.class.getAnnotation(Lang.class);
        assertEquals(1, lang.entries().length);
        assertEquals("tooltip.testmod.mana", lang.entries()[0].key());
        assertEquals("魔力", lang.entries()[0].zhCn());
    }

    @Test
    void validatesDataMapRanges() {
        assertEquals(1600, EntryDeclaration.FuelData.from(
                ValidFuel.class.getAnnotation(Fuel.class), "test").burnTime());
        assertThrows(AnnoLibException.class, () -> EntryDeclaration.FuelData.from(
                InvalidFuel.class.getAnnotation(Fuel.class), "test"));

        assertEquals(0.5F, EntryDeclaration.CompostableData.from(
                ValidCompostable.class.getAnnotation(Compostable.class), "test").chance());
        assertThrows(AnnoLibException.class, () -> EntryDeclaration.CompostableData.from(
                InvalidCompostable.class.getAnnotation(Compostable.class), "test"));

        assertEquals(5, EntryDeclaration.FlammableData.from(
                ValidFlammable.class.getAnnotation(Flammable.class), "test").encouragement());
        assertThrows(AnnoLibException.class, () -> EntryDeclaration.FlammableData.from(
                InvalidFlammable.class.getAnnotation(Flammable.class), "test"));
        assertNull(EntryDeclaration.FlammableData.from(null, "test"));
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

    @CookingRecipe(input = "testmod:ruby", result = "minecraft:redstone", experience = 0.7F)
    private static final class ValidCooking {
    }

    @CookingRecipe(type = CookingRecipe.Type.CAMPFIRE, input = "testmod:ruby_apple",
            result = "minecraft:apple")
    private static final class CampfireCooking {
    }

    @CookingRecipe(input = "", result = "minecraft:redstone")
    private static final class EmptyCookingInput {
    }

    @CookingRecipe(input = "testmod:ruby", result = "")
    private static final class EmptyCookingResult {
    }

    @CookingRecipe(input = "testmod:ruby", result = "minecraft:redstone", count = 0)
    private static final class InvalidCookingCount {
    }

    @CookingRecipe(input = "testmod:ruby", result = "minecraft:redstone", experience = 2.0F)
    private static final class InvalidCookingExperience {
    }

    @StonecuttingRecipe(input = "testmod:ruby_block", result = "testmod:ruby_slab", count = 2)
    private static final class ValidStonecutting {
    }

    @StonecuttingRecipe(input = "testmod:ruby_block", result = "testmod:ruby_slab", count = 100)
    private static final class InvalidStonecuttingCount {
    }

    @Lang(entries = {
            @Lang.Entry(key = "tooltip.testmod.mana", en = "Mana", zhCn = "魔力")
    })
    private static final class ValidLang {
    }
}
