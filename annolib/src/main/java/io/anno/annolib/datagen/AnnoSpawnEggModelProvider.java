package io.anno.annolib.datagen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.List;

/**
 * Generates spawn egg item models.
 */
final class AnnoSpawnEggModelProvider extends ItemModelProvider {
    private final String modId;
    private final List<Item> items;

    AnnoSpawnEggModelProvider(PackOutput output, String modid, ExistingFileHelper existing,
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
