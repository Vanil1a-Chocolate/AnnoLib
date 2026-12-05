package io.anno.annolib.datagen;

import io.anno.annolib.internal.ScannedEntry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Generates NeoForge fuel and compost data maps.
 */
final class AnnoDataMapProvider extends DataMapProvider {
    private final String modId;
    private final List<ScannedEntry> entries;

    AnnoDataMapProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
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
            Item item = DatagenSupport.itemForDataMap(entry);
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
