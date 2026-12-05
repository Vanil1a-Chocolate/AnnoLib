package io.anno.annolib.datagen;

import io.anno.annolib.AnnoLib;
import io.anno.annolib.api.Tag;
import io.anno.annolib.api.TagType;
import io.anno.annolib.internal.AnnoLibException;
import io.anno.annolib.internal.EntryDeclaration;
import io.anno.annolib.internal.ScanResult;
import io.anno.annolib.internal.ScannedEntry;
import io.anno.annolib.internal.ScannedLang;
import io.anno.annolib.internal.ScannedRecipe;
import io.anno.annolib.internal.ScannedTab;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationScan;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.lang.annotation.ElementType;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Datagen facade for AnnoLib. The individual providers live in their own
 * classes under this package.
 */
public final class AnnoLibDatagen {
    private AnnoLibDatagen() {
    }

    public static void onGatherData(GatherDataEvent event) {
        String modId = event.getModContainer().getModId();
        if (!event.getMods().contains(modId)) {
            return;
        }

        ScanResult scan = AnnoLib.scanResult();
        List<ScannedEntry> entries = scan.entries().stream()
                .filter(entry -> entry.namespace().equals(modId) && entry.value() != null)
                .toList();
        List<ScannedTab> tabs = scan.tabs().stream()
                .filter(tab -> tab.id().getNamespace().equals(modId))
                .toList();
        List<ScannedLang> langs = scan.langs().stream()
                .filter(lang -> lang.ownerModId().equals(modId))
                .toList();
        List<ScannedRecipe> recipes = scan.recipes().stream()
                .filter(recipe -> recipe.ownerModId().equals(modId))
                .toList();
        if (entries.isEmpty() && tabs.isEmpty() && langs.isEmpty() && recipes.isEmpty()) {
            return;
        }

        PackOutput output = event.getGenerator().getPackOutput();
        ExistingFileHelper existing = event.getExistingFileHelper();

        if (event.includeServer()) {
            addTags(event, output, modId, entries, existing);
            addRecipes(event, output, entries, recipes);
            addDataMaps(event, output, modId, entries);
        }
        if (event.includeClient()) {
            addTextures(event, output, modId, entries, existing);
            addLanguages(event, output, modId, entries, tabs, langs);
            addModels(event, output, modId, entries, existing);
        }
    }

    private static void addRecipes(GatherDataEvent event, PackOutput output,
                                   List<ScannedEntry> entries, List<ScannedRecipe> standalone) {
        List<ScannedEntry> recipeEntries = entries.stream()
                .filter(entry -> !entry.recipes().isEmpty())
                .toList();
        if (recipeEntries.isEmpty() && standalone.isEmpty()) {
            return;
        }
        event.addProvider(new AnnoRecipeProvider(
                output, event.getLookupProvider(), recipeEntries, standalone));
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
                        for (EntryDeclaration.TagData tag : entry.tags()) {
                            if (tag.type() == TagType.BLOCK) {
                                tag(BlockTags.create(DatagenSupport.resolveTagId(entry, tag.id()))).add(block);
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
                        Item item = DatagenSupport.itemForTag(entry);
                        if (item == null) {
                            continue;
                        }
                        for (EntryDeclaration.TagData tag : entry.tags()) {
                            if (tag.type() == TagType.ITEM) {
                                tag(ItemTags.create(DatagenSupport.resolveTagId(entry, tag.id()))).add(item);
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
                    tags.add(DatagenSupport.resolveTagId(modId, raw));
                }
                if (tags.isEmpty()) {
                    throw new AnnoLibException("@Tag has no tag ids on " + hit.source());
                }

                List<ResourceLocation> targets = new ArrayList<>();
                for (String raw : annotation.targets()) {
                    if (raw == null || raw.isBlank()) {
                        continue;
                    }
                    targets.add(DatagenSupport.resolveTargetId(modId, raw, hit.source()));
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

    private static void addLanguages(GatherDataEvent event, PackOutput output, String modId,
                                     List<ScannedEntry> entries, List<ScannedTab> tabs,
                                     List<ScannedLang> langs) {
        Map<String, Map<String, String>> byLocale = new LinkedHashMap<>();
        byLocale.put("en_us", new LinkedHashMap<>());

        for (ScannedEntry entry : entries) {
            String key = entry.translationKey();
            DatagenSupport.put(byLocale, "en_us", key, entry.translation().en());
            DatagenSupport.put(byLocale, "zh_cn", key, entry.translation().zhCn());
            entry.translation().others().forEach(
                    (locale, text) -> DatagenSupport.put(byLocale, locale, key, text));

            if (entry.spawnEggItem() != null) {
                String eggKey = entry.spawnEggItem().getDescriptionId();
                DatagenSupport.put(byLocale, "en_us", eggKey, entry.translation().en() + " Spawn Egg");
                if (!entry.translation().zhCn().isEmpty()) {
                    DatagenSupport.put(byLocale, "zh_cn", eggKey, entry.translation().zhCn() + "刷怪蛋");
                }
            }
        }
        for (ScannedTab tab : tabs) {
            String key = tab.translationKey();
            DatagenSupport.put(byLocale, "en_us", key, tab.translation().en());
            DatagenSupport.put(byLocale, "zh_cn", key, tab.translation().zhCn());
            tab.translation().others().forEach(
                    (locale, text) -> DatagenSupport.put(byLocale, locale, key, text));
        }
        for (ScannedLang lang : langs) {
            DatagenSupport.put(byLocale, "en_us", lang.key(), lang.translation().en());
            DatagenSupport.put(byLocale, "zh_cn", lang.key(), lang.translation().zhCn());
            lang.translation().others().forEach(
                    (locale, text) -> DatagenSupport.put(byLocale, locale, lang.key(), text));
        }

        byLocale.forEach((locale, values) -> {
            if (!values.isEmpty()) {
                event.addProvider(new AnnoLanguageProvider(output, modId, locale, values));
            }
        });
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

    private static boolean isRegistry(ScannedEntry entry, ResourceKey<?> key) {
        return entry.registryType() != null
                && entry.registryType().registryKey().location().equals(key.location());
    }
}
