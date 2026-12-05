package io.anno.annolib.datagen;

import io.anno.annolib.AnnoLib;
import io.anno.annolib.api.ModelType;
import io.anno.annolib.internal.AnnoLibException;
import io.anno.annolib.internal.ScannedEntry;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.List;

/**
 * Generates blockstates and block models for annotated blocks.
 */
final class AnnoBlockStateProvider extends BlockStateProvider {
    private final String modId;
    private final List<ScannedEntry> entries;
    private final ExistingFileHelper existing;

    AnnoBlockStateProvider(PackOutput output, String modid, ExistingFileHelper existing,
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
            ResourceLocation texture = ModelSupport.resolveTexture(entry, "block");
            if (!ModelSupport.textureWillBeGenerated(entry)
                    && !ModelSupport.textureExists(existing, texture)) {
                AnnoLib.LOGGER.warn("[AnnoLib] Skipping block model for {}: texture {} not found", id, texture);
                continue;
            }

            ResourceLocation blockModelPath = ModelSupport.modelPath(id, "block");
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
                ResourceLocation itemModelPath = ModelSupport.modelPath(id, "item");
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
