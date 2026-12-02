package io.anno.annolib.api;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Maps a registry value type (for example {@link Item}) to a registry key
 * (for example {@link Registries#ITEM}).
 *
 * <p>The common vanilla registries are registered by AnnoLib automatically.
 * Mods with custom registries can add their own mapping before registration:</p>
 *
 * <pre>{@code
 * RegistryType.register(MyThing.class, MyRegistries.MY_THING, "my_thing");
 * }</pre>
 *
 * <p>This must happen before the first {@code RegisterEvent}. A mod constructor
 * or a {@code NewRegistryEvent} listener is a good place.</p>
 */
public final class RegistryType {
    private static final Map<Class<?>, RegistryType> BY_CLASS = new LinkedHashMap<>();
    private static final Map<ResourceKey<? extends Registry<?>>, RegistryType> BY_KEY = new LinkedHashMap<>();

    static {
        register(Item.class, Registries.ITEM, "item");
        register(Block.class, Registries.BLOCK, "block");
        register(EntityType.class, Registries.ENTITY_TYPE, "entity");
        register(BlockEntityType.class, Registries.BLOCK_ENTITY_TYPE, "block_entity");
        register(MobEffect.class, Registries.MOB_EFFECT, "effect");
        register(SoundEvent.class, Registries.SOUND_EVENT, "sound");
        register(ParticleType.class, Registries.PARTICLE_TYPE, "particle");
        register(CreativeModeTab.class, Registries.CREATIVE_MODE_TAB, "itemGroup");
        register(MenuType.class, Registries.MENU, "menu");
        register(RecipeSerializer.class, Registries.RECIPE_SERIALIZER, "recipe_serializer");
        register(RecipeType.class, Registries.RECIPE_TYPE, "recipe_type");
        register(Attribute.class, Registries.ATTRIBUTE, "attribute");
        register(Fluid.class, Registries.FLUID, "fluid");
        register(Potion.class, Registries.POTION, "potion");
        register(Enchantment.class, Registries.ENCHANTMENT, "enchantment");
        register(DataComponentType.class, Registries.DATA_COMPONENT_TYPE, "data_component_type");
    }

    private final Class<?> valueType;
    private final ResourceKey<? extends Registry<?>> registryKey;
    private final String translationPrefix;

    private RegistryType(Class<?> valueType, ResourceKey<? extends Registry<?>> registryKey, String translationPrefix) {
        this.valueType = valueType;
        this.registryKey = registryKey;
        this.translationPrefix = translationPrefix;
    }

    /**
     * Registers a registry type using the registry path as the translation prefix.
     */
    public static RegistryType register(Class<?> valueType, ResourceKey<? extends Registry<?>> registryKey) {
        return register(valueType, registryKey, registryKey.location().getPath());
    }

    /**
     * Registers a registry type. The translation prefix is used to build keys such as
     * {@code item.namespace.path}. For creative tabs, use the prefix {@code itemGroup}.
     *
     * @throws IllegalStateException when the registry key or value type is already mapped
     *                               to a different type
     */
    public static RegistryType register(Class<?> valueType, ResourceKey<? extends Registry<?>> registryKey, String translationPrefix) {
        RegistryType byKey = BY_KEY.get(registryKey);
        if (byKey != null) {
            if (!byKey.valueType.equals(valueType)) {
                throw new IllegalStateException("Registry " + registryKey.location() + " is already mapped to "
                        + byKey.valueType.getName() + ", cannot map it to " + valueType.getName());
            }
            return byKey;
        }
        RegistryType byClass = BY_CLASS.get(valueType);
        if (byClass != null) {
            if (!byClass.registryKey.equals(registryKey)) {
                throw new IllegalStateException("Value type " + valueType.getName() + " is already mapped to registry "
                        + byClass.registryKey.location() + ", cannot map it to " + registryKey.location());
            }
            return byClass;
        }
        RegistryType type = new RegistryType(valueType, registryKey, translationPrefix);
        BY_CLASS.put(valueType, type);
        BY_KEY.put(registryKey, type);
        return type;
    }

    /** Returns the mapping for a registry key, or {@code null}. */
    public static RegistryType byKey(ResourceKey<? extends Registry<?>> registryKey) {
        return BY_KEY.get(registryKey);
    }

    /** Returns the mapping for an exact value type, or {@code null}. */
    public static RegistryType byClass(Class<?> valueType) {
        return BY_CLASS.get(valueType);
    }

    /**
     * Finds a mapping by walking the class hierarchy and interfaces.
     * Returns {@code null} when no registered value type matches.
     */
    public static RegistryType infer(Class<?> valueClass) {
        for (Class<?> current = valueClass; current != null && current != Object.class; current = current.getSuperclass()) {
            RegistryType type = BY_CLASS.get(current);
            if (type != null) {
                return type;
            }
        }

        Deque<Class<?>> queue = new ArrayDeque<>();
        Set<Class<?>> seen = new HashSet<>();
        for (Class<?> current = valueClass; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Class<?> itf : current.getInterfaces()) {
                queue.add(itf);
            }
        }
        while (!queue.isEmpty()) {
            Class<?> itf = queue.removeFirst();
            if (!seen.add(itf)) {
                continue;
            }
            RegistryType type = BY_CLASS.get(itf);
            if (type != null) {
                return type;
            }
            for (Class<?> parent : itf.getInterfaces()) {
                queue.add(parent);
            }
        }
        return null;
    }

    /** All registered mappings, in registration order. */
    public static Collection<RegistryType> all() {
        return List.copyOf(BY_CLASS.values());
    }

    public Class<?> valueType() {
        return valueType;
    }

    public ResourceKey<? extends Registry<?>> registryKey() {
        return registryKey;
    }

    public String translationPrefix() {
        return translationPrefix;
    }

    public boolean accepts(Object value) {
        return valueType.isInstance(value);
    }

    /**
     * Builds a translation key for an entry in this registry.
     * Creative tabs use {@code itemGroup.namespace.path}.
     */
    public String translationKey(String namespace, String path) {
        if ("itemGroup".equals(translationPrefix)) {
            return "itemGroup." + namespace + "." + path;
        }
        return translationPrefix + "." + namespace + "." + path;
    }

    @Override
    public String toString() {
        return "RegistryType[" + registryKey.location() + " -> " + valueType.getSimpleName() + "]";
    }
}
