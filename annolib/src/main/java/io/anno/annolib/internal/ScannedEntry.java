package io.anno.annolib.internal;

import io.anno.annolib.api.EntryFactory;
import io.anno.annolib.api.RegistryType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.List;

/**
 * Mutable runtime state for one scanned entry. Immutable scan metadata lives in
 * {@link EntryDeclaration}; this class adds the registered value and the
 * generated BlockItem/spawn egg references.
 */
public final class ScannedEntry {
    private final EntryDeclaration declaration;

    private RegistryType registryType;
    private Object value;
    private Item blockItemValue;
    private Item spawnEggItem;

    public ScannedEntry(EntryDeclaration declaration) {
        this.declaration = declaration;
    }

    public EntryDeclaration declaration() {
        return declaration;
    }

    public String ownerModId() {
        return declaration.ownerModId();
    }

    public boolean isField() {
        return declaration.isField();
    }

    public Class<?> annotatedClass() {
        return declaration.annotatedClass();
    }

    public String className() {
        return declaration.className();
    }

    public String memberName() {
        return declaration.memberName();
    }

    public String path() {
        return declaration.path();
    }

    public String namespace() {
        return declaration.namespace();
    }

    public Class<?> declaredType() {
        return declaration.declaredType();
    }

    public String explicitRegistry() {
        return declaration.explicitRegistry();
    }

    public Class<?> explicitType() {
        return declaration.explicitType();
    }

    public String tab() {
        return declaration.tab();
    }

    public boolean blockItem() {
        return declaration.blockItem();
    }

    public Class<? extends EntryFactory> factoryClass() {
        return declaration.factoryClass();
    }

    public EntryDeclaration.ModelData model() {
        return declaration.model();
    }

    public EntryDeclaration.TextureData texture() {
        return declaration.texture();
    }

    public EntryDeclaration.AnimatedTextureData animatedTexture() {
        return declaration.animatedTexture();
    }

    public EntryDeclaration.TranslationData translation() {
        return declaration.translation();
    }

    public List<EntryDeclaration.TagData> tags() {
        return declaration.tags();
    }

    public List<EntryDeclaration.RecipeData> recipes() {
        return declaration.recipes();
    }

    public EntryDeclaration.SpawnEggData spawnEgg() {
        return declaration.spawnEgg();
    }

    public EntryDeclaration.FuelData fuel() {
        return declaration.fuel();
    }

    public EntryDeclaration.CompostableData compostable() {
        return declaration.compostable();
    }

    public EntryDeclaration.FlammableData flammable() {
        return declaration.flammable();
    }

    public ResourceLocation id() {
        return declaration.id();
    }

    public ResourceLocation tabId() {
        return declaration.tabId();
    }

    public String translationKey() {
        if (registryType == null) {
            throw new IllegalStateException("Registry type has not been resolved for " + source());
        }
        return registryType.translationKey(namespace(), path());
    }

    public String source() {
        return declaration.source();
    }

    public String idString() {
        return declaration.idString();
    }

    public Item spawnEggItem() {
        return spawnEggItem;
    }

    public void setSpawnEggItem(Item spawnEggItem) {
        this.spawnEggItem = spawnEggItem;
    }

    public RegistryType registryType() {
        return registryType;
    }

    public void setRegistryType(RegistryType registryType) {
        this.registryType = registryType;
    }

    public Object value() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public Item blockItemValue() {
        return blockItemValue;
    }

    public void setBlockItemValue(Item blockItemValue) {
        this.blockItemValue = blockItemValue;
    }

    @Override
    public String toString() {
        return idString() + " (" + source() + ")";
    }
}
