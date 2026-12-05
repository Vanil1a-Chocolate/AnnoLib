package io.anno.annolib.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.common.hash.Hashing;
import io.anno.annolib.AnnoLib;
import io.anno.annolib.api.CookingRecipe;
import io.anno.annolib.api.ModelType;
import io.anno.annolib.api.Tag;
import io.anno.annolib.api.TagType;
import io.anno.annolib.internal.AnnoLibException;
import io.anno.annolib.internal.ScannedEntry;
import io.anno.annolib.internal.ScannedLang;
import io.anno.annolib.internal.ScannedRecipe;
import io.anno.annolib.internal.ScannedTab;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationScan;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Reader;
import java.lang.annotation.ElementType;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import javax.imageio.ImageIO;

/**
 * Generates language files, item models and block models for annotated entries.
 */
public final class AnnoLibData {
    private AnnoLibData() {
    }

    public static void onGatherData(GatherDataEvent event) {
        String modId = event.getModContainer().getModId();
        if (!event.getMods().contains(modId)) {
            return;
        }

        List<ScannedEntry> entries = AnnoLib.allEntries().stream()
                .filter(entry -> entry.namespace().equals(modId) && entry.value() != null)
                .toList();
        List<ScannedTab> tabs = AnnoLib.allTabs().stream()
                .filter(tab -> tab.id().getNamespace().equals(modId))
                .toList();
        List<ScannedLang> langs = AnnoLib.allLangs().stream()
                .filter(lang -> lang.ownerModId().equals(modId))
                .toList();
        List<ScannedRecipe> recipes = AnnoLib.allRecipes().stream()
                .filter(recipe -> recipe.ownerModId().equals(modId))
                .toList();
        if (entries.isEmpty() && tabs.isEmpty() && langs.isEmpty() && recipes.isEmpty()) {
            return;
        }

        PackOutput output = event.getGenerator().getPackOutput();
        ExistingFileHelper existing = event.getExistingFileHelper();

        if (event.includeServer()) {
            addTags(event, output, modId, entries, existing);
            addRecipes(event, output, modId, entries, recipes);
            addDataMaps(event, output, modId, entries);
        }
        if (event.includeClient()) {
            addTextures(event, output, modId, entries, existing);
            addLanguages(event, output, modId, entries, tabs, langs);
            addModels(event, output, modId, entries, existing);
        }
    }

    private static void addRecipes(GatherDataEvent event, PackOutput output, String modId,
                                   List<ScannedEntry> entries, List<ScannedRecipe> standalone) {
        List<ScannedEntry> recipeEntries = entries.stream()
                .filter(entry -> !entry.recipes().isEmpty())
                .toList();
        if (recipeEntries.isEmpty() && standalone.isEmpty()) {
            return;
        }
        event.addProvider(new AnnoRecipeProvider(output, event.getLookupProvider(), modId, recipeEntries, standalone));
    }

    private static void addTextures(GatherDataEvent event, PackOutput output, String modId,
                                    List<ScannedEntry> entries, ExistingFileHelper existing) {
        List<ScannedEntry> textureEntries = entries.stream()
                .filter(entry -> entry.texture() != null || entry.animatedTexture() != null)
                .toList();
        if (textureEntries.isEmpty()) {
            return;
        }
        event.addProvider(new AnnoTextureProvider(output, modId, textureEntries, existing));
    }

    private static void addDataMaps(GatherDataEvent event, PackOutput output, String modId,
                                    List<ScannedEntry> entries) {
        List<ScannedEntry> dataEntries = entries.stream()
                .filter(entry -> entry.fuel() != null || entry.compostable() != null)
                .toList();
        if (dataEntries.isEmpty()) {
            return;
        }
        event.addProvider(new AnnoDataMapProvider(output, event.getLookupProvider(), modId, dataEntries));
    }

    private static void addTags(GatherDataEvent event, PackOutput output, String modId,
                                List<ScannedEntry> entries, ExistingFileHelper existing) {
        List<ScannedEntry> blockEntries = entries.stream()
                .filter(entry -> entry.tags().stream().anyMatch(tag -> tag.type() == TagType.BLOCK))
                .toList();
        List<ScannedEntry> itemEntries = entries.stream()
                .filter(entry -> entry.tags().stream().anyMatch(tag -> tag.type() == TagType.ITEM))
                .toList();
        List<StandaloneTagData> standalone = collectStandaloneTags(modId);

        boolean hasBlockTags = !blockEntries.isEmpty()
                || standalone.stream().anyMatch(tag -> tag.type() == TagType.BLOCK);
        boolean hasItemTags = !itemEntries.isEmpty()
                || standalone.stream().anyMatch(tag -> tag.type() == TagType.ITEM);
        if (!hasBlockTags && !hasItemTags) {
            return;
        }

        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        if (hasBlockTags) {
            event.addProvider(new BlockTagsProvider(output, lookup, modId, existing) {
                @Override
                public String getName() {
                    return "AnnoLib Block Tags: " + modId;
                }

                @Override
                protected void addTags(HolderLookup.Provider provider) {
                    for (ScannedEntry entry : blockEntries) {
                        if (!(entry.value() instanceof Block block)) {
                            AnnoLib.LOGGER.warn("[AnnoLib] Skipping block tags for {}: value is not a Block", entry);
                            continue;
                        }
                        for (ScannedEntry.TagData tag : entry.tags()) {
                            if (tag.type() == TagType.BLOCK) {
                                tag(BlockTags.create(resolveTagId(entry, tag.id()))).add(block);
                            }
                        }
                    }

                    for (StandaloneTagData tagData : standalone) {
                        if (tagData.type() != TagType.BLOCK) {
                            continue;
                        }
                        for (ResourceLocation target : tagData.targets()) {
                            Block block = BuiltInRegistries.BLOCK.get(target);
                            if (block == null || block == Blocks.AIR) {
                                AnnoLib.LOGGER.warn("[AnnoLib] Skipping block tag target {}: block is not registered",
                                        target);
                                continue;
                            }
                            for (ResourceLocation tagId : tagData.tags()) {
                                tag(BlockTags.create(tagId)).add(block);
                            }
                        }
                    }
                }
            });
        }

        if (hasItemTags) {
            event.addProvider(new ItemTagsProvider(output, lookup,
                    CompletableFuture.completedFuture(TagsProvider.TagLookup.<Block>empty()),
                    modId, existing) {
                @Override
                public String getName() {
                    return "AnnoLib Item Tags: " + modId;
                }

                @Override
                protected void addTags(HolderLookup.Provider provider) {
                    for (ScannedEntry entry : itemEntries) {
                        Item item = itemForTag(entry);
                        if (item == null) {
                            continue;
                        }
                        for (ScannedEntry.TagData tag : entry.tags()) {
                            if (tag.type() == TagType.ITEM) {
                                tag(ItemTags.create(resolveTagId(entry, tag.id()))).add(item);
                            }
                        }
                    }

                    for (StandaloneTagData tagData : standalone) {
                        if (tagData.type() != TagType.ITEM) {
                            continue;
                        }
                        for (ResourceLocation target : tagData.targets()) {
                            Item item = BuiltInRegistries.ITEM.get(target);
                            if (item == null || item == Items.AIR) {
                                AnnoLib.LOGGER.warn("[AnnoLib] Skipping item tag target {}: item is not registered",
                                        target);
                                continue;
                            }
                            for (ResourceLocation tagId : tagData.tags()) {
                                tag(ItemTags.create(tagId)).add(item);
                            }
                        }
                    }
                }
            });
        }
    }

    private static List<StandaloneTagData> collectStandaloneTags(String modId) {
        List<StandaloneTagData> result = new ArrayList<>();
        for (ElementType targetType : List.of(ElementType.TYPE, ElementType.FIELD)) {
            for (AnnotationHit hit : AnnotationScan.index().find(Tag.class, targetType)) {
                if (!modId.equals(hit.ownerModId())) {
                    continue;
                }
                Tag annotation = hit.readAnnotation(Tag.class);
                if (annotation == null || annotation.targets().length == 0) {
                    continue;
                }

                List<ResourceLocation> tags = new ArrayList<>();
                for (String raw : annotation.value()) {
                    if (raw == null || raw.isBlank()) {
                        continue;
                    }
                    tags.add(resolveTagId(modId, raw));
                }
                if (tags.isEmpty()) {
                    throw new AnnoLibException("@Tag has no tag ids on " + hit.source());
                }

                List<ResourceLocation> targets = new ArrayList<>();
                for (String raw : annotation.targets()) {
                    if (raw == null || raw.isBlank()) {
                        continue;
                    }
                    targets.add(resolveTargetId(modId, raw, hit.source()));
                }
                if (targets.isEmpty()) {
                    continue;
                }

                for (TagType type : annotation.type()) {
                    result.add(new StandaloneTagData(type, List.copyOf(tags), List.copyOf(targets),
                            hit.source()));
                }
            }
        }
        return List.copyOf(result);
    }

    private record StandaloneTagData(
            TagType type,
            List<ResourceLocation> tags,
            List<ResourceLocation> targets,
            String source
    ) {
    }

    private static ResourceLocation resolveTargetId(String namespace, String raw, String source) {
        String value = raw.trim();
        try {
            return value.contains(":")
                    ? ResourceLocation.parse(value)
                    : ResourceLocation.fromNamespaceAndPath(namespace, value);
        } catch (Exception e) {
            throw new AnnoLibException("Invalid @Tag target \"" + raw + "\" on " + source, e);
        }
    }

    private static final class AnnoRecipeProvider extends RecipeProvider {
        private final String modId;
        private final List<ScannedEntry> entries;
        private final List<ScannedRecipe> standalone;
        private final Set<ResourceLocation> seen = new HashSet<>();

        private AnnoRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                   String modId, List<ScannedEntry> entries,
                                   List<ScannedRecipe> standalone) {
            super(output, registries);
            this.modId = modId;
            this.entries = entries;
            this.standalone = standalone;
        }

        @Override
        protected void buildRecipes(RecipeOutput output) {
            for (ScannedEntry entry : entries) {
                for (ScannedEntry.RecipeData recipe : entry.recipes()) {
                    if (!markSeen(recipe.id(), entry.source())) {
                        continue;
                    }
                    Item result = BuiltInRegistries.ITEM.get(recipe.result());
                    if (result == Items.AIR) {
                        AnnoLib.LOGGER.warn("[AnnoLib] Skipping recipe {}: result item {} is not registered",
                                recipe.id(), recipe.result());
                        continue;
                    }
                    if (recipe instanceof ScannedEntry.ShapedRecipeData shaped) {
                        buildShaped(output, shaped, result);
                    } else if (recipe instanceof ScannedEntry.ShapelessRecipeData shapeless) {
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

        private void buildShaped(RecipeOutput output, ScannedEntry.ShapedRecipeData recipe, Item result) {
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

        private void buildShapeless(RecipeOutput output, ScannedEntry.ShapelessRecipeData recipe, Item result) {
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

    private static Item itemForDataMap(ScannedEntry entry) {
        if (entry.value() instanceof Item item) {
            return item;
        }
        if (entry.value() instanceof Block) {
            Item item = entry.blockItemValue();
            if (item == null) {
                AnnoLib.LOGGER.warn("[AnnoLib] Skipping data map entry for {}: blockItem is disabled", entry);
            }
            return item;
        }
        AnnoLib.LOGGER.warn("[AnnoLib] Skipping data map entry for {}: value is not an Item or Block", entry);
        return null;
    }

    private static Item itemForTag(ScannedEntry entry) {
        if (entry.value() instanceof Item item) {
            return item;
        }
        if (entry.value() instanceof Block) {
            Item item = entry.blockItemValue();
            if (item == null) {
                AnnoLib.LOGGER.warn("[AnnoLib] Skipping item tags for {}: blockItem is disabled", entry);
            }
            return item;
        }
        AnnoLib.LOGGER.warn("[AnnoLib] Skipping item tags for {}: value is not an Item or Block", entry);
        return null;
    }

    private static ResourceLocation resolveTagId(ScannedEntry entry, String raw) {
        return resolveTagId(entry.namespace(), raw);
    }

    private static ResourceLocation resolveTagId(String namespace, String raw) {
        String value = raw.trim();
        try {
            return value.contains(":")
                    ? ResourceLocation.parse(value)
                    : ResourceLocation.fromNamespaceAndPath(namespace, value);
        } catch (Exception e) {
            throw new AnnoLibException("Invalid tag id \"" + raw + "\"", e);
        }
    }

    private static void addLanguages(GatherDataEvent event, PackOutput output, String modId,
                                     List<ScannedEntry> entries, List<ScannedTab> tabs,
                                     List<ScannedLang> langs) {
        Map<String, Map<String, String>> byLocale = new LinkedHashMap<>();
        byLocale.put("en_us", new LinkedHashMap<>());

        for (ScannedEntry entry : entries) {
            String key = entry.translationKey();
            put(byLocale, "en_us", key, entry.translation().en());
            put(byLocale, "zh_cn", key, entry.translation().zhCn());
            entry.translation().others().forEach((locale, text) -> put(byLocale, locale, key, text));

            if (entry.spawnEggItem() != null) {
                String eggKey = entry.spawnEggItem().getDescriptionId();
                put(byLocale, "en_us", eggKey, entry.translation().en() + " Spawn Egg");
                if (!entry.translation().zhCn().isEmpty()) {
                    put(byLocale, "zh_cn", eggKey, entry.translation().zhCn() + "刷怪蛋");
                }
            }
        }
        for (ScannedTab tab : tabs) {
            String key = tab.translationKey();
            put(byLocale, "en_us", key, tab.translation().en());
            put(byLocale, "zh_cn", key, tab.translation().zhCn());
            tab.translation().others().forEach((locale, text) -> put(byLocale, locale, key, text));
        }
        for (ScannedLang lang : langs) {
            put(byLocale, "en_us", lang.key(), lang.translation().en());
            put(byLocale, "zh_cn", lang.key(), lang.translation().zhCn());
            lang.translation().others().forEach((locale, text) -> put(byLocale, locale, lang.key(), text));
        }

        byLocale.forEach((locale, values) -> {
            if (!values.isEmpty()) {
                event.addProvider(new AnnoLanguageProvider(output, modId, locale, values));
            }
        });
    }

    private static void put(Map<String, Map<String, String>> byLocale, String locale, String key, String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        byLocale.computeIfAbsent(locale, ignored -> new LinkedHashMap<>()).put(key, value);
    }

    private static void addModels(GatherDataEvent event, PackOutput output, String modId,
                                  List<ScannedEntry> entries, ExistingFileHelper existing) {
        List<ScannedEntry> items = entries.stream()
                .filter(entry -> isRegistry(entry, Registries.ITEM) && entry.model().generate())
                .toList();
        List<ScannedEntry> blocks = entries.stream()
                .filter(entry -> isRegistry(entry, Registries.BLOCK) && entry.model().generate())
                .toList();

        if (!items.isEmpty()) {
            event.addProvider(new AnnoItemModelProvider(output, modId, existing, items));
        }
        if (!blocks.isEmpty()) {
            event.addProvider(new AnnoBlockStateProvider(output, modId, existing, blocks));
        }

        List<Item> spawnEggs = entries.stream()
                .map(ScannedEntry::spawnEggItem)
                .filter(Objects::nonNull)
                .toList();
        if (!spawnEggs.isEmpty()) {
            event.addProvider(new AnnoSpawnEggModelProvider(output, modId, existing, spawnEggs));
        }
    }

    private static boolean isRegistry(ScannedEntry entry, net.minecraft.resources.ResourceKey<?> key) {
        return entry.registryType() != null
                && entry.registryType().registryKey().location().equals(key.location());
    }

    static ResourceLocation resolveTexture(ScannedEntry entry, String folder) {
        String raw = entry.model().texture();
        if (raw == null || raw.isBlank()) {
            if (entry.texture() != null) {
                return entry.texture().target();
            }
            if (entry.animatedTexture() != null) {
                return entry.animatedTexture().target();
            }
            return ResourceLocation.fromNamespaceAndPath(entry.namespace(), folder + "/" + entry.path());
        }
        if (raw.startsWith("textures/")) {
            raw = raw.substring("textures/".length());
        }
        if (raw.endsWith(".png")) {
            raw = raw.substring(0, raw.length() - ".png".length());
        }
        try {
            ResourceLocation location = raw.contains(":")
                    ? ResourceLocation.parse(raw)
                    : ResourceLocation.fromNamespaceAndPath(entry.namespace(), raw);
            if (!location.getPath().contains("/")) {
                location = ResourceLocation.fromNamespaceAndPath(location.getNamespace(), folder + "/" + location.getPath());
            }
            return location;
        } catch (Exception e) {
            throw new AnnoLibException("Invalid texture \"" + raw + "\" on " + entry.source(), e);
        }
    }

    private static boolean textureWillBeGenerated(ScannedEntry entry) {
        if (entry.texture() != null) {
            return true;
        }
        return entry.animatedTexture() != null && entry.animatedTexture().generatesTexture();
    }

    private static boolean textureExists(ExistingFileHelper existing, ResourceLocation texture) {
        return existing.exists(texture, PackType.CLIENT_RESOURCES, ".png", "textures");
    }

    private static ResourceLocation modelPath(ResourceLocation id, String folder) {
        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), folder + "/" + id.getPath());
    }

    private static final class AnnoTextureProvider implements DataProvider {
        private final String name;
        private final Path outputRoot;
        private final Path resourceRoot;
        private final List<ScannedEntry> entries;
        private final ExistingFileHelper existing;

        private AnnoTextureProvider(PackOutput output, String modId, List<ScannedEntry> entries,
                                    ExistingFileHelper existing) {
            this.name = "AnnoLib Textures: " + modId;
            this.outputRoot = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK);
            this.resourceRoot = findResourceRoot(output);
            this.entries = entries;
            this.existing = existing;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public CompletableFuture<?> run(CachedOutput cache) {
            try {
                for (ScannedEntry entry : entries) {
                    if (entry.texture() != null) {
                        writeStatic(entry, cache);
                    }
                    if (entry.animatedTexture() != null) {
                        writeAnimated(entry, cache);
                    }
                }
            } catch (IOException e) {
                throw new AnnoLibException("Failed to generate textures for " + name, e);
            }
            return CompletableFuture.completedFuture(null);
        }

        private void writeStatic(ScannedEntry entry, CachedOutput cache) throws IOException {
            ScannedEntry.TextureData texture = entry.texture();
            Path source = sourcePath(texture.source(), entry);
            byte[] bytes = Files.readAllBytes(source);
            assertPng(bytes, source, entry);
            write(targetPath(texture.target()), bytes, cache);
            existing.trackGenerated(texture.target(), PackType.CLIENT_RESOURCES, ".png", "textures");
        }

        private void writeAnimated(ScannedEntry entry, CachedOutput cache) throws IOException {
            ScannedEntry.AnimatedTextureData animated = entry.animatedTexture();
            Path target = targetPath(animated.target());
            if (!animated.frames().isEmpty()) {
                List<BufferedImage> frames = new ArrayList<>();
                for (String frame : animated.frames()) {
                    Path framePath = sourcePath(frame, entry);
                    BufferedImage image = ImageIO.read(framePath.toFile());
                    if (image == null) {
                        throw new AnnoLibException("Cannot read texture frame " + framePath
                                + " on " + entry.source());
                    }
                    frames.add(image);
                }

                int width = frames.getFirst().getWidth();
                int height = frames.getFirst().getHeight();
                if (width != height) {
                    throw new AnnoLibException("Animated texture frames must be square on " + entry.source());
                }
                for (BufferedImage frame : frames) {
                    if (frame.getWidth() != width || frame.getHeight() != height) {
                        throw new AnnoLibException("Animated texture frames must have the same size on "
                                + entry.source());
                    }
                }

                BufferedImage strip = new BufferedImage(width, height * frames.size(), BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = strip.createGraphics();
                try {
                    for (int i = 0; i < frames.size(); i++) {
                        graphics.drawImage(frames.get(i), 0, i * height, null);
                    }
                } finally {
                    graphics.dispose();
                }

                ByteArrayOutputStream out = new ByteArrayOutputStream();
                if (!ImageIO.write(strip, "png", out)) {
                    throw new AnnoLibException("Cannot encode animated texture for " + entry.source());
                }
                write(target, out.toByteArray(), cache);
                writeMcmeta(target, animated.frametime(), animated.interpolate(), frames.size(), cache);
                existing.trackGenerated(animated.target(), PackType.CLIENT_RESOURCES, ".png", "textures");
            } else if (!animated.strip().isEmpty()) {
                Path source = sourcePath(animated.strip(), entry);
                byte[] bytes = Files.readAllBytes(source);
                assertPng(bytes, source, entry);
                write(target, bytes, cache);
                writeMcmeta(target, animated.frametime(), animated.interpolate(), -1, cache);
                existing.trackGenerated(animated.target(), PackType.CLIENT_RESOURCES, ".png", "textures");
            } else {
                writeMcmeta(target, animated.frametime(), animated.interpolate(), -1, cache);
            }
        }

        private Path sourcePath(String raw, ScannedEntry entry) {
            String value = raw.replace('\\', '/');
            if (value.contains("..")) {
                throw new AnnoLibException("Texture source must not contain '..': \"" + raw
                        + "\" on " + entry.source());
            }
            Path direct = resourceRoot.resolve(value).normalize();
            if (Files.isRegularFile(direct)) {
                return direct;
            }
            Path parent = resourceRoot.getParent();
            Path animations = (parent == null ? resourceRoot : parent)
                    .resolve("animations").resolve(value).normalize();
            if (Files.isRegularFile(animations)) {
                return animations;
            }
            throw new AnnoLibException("Texture source not found: " + raw + " (tried "
                    + direct + " and " + animations + ") on " + entry.source());
        }

        private void writeMcmeta(Path target, int frametime, boolean interpolate,
                                 int frameCount, CachedOutput cache) throws IOException {
            JsonObject animation = new JsonObject();
            animation.addProperty("frametime", frametime);
            if (interpolate) {
                animation.addProperty("interpolate", true);
            }
            if (frameCount > 0) {
                JsonArray frames = new JsonArray();
                for (int i = 0; i < frameCount; i++) {
                    frames.add(i);
                }
                animation.add("frames", frames);
            }
            JsonObject root = new JsonObject();
            root.add("animation", animation);
            byte[] bytes = root.toString().getBytes(StandardCharsets.UTF_8);
            write(target.resolveSibling(target.getFileName() + ".mcmeta"), bytes, cache);
        }

        private void write(Path path, byte[] bytes, CachedOutput cache) throws IOException {
            cache.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
        }

        private static void assertPng(byte[] bytes, Path path, ScannedEntry entry) {
            if (bytes.length < 8
                    || (bytes[0] & 0xFF) != 0x89
                    || bytes[1] != 'P' || bytes[2] != 'N' || bytes[3] != 'G') {
                throw new AnnoLibException("Texture source is not a PNG: " + path + " on " + entry.source());
            }
        }

        private Path targetPath(ResourceLocation target) {
            return outputRoot.resolve(target.getNamespace())
                    .resolve("textures")
                    .resolve(target.getPath() + ".png");
        }

        private static Path findResourceRoot(PackOutput output) {
            Path generated = output.getOutputFolder();
            if (generated != null) {
                Path src = generated.getParent() == null ? null : generated.getParent().getParent();
                if (src != null) {
                    Path candidate = src.resolve("main/resources");
                    if (Files.isDirectory(candidate)) {
                        return candidate;
                    }
                }
            }
            Path fallback = Path.of("src/main/resources");
            if (Files.isDirectory(fallback)) {
                return fallback;
            }
            return generated != null ? generated : fallback;
        }
    }

    /**
     * Merges AnnoLib's translations with the file produced by the owning mod's
     * own language provider. The AnnoLib listener runs at LOWEST priority so it
     * sees the other provider's output first; keys not owned by AnnoLib are kept.
     */
    private static final class AnnoLanguageProvider implements DataProvider {
        private final String name;
        private final Path path;
        private final Map<String, String> values;

        private AnnoLanguageProvider(PackOutput output, String modid, String locale, Map<String, String> values) {
            this.name = "AnnoLib Languages: " + locale + " for mod: " + modid;
            this.path = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK)
                    .resolve(modid).resolve("lang").resolve(locale + ".json");
            this.values = values;
        }

        @Override
        public CompletableFuture<?> run(CachedOutput cache) {
            Map<String, String> merged = new TreeMap<>();
            if (Files.exists(path)) {
                try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                    JsonObject existing = JsonParser.parseReader(reader).getAsJsonObject();
                    existing.entrySet().forEach(entry -> {
                        if (entry.getValue().isJsonPrimitive()) {
                            merged.put(entry.getKey(), entry.getValue().getAsString());
                        }
                    });
                } catch (Exception e) {
                    AnnoLib.LOGGER.warn("[AnnoLib] Could not merge existing language file {}; it will be overwritten",
                            path, e);
                }
            }
            merged.putAll(values);

            JsonObject json = new JsonObject();
            merged.forEach(json::addProperty);
            return DataProvider.saveStable(cache, json, path);
        }

        @Override
        public String getName() {
            return name;
        }
    }

    private static final class AnnoDataMapProvider extends DataMapProvider {
        private final String modId;
        private final List<ScannedEntry> entries;

        private AnnoDataMapProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                                    String modId, List<ScannedEntry> entries) {
            super(output, lookup);
            this.modId = modId;
            this.entries = entries;
        }

        @Override
        protected void gather(HolderLookup.Provider provider) {
            var fuels = builder(NeoForgeDataMaps.FURNACE_FUELS);
            var compostables = builder(NeoForgeDataMaps.COMPOSTABLES);

            for (ScannedEntry entry : entries) {
                Item item = itemForDataMap(entry);
                if (item == null) {
                    continue;
                }
                if (entry.fuel() != null) {
                    fuels.add(BuiltInRegistries.ITEM.wrapAsHolder(item),
                            new FurnaceFuel(entry.fuel().burnTime()), false);
                }
                if (entry.compostable() != null) {
                    compostables.add(BuiltInRegistries.ITEM.wrapAsHolder(item),
                            new Compostable(entry.compostable().chance(), entry.compostable().villager()), false);
                }
            }
        }

        @Override
        public String getName() {
            return "AnnoLib Data Maps: " + modId;
        }
    }

    private static final class AnnoSpawnEggModelProvider extends ItemModelProvider {
        private final String modId;
        private final List<Item> items;

        private AnnoSpawnEggModelProvider(PackOutput output, String modid, ExistingFileHelper existing,
                                          List<Item> items) {
            super(output, modid, existing);
            this.modId = modid;
            this.items = items;
        }

        @Override
        public String getName() {
            return "AnnoLib Spawn Egg Models: " + modId;
        }

        @Override
        protected void registerModels() {
            for (Item item : items) {
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
                if (id == null) {
                    continue;
                }
                withExistingParent(id.toString(), mcLoc("item/template_spawn_egg"));
            }
        }
    }

    private static final class AnnoItemModelProvider extends ItemModelProvider {
        private final String modId;
        private final List<ScannedEntry> entries;
        private final ExistingFileHelper existing;

        private AnnoItemModelProvider(PackOutput output, String modid, ExistingFileHelper existing,
                                      List<ScannedEntry> entries) {
            super(output, modid, existing);
            this.modId = modid;
            this.entries = entries;
            this.existing = existing;
        }

        @Override
        public String getName() {
            return "AnnoLib Item Models: " + modId;
        }

        @Override
        protected void registerModels() {
            for (ScannedEntry entry : entries) {
                Item item = (Item) entry.value();
                ResourceLocation id = entry.id();

                if (item instanceof BlockItem blockItem) {
                    ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(blockItem.getBlock());
                    if (blockId == null) {
                        AnnoLib.LOGGER.warn("[AnnoLib] Skipping item model for {}: its BlockItem has no registered block",
                                id);
                        continue;
                    }
                    withExistingParent(modelPath(id, "item").toString(), modelPath(blockId, "block"));
                    continue;
                }

                ResourceLocation texture = resolveTexture(entry, "item");
                if (!textureWillBeGenerated(entry) && !textureExists(existing, texture)) {
                    AnnoLib.LOGGER.warn("[AnnoLib] Skipping item model for {}: texture {} not found", id, texture);
                    continue;
                }
                String parent = entry.model().handheld() ? "item/handheld" : "item/generated";
                getBuilder(modelPath(id, "item").toString())
                        .parent(new ModelFile.UncheckedModelFile(parent))
                        .texture("layer0", texture);
            }
        }
    }

    private static final class AnnoBlockStateProvider extends BlockStateProvider {
        private final String modId;
        private final List<ScannedEntry> entries;
        private final ExistingFileHelper existing;

        private AnnoBlockStateProvider(PackOutput output, String modid, ExistingFileHelper existing,
                                       List<ScannedEntry> entries) {
            super(output, modid, existing);
            this.modId = modid;
            this.entries = entries;
            this.existing = existing;
        }

        @Override
        public String getName() {
            return "AnnoLib Block States: " + modId;
        }

        @Override
        protected void registerStatesAndModels() {
            for (ScannedEntry entry : entries) {
                Block block = (Block) entry.value();
                ResourceLocation id = entry.id();
                ResourceLocation texture = resolveTexture(entry, "block");
                if (!textureWillBeGenerated(entry) && !textureExists(existing, texture)) {
                    AnnoLib.LOGGER.warn("[AnnoLib] Skipping block model for {}: texture {} not found", id, texture);
                    continue;
                }

                ResourceLocation blockModelPath = modelPath(id, "block");
                ModelType type = entry.model().type();
                switch (type) {
                    case CUBE_ALL -> {
                        ModelFile model = models().cubeAll(blockModelPath.toString(), texture);
                        simpleBlock(block, model);
                    }
                    case STAIRS -> {
                        if (!(block instanceof StairBlock stairs)) {
                            throw new AnnoLibException("@Model(type = STAIRS) requires a StairBlock: "
                                    + entry + " is " + block.getClass().getName());
                        }
                        stairsBlock(stairs, texture);
                    }
                    case SLAB -> {
                        if (!(block instanceof SlabBlock slab)) {
                            throw new AnnoLibException("@Model(type = SLAB) requires a SlabBlock: "
                                    + entry + " is " + block.getClass().getName());
                        }
                        String name = id.getPath();
                        ModelFile bottom = models().slab(name, texture, texture, texture);
                        ModelFile top = models().slabTop(name + "_top", texture, texture, texture);
                        ModelFile doubleSlab = models().cubeAll(name + "_double", texture);
                        slabBlock(slab, bottom, top, doubleSlab);
                    }
                    case FENCE -> {
                        if (!(block instanceof FenceBlock fence)) {
                            throw new AnnoLibException("@Model(type = FENCE) requires a FenceBlock: "
                                    + entry + " is " + block.getClass().getName());
                        }
                        fenceBlock(fence, texture);
                        models().fenceInventory(id.getPath() + "_inventory", texture);
                    }
                }

                if (entry.blockItem() && entry.blockItemValue() != null) {
                    ResourceLocation itemModelPath = modelPath(id, "item");
                    if (type == ModelType.FENCE) {
                        ResourceLocation inventoryModel = ResourceLocation.fromNamespaceAndPath(
                                id.getNamespace(), "block/" + id.getPath() + "_inventory");
                        itemModels().withExistingParent(itemModelPath.toString(), inventoryModel);
                    } else {
                        itemModels().withExistingParent(itemModelPath.toString(), blockModelPath);
                    }
                }
            }
        }
    }
}
