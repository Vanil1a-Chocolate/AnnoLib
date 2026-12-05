package io.anno.annolib.datagen;

import io.anno.annolib.AnnoLib;
import io.anno.annolib.internal.ScannedEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.List;

/**
 * Generates item models for annotated items.
 */
final class AnnoItemModelProvider extends ItemModelProvider {
    private final String modId;
    private final List<ScannedEntry> entries;
    private final ExistingFileHelper existing;

    AnnoItemModelProvider(PackOutput output, String modid, ExistingFileHelper existing,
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
                withExistingParent(ModelSupport.modelPath(id, "item").toString(),
                        ModelSupport.modelPath(blockId, "block"));
                continue;
            }

            ResourceLocation texture = ModelSupport.resolveTexture(entry, "item");
            if (!ModelSupport.textureWillBeGenerated(entry)
                    && !ModelSupport.textureExists(existing, texture)) {
                AnnoLib.LOGGER.warn("[AnnoLib] Skipping item model for {}: texture {} not found", id, texture);
                continue;
            }
            String parent = entry.model().handheld() ? "item/handheld" : "item/generated";
            getBuilder(ModelSupport.modelPath(id, "item").toString())
                    .parent(new ModelFile.UncheckedModelFile(parent))
                    .texture("layer0", texture);
        }
    }
}
