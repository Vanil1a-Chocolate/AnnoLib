package io.anno.annolib;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;
import io.anno.annolib.api.AnnoCommand;
import io.anno.annolib.api.Command;
import io.anno.annolib.api.Config;
import io.anno.annolib.api.EntryContext;
import io.anno.annolib.api.EntryFactory;
import io.anno.annolib.api.EntryFactoryContext;
import io.anno.annolib.api.EntryInterceptor;
import io.anno.annolib.api.EntityAttributes;
import io.anno.annolib.api.EntityAttributesHandler;
import io.anno.annolib.api.Intercept;
import io.anno.annolib.api.ItemAttributes;
import io.anno.annolib.api.ItemComponents;
import io.anno.annolib.api.ItemComponentsHandler;
import io.anno.annolib.api.ItemTooltip;
import io.anno.annolib.api.ItemTooltipHandler;
import io.anno.annolib.api.RegistryType;
import io.anno.annolib.client.AnnoLibKeyMappings;
import io.anno.annolib.internal.AnnotationScanner;
import io.anno.annolib.internal.AnnoLibException;
import io.anno.annolib.internal.ItemMatcher;
import io.anno.annolib.internal.ScannedEntry;
import io.anno.annolib.internal.ScannedLang;
import io.anno.annolib.internal.ScannedRecipe;
import io.anno.annolib.internal.ScannedTab;
import io.anno.annolib.internal.network.AnnoLibNetwork;
import io.scannerlib.api.AnnotationHit;
import io.scannerlib.api.AnnotationScan;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;

import java.lang.annotation.ElementType;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Annotation-driven registration library.
 *
 * <p>AnnoLib consumes ScannerLib's global annotation index to find
 * {@link io.anno.annolib.api.Register} usages, then registers the entries on
 * its own {@link RegisterEvent} listener. Because NeoForge delivers registry
 * events to every mod's event bus, the library can register entries for all
 * mods while keeping each entry in its owner's namespace.</p>
 */
@Mod(AnnoLib.MODID)
public class AnnoLib {
    public static final String MODID = "annolib";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final List<ScannedEntry> ENTRIES = new ArrayList<>();
    private static final List<ScannedTab> TABS = new ArrayList<>();
    private static final List<ScannedLang> LANGS = new ArrayList<>();
    private static final List<ScannedRecipe> RECIPES = new ArrayList<>();
    private static final List<ScannedInterceptor> INTERCEPTORS = new ArrayList<>();
    private static final List<ScannedEntityAttributes> ENTITY_ATTRIBUTES = new ArrayList<>();
    private static final List<ScannedItemAttributes> ITEM_ATTRIBUTES = new ArrayList<>();
    private static final List<ScannedItemComponents> ITEM_COMPONENTS = new ArrayList<>();
    private static final List<ScannedItemTooltip> ITEM_TOOLTIPS = new ArrayList<>();
    private static final Set<ResourceLocation> MISSING_ATTRIBUTES = ConcurrentHashMap.newKeySet();
    private static final Map<ResourceKey<? extends Registry<?>>, List<ScannedEntry>> BY_REGISTRY = new LinkedHashMap<>();
    private static final Map<Class<?>, ScannedEntry> BY_ANNOTATED_CLASS = new ConcurrentHashMap<>();
    private static final Map<Block, Item> BLOCK_ITEMS = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, List<ScannedEntry>> TAB_CONTENTS = new LinkedHashMap<>();

    private static volatile boolean scanned;
    private static volatile boolean prepared;
    private static boolean configsRegistered;
    private static boolean componentsApplied;

    public AnnoLib(IEventBus modEventBus) {
        try {
            AnnoLibNetwork.install();
        } catch (Throwable throwable) {
            LOGGER.warn("[AnnoLib] Automatic packet registration setup failed; "
                    + "call AnnoLibNetwork.register(modEventBus, MODID) manually", throwable);
        }
        modEventBus.addListener(this::onConstruct);
        modEventBus.addListener(this::onRegister);
        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::onBuildTabContents);
        modEventBus.addListener(this::onLoadComplete);
        modEventBus.addListener(this::onModifyDefaultComponents);
        modEventBus.addListener(AnnoLib::onEntityAttributeCreation);
        NeoForge.EVENT_BUS.addListener(this::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(AnnoLib::onItemAttributeModifier);
        NeoForge.EVENT_BUS.addListener(this::onItemTooltip);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            AnnoLibKeyMappings.install(modEventBus);
        }
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        Set<String> names = new HashSet<>();
        for (AnnotationHit hit : AnnotationScan.index().find(Command.class, ElementType.TYPE)) {
            Command annotation = hit.readAnnotation(Command.class);
            if (annotation == null) {
                continue;
            }
            String name = annotation.value().trim();
            if (name.isEmpty() || name.indexOf('/') >= 0
                    || name.chars().anyMatch(Character::isWhitespace)) {
                throw new AnnoLibException("Invalid @Command name \"" + annotation.value()
                        + "\" on " + hit.source());
            }
            if (!names.add(name)) {
                throw new AnnoLibException("Duplicate @Command name \"" + name + "\" on " + hit.source());
            }

            Class<?> type = hit.loadClass();
            if (!AnnoCommand.class.isAssignableFrom(type)) {
                throw new AnnoLibException("@Command class " + hit.source()
                        + " must implement " + AnnoCommand.class.getName());
            }

            AnnoCommand command;
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                if (!constructor.trySetAccessible()) {
                    throw new AnnoLibException("Cannot access the no-arg constructor of " + hit.source());
                }
                command = (AnnoCommand) constructor.newInstance();
            } catch (AnnoLibException e) {
                throw e;
            } catch (NoSuchMethodException e) {
                throw new AnnoLibException("@Command class " + hit.source()
                        + " needs a no-arg constructor", e);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause() == null ? e : e.getCause();
                throw new AnnoLibException("Constructor of " + hit.source() + " threw " + cause, cause);
            } catch (ReflectiveOperationException e) {
                throw new AnnoLibException("Cannot instantiate @Command class " + hit.source(), e);
            }

            LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(name);
            if (annotation.permission() >= 0) {
                root.requires(source -> source.hasPermission(annotation.permission()));
            }
            command.build(root, event.getBuildContext());
            event.getDispatcher().register(root);
            LOGGER.debug("[AnnoLib] Registered command /{} from {}", name, hit.source());
        }
    }

    private void onConstruct(FMLConstructModEvent event) {
        if (scanned) {
            return;
        }

        try {
            AnnotationScanner.Result result = AnnotationScanner.scan();
            ENTRIES.addAll(result.entries());
            TABS.addAll(result.tabs());
            LANGS.addAll(result.langs());
            RECIPES.addAll(result.recipes());
            scanInterceptors();
            scanEntityAttributes();
            scanItemAttributes();
            scanItemComponents();
            scanItemTooltips();

            for (ScannedEntry entry : ENTRIES) {
                if (entry.isField()) {
                    continue;
                }
                ScannedEntry previous = BY_ANNOTATED_CLASS.putIfAbsent(entry.annotatedClass(), entry);
                if (previous != null) {
                    throw new AnnoLibException("Class " + entry.className() + " has more than one class-level @Register entry");
                }
            }

            LOGGER.info("[AnnoLib] Scanned {} entries, {} creative tabs, {} lang keys and {} standalone recipes from loaded mods",
                    ENTRIES.size(), TABS.size(), LANGS.size(), RECIPES.size());
            // Publish the scan only after the lists and indexes are complete.
            scanned = true;
        } catch (AnnoLibException e) {
            throw e;
        } catch (Throwable t) {
            throw new AnnoLibException("Annotation scan failed", t);
        }

        registerConfigs();
    }

    private static void scanInterceptors() {
        INTERCEPTORS.clear();
        for (AnnotationHit hit : AnnotationScan.index().find(Intercept.class, ElementType.TYPE)) {
            Intercept annotation = hit.readAnnotation(Intercept.class);
            if (annotation == null) {
                continue;
            }
            Class<?> type = hit.loadClass();
            if (!EntryInterceptor.class.isAssignableFrom(type)) {
                throw new AnnoLibException("@Intercept class " + hit.source()
                        + " must implement " + EntryInterceptor.class.getName());
            }

            EntryInterceptor interceptor;
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                if (!constructor.trySetAccessible()) {
                    throw new AnnoLibException("Cannot access the no-arg constructor of " + hit.source());
                }
                interceptor = (EntryInterceptor) constructor.newInstance();
            } catch (AnnoLibException e) {
                throw e;
            } catch (NoSuchMethodException e) {
                throw new AnnoLibException("@Intercept class " + hit.source()
                        + " needs a no-arg constructor", e);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause() == null ? e : e.getCause();
                throw new AnnoLibException("Constructor of " + hit.source() + " threw " + cause, cause);
            } catch (ReflectiveOperationException e) {
                throw new AnnoLibException("Cannot instantiate @Intercept class " + hit.source(), e);
            }

            INTERCEPTORS.add(new ScannedInterceptor(interceptor, annotation.mods(), annotation.ids(),
                    annotation.registries(), annotation.priority(), hit.source()));
        }

        INTERCEPTORS.sort(Comparator.comparingInt(ScannedInterceptor::priority).reversed()
                .thenComparing(ScannedInterceptor::source));
        if (!INTERCEPTORS.isEmpty()) {
            LOGGER.info("[AnnoLib] Loaded {} entry interceptors", INTERCEPTORS.size());
        }
    }

    private record ScannedInterceptor(
            EntryInterceptor instance,
            String[] mods,
            String[] ids,
            String[] registries,
            int priority,
            String source
    ) {
        private boolean matches(ScannedEntry entry) {
            if (mods.length > 0) {
                boolean matched = false;
                for (String mod : mods) {
                    if (mod == null || mod.isBlank()) {
                        continue;
                    }
                    if (mod.equals(entry.ownerModId()) || mod.equals(entry.namespace())) {
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    return false;
                }
            }

            if (ids.length > 0) {
                boolean matched = false;
                for (String id : ids) {
                    if (id == null || id.isBlank()) {
                        continue;
                    }
                    if (matchesId(id, entry.id())) {
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    return false;
                }
            }

            if (registries.length > 0) {
                ResourceLocation registry = entry.registryType().registryKey().location();
                boolean matched = false;
                for (String pattern : registries) {
                    if (pattern == null || pattern.isBlank()) {
                        continue;
                    }
                    if (pattern.equals(registry.toString())
                            || (!pattern.contains(":") && pattern.equals(registry.getPath()))) {
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    return false;
                }
            }

            return true;
        }

        private static boolean matchesId(String pattern, ResourceLocation id) {
            if (pattern.endsWith("*")) {
                return id.toString().startsWith(pattern.substring(0, pattern.length() - 1));
            }
            return pattern.equals(id.toString());
        }
    }

    private static void scanEntityAttributes() {
        ENTITY_ATTRIBUTES.clear();
        for (AnnotationHit hit : AnnotationScan.index().find(EntityAttributes.class, ElementType.TYPE)) {
            EntityAttributes annotation = hit.readAnnotation(EntityAttributes.class);
            if (annotation == null) {
                continue;
            }
            if (annotation.entities().length == 0) {
                throw new AnnoLibException("@EntityAttributes on " + hit.source() + " must list at least one entity id");
            }

            Class<?> type = hit.loadClass();
            if (!EntityAttributesHandler.class.isAssignableFrom(type)) {
                throw new AnnoLibException("@EntityAttributes class " + hit.source()
                        + " must implement " + EntityAttributesHandler.class.getName());
            }

            EntityAttributesHandler handler;
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                if (!constructor.trySetAccessible()) {
                    throw new AnnoLibException("Cannot access the no-arg constructor of " + hit.source());
                }
                handler = (EntityAttributesHandler) constructor.newInstance();
            } catch (AnnoLibException e) {
                throw e;
            } catch (NoSuchMethodException e) {
                throw new AnnoLibException("@EntityAttributes class " + hit.source()
                        + " needs a no-arg constructor", e);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause() == null ? e : e.getCause();
                throw new AnnoLibException("Constructor of " + hit.source() + " threw " + cause, cause);
            } catch (ReflectiveOperationException e) {
                throw new AnnoLibException("Cannot instantiate @EntityAttributes class " + hit.source(), e);
            }

            List<ResourceLocation> entities = parseEntityIds(annotation.entities(), hit.ownerModId(), hit.source());
            ENTITY_ATTRIBUTES.add(new ScannedEntityAttributes(handler, entities, annotation.priority(), hit.source()));
        }

        ENTITY_ATTRIBUTES.sort(Comparator.comparingInt(ScannedEntityAttributes::priority).reversed()
                .thenComparing(ScannedEntityAttributes::source));
        if (!ENTITY_ATTRIBUTES.isEmpty()) {
            LOGGER.info("[AnnoLib] Loaded {} entity attribute handler(s)", ENTITY_ATTRIBUTES.size());
        }
    }

    private static List<ResourceLocation> parseEntityIds(String[] rawIds, String namespace, String source) {
        List<ResourceLocation> ids = new ArrayList<>();
        for (String raw : rawIds) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String value = raw.trim();
            try {
                ResourceLocation id = value.contains(":")
                        ? ResourceLocation.parse(value)
                        : ResourceLocation.fromNamespaceAndPath(namespace, value);
                if (!ids.contains(id)) {
                    ids.add(id);
                }
            } catch (Exception e) {
                throw new AnnoLibException("Invalid @EntityAttributes entity id \"" + raw + "\" on " + source, e);
            }
        }
        if (ids.isEmpty()) {
            throw new AnnoLibException("@EntityAttributes on " + source + " must list at least one entity id");
        }
        return List.copyOf(ids);
    }

    private static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        if (ENTITY_ATTRIBUTES.isEmpty()) {
            return;
        }

        Set<ResourceLocation> applied = new HashSet<>();
        for (ScannedEntityAttributes attributes : ENTITY_ATTRIBUTES) {
            for (ResourceLocation id : attributes.entities()) {
                if (applied.contains(id)) {
                    continue;
                }
                EntityType<?> rawType = BuiltInRegistries.ENTITY_TYPE.get(id);
                if (rawType == null) {
                    LOGGER.warn("[AnnoLib] @EntityAttributes {} targets unregistered entity type {}",
                            attributes.source(), id);
                    continue;
                }

                @SuppressWarnings("unchecked")
                EntityType<? extends LivingEntity> entityType = (EntityType<? extends LivingEntity>) rawType;
                try {
                    AttributeSupplier.Builder builder = attributes.handler().create(entityType);
                    if (builder == null) {
                        LOGGER.warn("[AnnoLib] @EntityAttributes handler {} returned null for {}",
                                attributes.source(), id);
                        continue;
                    }
                    event.put(entityType, builder.build());
                    applied.add(id);
                    LOGGER.debug("[AnnoLib] Applied entity attributes to {} from {}", id, attributes.source());
                } catch (Throwable throwable) {
                    LOGGER.error("[AnnoLib] @EntityAttributes handler {} failed for {}",
                            attributes.source(), id, throwable);
                }
            }
        }
    }

    private record ScannedEntityAttributes(
            EntityAttributesHandler handler,
            List<ResourceLocation> entities,
            int priority,
            String source
    ) {
    }

    private static void scanItemAttributes() {
        ITEM_ATTRIBUTES.clear();
        for (AnnotationHit hit : AnnotationScan.index().find(ItemAttributes.class, ElementType.TYPE)) {
            ItemAttributes annotation = hit.readAnnotation(ItemAttributes.class);
            if (annotation == null) {
                continue;
            }
            ItemAttributes.Modifier[] rawModifiers = annotation.value();
            if (rawModifiers.length == 0) {
                throw new AnnoLibException("@ItemAttributes has no modifiers on " + hit.source());
            }

            List<ModifierSpec> modifiers = new ArrayList<>();
            int index = 0;
            for (ItemAttributes.Modifier modifier : rawModifiers) {
                String rawAttribute = modifier.attribute().trim();
                if (rawAttribute.isEmpty()) {
                    throw new AnnoLibException("@ItemAttributes has an empty attribute on " + hit.source());
                }
                ResourceLocation attribute = parseId(rawAttribute, "minecraft",
                        "attribute on " + hit.source());
                ResourceLocation customId = null;
                if (!modifier.id().isBlank()) {
                    customId = parseId(modifier.id().trim(), hit.ownerModId(),
                            "modifier id on " + hit.source());
                }
                modifiers.add(new ModifierSpec(attribute, modifier.amount(), modifier.operation(),
                        modifier.slot(), customId, index++));
            }

            ITEM_ATTRIBUTES.add(new ScannedItemAttributes(hit.ownerModId(), annotation.mods(),
                    annotation.items(), parseTags(annotation.tags(), hit.ownerModId(), hit.source()),
                    List.copyOf(modifiers), hit.source()));
        }
        if (!ITEM_ATTRIBUTES.isEmpty()) {
            LOGGER.info("[AnnoLib] Loaded {} item attribute annotations", ITEM_ATTRIBUTES.size());
        }
    }

    private static void scanItemComponents() {
        ITEM_COMPONENTS.clear();
        for (AnnotationHit hit : AnnotationScan.index().find(ItemComponents.class, ElementType.TYPE)) {
            ItemComponents annotation = hit.readAnnotation(ItemComponents.class);
            if (annotation == null) {
                continue;
            }
            Class<?> type = hit.loadClass();
            if (!ItemComponentsHandler.class.isAssignableFrom(type)) {
                throw new AnnoLibException("@ItemComponents class " + hit.source()
                        + " must implement " + ItemComponentsHandler.class.getName());
            }

            ItemComponentsHandler handler;
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                if (!constructor.trySetAccessible()) {
                    throw new AnnoLibException("Cannot access the no-arg constructor of " + hit.source());
                }
                handler = (ItemComponentsHandler) constructor.newInstance();
            } catch (AnnoLibException e) {
                throw e;
            } catch (NoSuchMethodException e) {
                throw new AnnoLibException("@ItemComponents class " + hit.source()
                        + " needs a no-arg constructor", e);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause() == null ? e : e.getCause();
                throw new AnnoLibException("Constructor of " + hit.source() + " threw " + cause, cause);
            } catch (ReflectiveOperationException e) {
                throw new AnnoLibException("Cannot instantiate @ItemComponents class " + hit.source(), e);
            }

            ITEM_COMPONENTS.add(new ScannedItemComponents(annotation.mods(), annotation.items(),
                    handler, hit.source()));
        }
        if (!ITEM_COMPONENTS.isEmpty()) {
            LOGGER.info("[AnnoLib] Loaded {} item component handlers", ITEM_COMPONENTS.size());
        }
    }

    private static void scanItemTooltips() {
        ITEM_TOOLTIPS.clear();
        for (AnnotationHit hit : AnnotationScan.index().find(ItemTooltip.class, ElementType.TYPE)) {
            ItemTooltip annotation = hit.readAnnotation(ItemTooltip.class);
            if (annotation == null) {
                continue;
            }
            Class<?> type = hit.loadClass();
            if (!ItemTooltipHandler.class.isAssignableFrom(type)) {
                throw new AnnoLibException("@ItemTooltip class " + hit.source()
                        + " must implement " + ItemTooltipHandler.class.getName());
            }

            ItemTooltipHandler handler;
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                if (!constructor.trySetAccessible()) {
                    throw new AnnoLibException("Cannot access the no-arg constructor of " + hit.source());
                }
                handler = (ItemTooltipHandler) constructor.newInstance();
            } catch (AnnoLibException e) {
                throw e;
            } catch (NoSuchMethodException e) {
                throw new AnnoLibException("@ItemTooltip class " + hit.source()
                        + " needs a no-arg constructor", e);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause() == null ? e : e.getCause();
                throw new AnnoLibException("Constructor of " + hit.source() + " threw " + cause, cause);
            } catch (ReflectiveOperationException e) {
                throw new AnnoLibException("Cannot instantiate @ItemTooltip class " + hit.source(), e);
            }

            ITEM_TOOLTIPS.add(new ScannedItemTooltip(annotation.mods(), annotation.items(),
                    parseTags(annotation.tags(), hit.ownerModId(), hit.source()),
                    annotation.priority(), handler, hit.source()));
        }
        ITEM_TOOLTIPS.sort(Comparator.comparingInt(ScannedItemTooltip::priority).reversed()
                .thenComparing(ScannedItemTooltip::source));
        if (!ITEM_TOOLTIPS.isEmpty()) {
            LOGGER.info("[AnnoLib] Loaded {} item tooltip handlers", ITEM_TOOLTIPS.size());
        }
    }

    private static List<ResourceLocation> parseTags(String[] tags, String defaultNamespace, String source) {
        List<ResourceLocation> result = new ArrayList<>();
        for (String raw : tags) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String value = raw.trim();
            if (value.startsWith("#")) {
                value = value.substring(1);
            }
            result.add(parseId(value, defaultNamespace, "item tag on " + source));
        }
        return List.copyOf(result);
    }

    private static ResourceLocation parseId(String raw, String defaultNamespace, String what) {
        try {
            return raw.contains(":")
                    ? ResourceLocation.parse(raw)
                    : ResourceLocation.fromNamespaceAndPath(defaultNamespace, raw);
        } catch (Exception e) {
            throw new AnnoLibException("Invalid " + what + ": \"" + raw + "\"", e);
        }
    }

    private record ScannedItemAttributes(
            String ownerModId,
            String[] mods,
            String[] items,
            List<ResourceLocation> tags,
            List<ModifierSpec> modifiers,
            String source
    ) {
        private boolean matches(ItemStack stack) {
            return ItemMatcher.matches(mods, items, stack) && ItemMatcher.matchesTags(tags, stack);
        }
    }

    private record ModifierSpec(
            ResourceLocation attribute,
            double amount,
            AttributeModifier.Operation operation,
            EquipmentSlotGroup slot,
            ResourceLocation customId,
            int index
    ) {
    }

    private record ScannedItemComponents(
            String[] mods,
            String[] items,
            ItemComponentsHandler handler,
            String source
    ) {
        private boolean matches(Item item) {
            return ItemMatcher.matches(mods, items, item);
        }
    }

    private record ScannedItemTooltip(
            String[] mods,
            String[] items,
            List<ResourceLocation> tags,
            int priority,
            ItemTooltipHandler handler,
            String source
    ) {
        private boolean matches(ItemStack stack) {
            return ItemMatcher.matches(mods, items, stack) && ItemMatcher.matchesTags(tags, stack);
        }
    }

    private void onModifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        if (componentsApplied || ITEM_COMPONENTS.isEmpty()) {
            return;
        }
        componentsApplied = true;

        for (Item item : event.getAllItems().toList()) {
            for (ScannedItemComponents components : ITEM_COMPONENTS) {
                if (!components.matches(item)) {
                    continue;
                }
                try {
                    event.modify(item, builder -> components.handler().modify(item, builder));
                } catch (AnnoLibException e) {
                    throw e;
                } catch (Throwable t) {
                    throw new AnnoLibException("Item components handler " + components.source()
                            + " failed for " + BuiltInRegistries.ITEM.getKey(item), t);
                }
                LOGGER.debug("[AnnoLib] Applied item components from {} to {}",
                        components.source(), BuiltInRegistries.ITEM.getKey(item));
            }
        }
    }

    private static void onItemAttributeModifier(ItemAttributeModifierEvent event) {
        if (ITEM_ATTRIBUTES.isEmpty()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (itemId == null) {
            return;
        }

        for (ScannedItemAttributes attributes : ITEM_ATTRIBUTES) {
            if (!attributes.matches(stack)) {
                continue;
            }
            for (ModifierSpec spec : attributes.modifiers()) {
                Holder<Attribute> holder = BuiltInRegistries.ATTRIBUTE.getHolder(spec.attribute()).orElse(null);
                if (holder == null) {
                    if (MISSING_ATTRIBUTES.add(spec.attribute())) {
                        LOGGER.warn("[AnnoLib] Skipping item attribute {}: attribute is not registered",
                                spec.attribute());
                    }
                    continue;
                }
                ResourceLocation id = spec.customId() != null
                        ? spec.customId()
                        : generatedAttributeId(attributes, itemId, spec);
                event.replaceModifier(holder, new AttributeModifier(id, spec.amount(), spec.operation()),
                        spec.slot());
                LOGGER.debug("[AnnoLib] Added attribute {} ({}) to {} from {}",
                        spec.attribute(), id, itemId, attributes.source());
            }
        }
    }

    private static ResourceLocation generatedAttributeId(ScannedItemAttributes attributes,
                                                         ResourceLocation itemId, ModifierSpec spec) {
        return ResourceLocation.fromNamespaceAndPath(attributes.ownerModId(),
                "item_attribute/" + itemId.getPath() + "_" + spec.attribute().getPath() + "_" + spec.index());
    }

    private void onItemTooltip(ItemTooltipEvent event) {
        if (ITEM_TOOLTIPS.isEmpty()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        for (ScannedItemTooltip tooltip : ITEM_TOOLTIPS) {
            if (!tooltip.matches(stack)) {
                continue;
            }
            try {
                tooltip.handler().append(event);
            } catch (Throwable throwable) {
                LOGGER.error("[AnnoLib] ItemTooltipHandler {} failed for {}", tooltip.source(),
                        BuiltInRegistries.ITEM.getKey(stack.getItem()), throwable);
            }
        }
    }

    private static void registerConfigs() {
        if (configsRegistered) {
            return;
        }
        configsRegistered = true;

        for (AnnotationHit hit : AnnotationScan.index().find(Config.class, ElementType.FIELD)) {
            Config annotation = hit.readAnnotation(Config.class);
            if (annotation == null) {
                continue;
            }
            if (annotation.type() == ModConfig.Type.CLIENT && FMLEnvironment.dist != Dist.CLIENT) {
                continue;
            }
            Class<?> owner = hit.loadClass();
            Field field;
            try {
                field = owner.getDeclaredField(hit.memberName());
            } catch (NoSuchFieldException e) {
                throw new AnnoLibException("Cannot find @Config field " + hit.source(), e);
            }
            if (!Modifier.isStatic(field.getModifiers())) {
                throw new AnnoLibException("@Config field must be static: " + hit.source());
            }
            if (!field.trySetAccessible()) {
                throw new AnnoLibException("Cannot access @Config field " + hit.source());
            }

            Object value;
            try {
                value = field.get(null);
            } catch (IllegalAccessException e) {
                throw new AnnoLibException("Cannot read @Config field " + hit.source(), e);
            } catch (Throwable t) {
                throw new AnnoLibException("Initializing @Config field " + hit.source() + " failed: " + t, t);
            }
            if (!(value instanceof ModConfigSpec spec)) {
                throw new AnnoLibException("@Config field " + hit.source()
                        + " must be a " + ModConfigSpec.class.getName() + ", got "
                        + (value == null ? "null" : value.getClass().getName()));
            }

            ModContainer container = ModList.get().getModContainerById(hit.ownerModId())
                    .orElseThrow(() -> new AnnoLibException("Cannot find mod container for @Config "
                            + hit.source() + " (mod " + hit.ownerModId() + ")"));
            String fileName = annotation.fileName().trim();
            if (fileName.isEmpty()) {
                container.registerConfig(annotation.type(), spec);
            } else {
                container.registerConfig(annotation.type(), spec, fileName);
            }
            LOGGER.debug("[AnnoLib] Registered {} config {} from {}",
                    annotation.type(), fileName.isEmpty() ? "default" : fileName, hit.source());
        }
    }

    private void onRegister(RegisterEvent event) {
        ensurePrepared();
        ResourceKey<? extends Registry<?>> key = event.getRegistryKey();

        List<ScannedEntry> entries = BY_REGISTRY.get(key);
        if (entries != null) {
            for (ScannedEntry entry : entries) {
                registerEntry(event, entry);
            }
        }

        if (key.location().equals(Registries.ITEM.location())) {
            registerBlockItems(event);
            registerSpawnEggs(event);
        }

        if (key.location().equals(Registries.CREATIVE_MODE_TAB.location())) {
            registerTabs(event);
        }
    }

    private static void registerEntry(RegisterEvent event, ScannedEntry entry) {
        if (entry.factoryClass() != null && !entry.isField()) {
            throw new AnnoLibException("@Register factory requires a field entry: " + entry);
        }
        Field factoryField = entry.factoryClass() == null ? null : prepareFactoryField(entry);
        Object value = resolveValue(entry);

        if (!entry.registryType().accepts(value)) {
            throw new AnnoLibException("Entry " + entry + " produced " + value.getClass().getName()
                    + ", but registry " + entry.registryType().registryKey().location()
                    + " expects " + entry.registryType().valueType().getName());
        }
        if (!entry.declaredType().isInstance(value)) {
            throw new AnnoLibException("Entry " + entry + " produced " + value.getClass().getName()
                    + ", which is not assignable to " + entry.declaredType().getName());
        }

        EntryContext context = entryContext(entry, value);
        for (ScannedInterceptor interceptor : INTERCEPTORS) {
            if (!interceptor.matches(entry)) {
                continue;
            }
            try {
                interceptor.instance().beforeRegister(context);
            } catch (AnnoLibException e) {
                throw e;
            } catch (Throwable t) {
                throw new AnnoLibException("Interceptor " + interceptor.source()
                        + " failed before registering " + entry, t);
            }
        }

        if (factoryField != null) {
            setField(factoryField, value, entry);
        }

        try {
            registerRaw(event, entry.registryType().registryKey(), entry.id(), value);
        } catch (AnnoLibException e) {
            restoreField(factoryField, null, entry);
            throw e;
        } catch (Throwable t) {
            restoreField(factoryField, null, entry);
            throw new AnnoLibException("Failed to register " + entry + ": " + t.getMessage(), t);
        }

        entry.setValue(value);
        LOGGER.debug("[AnnoLib] Registered {} ({})", entry, value.getClass().getName());

        for (int i = INTERCEPTORS.size() - 1; i >= 0; i--) {
            ScannedInterceptor interceptor = INTERCEPTORS.get(i);
            if (!interceptor.matches(entry)) {
                continue;
            }
            try {
                interceptor.instance().afterRegister(context);
            } catch (AnnoLibException e) {
                throw e;
            } catch (Throwable t) {
                throw new AnnoLibException("Interceptor " + interceptor.source()
                        + " failed after registering " + entry, t);
            }
        }
    }

    private static EntryContext entryContext(ScannedEntry entry, Object value) {
        return new EntryContext(entry.ownerModId(), entry.id(), entry.registryType().registryKey(),
                entry.declaredType(), entry.isField(), entry.source(), value);
    }

    private static Field prepareFactoryField(ScannedEntry entry) {
        if (!entry.isField()) {
            return null;
        }
        Field field;
        try {
            field = entry.annotatedClass().getDeclaredField(entry.memberName());
        } catch (NoSuchFieldException e) {
            throw new AnnoLibException("Cannot find field " + entry.source(), e);
        }
        if (Modifier.isFinal(field.getModifiers())) {
            throw new AnnoLibException("Entry " + entry + " uses a factory, so its field must be non-final"
                    + " and empty; AnnoLib fills it with the created value");
        }
        if (!field.trySetAccessible()) {
            throw new AnnoLibException("Cannot access field " + entry.source());
        }
        try {
            if (field.get(null) != null) {
                throw new AnnoLibException("Factory entry " + entry
                        + " must start with an empty field; constructing an unused Item/Block leaves"
                        + " an unregistered intrusive holder");
            }
        } catch (IllegalAccessException e) {
            throw new AnnoLibException("Cannot read field " + entry.source(), e);
        }
        return field;
    }

    private static void setField(Field field, Object value, ScannedEntry entry) {
        try {
            field.set(null, value);
        } catch (IllegalAccessException e) {
            throw new AnnoLibException("Cannot update field " + entry.source(), e);
        }
    }

    private static void restoreField(Field field, Object value, ScannedEntry entry) {
        if (field == null) {
            return;
        }
        try {
            field.set(null, value);
        } catch (IllegalAccessException e) {
            LOGGER.error("[AnnoLib] Could not restore field {} after a failed registration", entry.source(), e);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerRaw(RegisterEvent event, ResourceKey<? extends Registry<?>> key,
                                    ResourceLocation id, Object value) {
        event.register((ResourceKey) key, id, () -> value);
    }

    private static Object createFactoryValue(ScannedEntry entry) {
        Class<?> factoryType = entry.factoryClass();
        if (!EntryFactory.class.isAssignableFrom(factoryType)) {
            throw new AnnoLibException("@Register factory " + factoryType.getName()
                    + " must implement " + EntryFactory.class.getName() + " on " + entry);
        }

        EntryFactory factory;
        try {
            Constructor<?> constructor = factoryType.getDeclaredConstructor();
            if (!constructor.trySetAccessible()) {
                throw new AnnoLibException("Cannot access the no-arg constructor of factory "
                        + factoryType.getName() + " on " + entry);
            }
            factory = (EntryFactory) constructor.newInstance();
        } catch (AnnoLibException e) {
            throw e;
        } catch (NoSuchMethodException e) {
            throw new AnnoLibException("@Register factory " + factoryType.getName()
                    + " needs a no-arg constructor (entry " + entry + ")", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            throw new AnnoLibException("Constructor of factory " + factoryType.getName()
                    + " threw " + cause + " (entry " + entry + ")", cause);
        } catch (ReflectiveOperationException e) {
            throw new AnnoLibException("Cannot instantiate @Register factory "
                    + factoryType.getName() + " (entry " + entry + ")", e);
        }

        EntryFactoryContext context = new EntryFactoryContext(entry.ownerModId(), entry.id(),
                entry.registryType().registryKey(), entry.declaredType(), entry.isField(), entry.source());
        Object value;
        try {
            value = factory.create(context);
        } catch (Throwable t) {
            throw new AnnoLibException("@Register factory " + factoryType.getName()
                    + " failed for " + entry + ": " + t, t);
        }
        if (value == null) {
            throw new AnnoLibException("@Register factory " + factoryType.getName()
                    + " returned null for " + entry);
        }
        return value;
    }

    private static Object resolveValue(ScannedEntry entry) {
        if (entry.factoryClass() != null) {
            return createFactoryValue(entry);
        }

        Class<?> clazz = AnnotationScanner.loadClass(entry.className(), true);

        if (entry.isField()) {
            Field field;
            try {
                field = clazz.getDeclaredField(entry.memberName());
            } catch (NoSuchFieldException e) {
                throw new AnnoLibException("Cannot find field " + entry.source(), e);
            }
            if (!Modifier.isStatic(field.getModifiers())) {
                throw new AnnoLibException("@Register field must be static: " + entry.source());
            }
            if (!field.trySetAccessible()) {
                throw new AnnoLibException("Cannot access field " + entry.source());
            }
            try {
                Object value = field.get(null);
                if (value == null) {
                    throw new AnnoLibException("Field " + entry.source() + " is null; initialize it before registration");
                }
                return value;
            } catch (AnnoLibException e) {
                throw e;
            } catch (IllegalAccessException e) {
                throw new AnnoLibException("Cannot read field " + entry.source(), e);
            } catch (Throwable t) {
                throw new AnnoLibException("Initializing " + entry.source() + " failed: " + t, t);
            }
        }

        Constructor<?> constructor;
        try {
            constructor = clazz.getDeclaredConstructor();
        } catch (NoSuchMethodException e) {
            throw new AnnoLibException("Class entry " + entry.source()
                    + " needs a no-arg constructor, or use a static field entry instead", e);
        }
        if (!constructor.trySetAccessible()) {
            throw new AnnoLibException("Cannot access the no-arg constructor of " + entry.source());
        }
        try {
            return constructor.newInstance();
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            throw new AnnoLibException("Constructor of " + entry.source() + " threw " + cause, cause);
        } catch (ReflectiveOperationException e) {
            throw new AnnoLibException("Cannot instantiate " + entry.source(), e);
        }
    }

    private static void registerBlockItems(RegisterEvent event) {
        Registry<Item> itemRegistry = event.getRegistry(Registries.ITEM);
        if (itemRegistry == null) {
            return;
        }

        for (ScannedEntry entry : ENTRIES) {
            if (entry.registryType() == null
                    || !entry.registryType().registryKey().location().equals(Registries.BLOCK.location())
                    || !entry.blockItem()
                    || entry.blockItemValue() != null) {
                continue;
            }
            if (!(entry.value() instanceof Block block)) {
                throw new AnnoLibException("Block entry " + entry + " was not registered before the item registry event");
            }

            ResourceLocation id = entry.id();
            if (itemRegistry.containsKey(id)) {
                throw new AnnoLibException("Cannot auto-register BlockItem " + id + " for " + entry
                        + ": an item with that id already exists. Set blockItem = false or rename the block.");
            }

            BlockItem blockItem = new BlockItem(block, new Item.Properties());
            try {
                registerRaw(event, Registries.ITEM, id, blockItem);
            } catch (Throwable t) {
                throw new AnnoLibException("Failed to register auto BlockItem " + id + " for " + entry, t);
            }
            entry.setBlockItemValue(blockItem);
            BLOCK_ITEMS.put(block, blockItem);
            LOGGER.debug("[AnnoLib] Registered auto BlockItem {}", id);
        }
    }

    private static void registerSpawnEggs(RegisterEvent event) {
        Registry<Item> itemRegistry = event.getRegistry(Registries.ITEM);
        if (itemRegistry == null) {
            return;
        }

        for (ScannedEntry entry : ENTRIES) {
            ScannedEntry.SpawnEggData data = entry.spawnEgg();
            if (data == null || entry.spawnEggItem() != null) {
                continue;
            }
            if (entry.registryType() == null
                    || !entry.registryType().registryKey().location().equals(Registries.ENTITY_TYPE.location())) {
                throw new AnnoLibException("@SpawnEgg requires an EntityType entry: " + entry);
            }
            Object value = entry.value();
            if (!(value instanceof EntityType<?> entityType)) {
                throw new AnnoLibException("Entity type " + entry
                        + " was not registered before the item registry event");
            }
            if (itemRegistry.containsKey(data.id())) {
                throw new AnnoLibException("Cannot auto-register spawn egg " + data.id() + " for " + entry
                        + ": an item with that id already exists. Rename the spawn egg with @SpawnEgg(\"...\").");
            }

            @SuppressWarnings("unchecked")
            EntityType<? extends Mob> mobType = (EntityType<? extends Mob>) entityType;
            Item egg = new DeferredSpawnEggItem(() -> mobType, data.background(), data.highlight(),
                    new Item.Properties());
            registerRaw(event, Registries.ITEM, data.id(), egg);
            entry.setSpawnEggItem(egg);
            LOGGER.debug("[AnnoLib] Registered spawn egg {} for {}", data.id(), entry);
        }
    }

    private static void registerTabs(RegisterEvent event) {
        Registry<CreativeModeTab> tabRegistry = event.getRegistry(Registries.CREATIVE_MODE_TAB);
        if (tabRegistry == null) {
            return;
        }

        for (ScannedTab tab : TABS) {
            if (tabRegistry.containsKey(tab.id())) {
                throw new AnnoLibException("Creative tab " + tab.id() + " from " + tab.source()
                        + " is already registered; choose a different id");
            }
            CreativeModeTab value = CreativeModeTab.builder()
                    .title(Component.translatable(tab.translationKey()))
                    .icon(() -> tabIcon(tab))
                    .build();
            try {
                registerRaw(event, Registries.CREATIVE_MODE_TAB, tab.id(), value);
            } catch (Throwable t) {
                throw new AnnoLibException("Failed to register creative tab " + tab.id(), t);
            }
            LOGGER.debug("[AnnoLib] Registered creative tab {}", tab.id());
        }
    }

    private static ItemStack tabIcon(ScannedTab tab) {
        ResourceLocation icon = tab.iconId();
        if (icon != null) {
            Item item = BuiltInRegistries.ITEM.get(icon);
            if (item != null) {
                return item.getDefaultInstance();
            }
            LOGGER.warn("[AnnoLib] Creative tab {} uses icon {}, which is not a registered item; searching tab contents",
                    tab.id(), icon);
        }

        List<ScannedEntry> contents = TAB_CONTENTS.get(tab.id());
        if (contents != null) {
            for (ScannedEntry entry : contents) {
                ItemStack stack = tabStack(entry);
                if (stack != null) {
                    return stack;
                }
            }
        }
        return Items.AIR.getDefaultInstance();
    }

    private void onBuildTabContents(BuildCreativeModeTabContentsEvent event) {
        ensurePrepared();
        List<ScannedEntry> entries = TAB_CONTENTS.get(event.getTabKey().location());
        if (entries == null || entries.isEmpty()) {
            return;
        }

        LOGGER.debug("[AnnoLib] Adding {} entries to creative tab {}", entries.size(), event.getTabKey().location());
        Set<Item> added = Collections.newSetFromMap(new IdentityHashMap<>());
        for (ScannedEntry entry : entries) {
            ItemStack stack = tabStack(entry);
            if (stack == null) {
                LOGGER.warn("[AnnoLib] Cannot add {} to creative tab {}: it has no item or auto BlockItem",
                        entry, event.getTabKey().location());
                continue;
            }
            boolean alreadyPresent = event.getParentEntries().stream()
                    .anyMatch(existing -> existing.getItem() == stack.getItem());
            if (!alreadyPresent && added.add(stack.getItem())) {
                event.accept(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            }
        }
    }

    private static ItemStack tabStack(ScannedEntry entry) {
        if (entry.spawnEggItem() != null) {
            return entry.spawnEggItem().getDefaultInstance();
        }
        if (entry.value() instanceof Item item) {
            return item.getDefaultInstance();
        }
        if (entry.value() instanceof Block) {
            Item blockItem = entry.blockItemValue();
            return blockItem == null ? null : blockItem.getDefaultInstance();
        }
        return null;
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(AnnoLib::applyFlammables);
    }

    private void onLoadComplete(FMLLoadCompleteEvent event) {
        ensurePrepared();
        long registered = ENTRIES.stream().filter(entry -> entry.value() != null).count();
        LOGGER.info("[AnnoLib] Finished: {} of {} entries registered, {} creative tabs defined",
                registered, ENTRIES.size(), TABS.size());

        for (ResourceLocation tabId : TAB_CONTENTS.keySet()) {
            if (!BuiltInRegistries.CREATIVE_MODE_TAB.containsKey(tabId)) {
                LOGGER.warn("[AnnoLib] Creative tab {} is referenced by entries but was not registered", tabId);
            }
        }
    }

    private static void applyFlammables() {
        FireBlock fire = null;
        for (ScannedEntry entry : ENTRIES) {
            ScannedEntry.FlammableData data = entry.flammable();
            if (data == null) {
                continue;
            }
            Block block;
            if (entry.value() instanceof Block value) {
                block = value;
            } else if (entry.value() instanceof BlockItem blockItem) {
                block = blockItem.getBlock();
            } else {
                throw new AnnoLibException("@Flammable requires a Block or BlockItem entry: " + entry);
            }
            if (fire == null) {
                fire = (FireBlock) Blocks.FIRE;
            }
            fire.setFlammable(block, data.encouragement(), data.flammability());
            LOGGER.debug("[AnnoLib] Applied flammability {} to {}", data, entry);
        }
    }

    private static synchronized void ensurePrepared() {
        if (prepared) {
            return;
        }
        if (!scanned) {
            throw new AnnoLibException("Registration started before annotation scanning finished");
        }

        Map<ResourceKey<? extends Registry<?>>, Map<ResourceLocation, ScannedEntry>> seen = new LinkedHashMap<>();
        for (ScannedEntry entry : ENTRIES) {
            RegistryType type = resolveRegistryType(entry);
            entry.setRegistryType(type);

            if (!type.valueType().isAssignableFrom(entry.declaredType())) {
                throw new AnnoLibException("Entry " + entry + " is a " + entry.declaredType().getName()
                        + ", but registry " + type.registryKey().location()
                        + " expects " + type.valueType().getName());
            }

            BY_REGISTRY.computeIfAbsent(type.registryKey(), key -> new ArrayList<>()).add(entry);
            ScannedEntry previous = seen
                    .computeIfAbsent(type.registryKey(), key -> new LinkedHashMap<>())
                    .putIfAbsent(entry.id(), entry);
            if (previous != null) {
                throw new AnnoLibException("Duplicate entry id " + entry.id() + " in registry "
                        + type.registryKey().location() + ": " + previous.source() + " and " + entry.source());
            }
        }

        Set<ResourceLocation> itemIds = new HashSet<>();
        for (ScannedEntry entry : ENTRIES) {
            if (entry.registryType().registryKey().location().equals(Registries.ITEM.location())) {
                itemIds.add(entry.id());
            }
        }
        for (ScannedEntry entry : ENTRIES) {
            if (entry.registryType().registryKey().location().equals(Registries.BLOCK.location())
                    && entry.blockItem() && itemIds.contains(entry.id())) {
                throw new AnnoLibException("Auto BlockItem " + entry.id() + " for " + entry
                        + " conflicts with an item entry; set blockItem = false or rename");
            }
        }

        Set<ResourceLocation> tabIds = new HashSet<>();
        Map<ResourceLocation, ScannedEntry> annotatedTabs = seen.get(Registries.CREATIVE_MODE_TAB);
        for (ScannedTab tab : TABS) {
            if (!tabIds.add(tab.id())) {
                throw new AnnoLibException("Duplicate creative tab " + tab.id() + " (source: " + tab.source() + ")");
            }
            if (annotatedTabs != null && annotatedTabs.containsKey(tab.id())) {
                throw new AnnoLibException("Creative tab " + tab.id() + " from " + tab.source()
                        + " conflicts with a @Register entry for the same id");
            }
        }

        for (ScannedEntry entry : ENTRIES) {
            if (entry.spawnEgg() != null) {
                ResourceLocation spawnEggTab = entry.spawnEgg().tabId(entry.namespace());
                if (spawnEggTab == null) {
                    spawnEggTab = entry.tabId();
                }
                if (spawnEggTab != null) {
                    TAB_CONTENTS.computeIfAbsent(spawnEggTab, key -> new ArrayList<>()).add(entry);
                }
                continue;
            }

            ResourceLocation tabId = entry.tabId();
            if (tabId == null) {
                continue;
            }
            boolean itemRegistry = entry.registryType().registryKey().location().equals(Registries.ITEM.location());
            boolean blockRegistry = entry.registryType().registryKey().location().equals(Registries.BLOCK.location());
            if (!itemRegistry && !blockRegistry) {
                throw new AnnoLibException("Entry " + entry + " uses tab = \"" + entry.tab()
                        + "\", but only item and block entries can be added to creative tabs");
            }
            if (blockRegistry && !entry.blockItem()) {
                throw new AnnoLibException("Block " + entry + " uses tab = \"" + entry.tab()
                        + "\" with blockItem = false, so there is no item to add");
            }
            TAB_CONTENTS.computeIfAbsent(tabId, key -> new ArrayList<>()).add(entry);
        }

        BY_REGISTRY.values().forEach(list -> list.sort(Comparator.comparing(entry -> entry.id().getPath())));
        LOGGER.info("[AnnoLib] Prepared {} entries for {} registries and {} creative tabs",
                ENTRIES.size(), BY_REGISTRY.size(), TABS.size());
        BY_REGISTRY.forEach((key, list) -> LOGGER.debug("[AnnoLib]   {}: {}", key.location(), list.size()));
        // Publish preparation only after every map and list is ready.
        prepared = true;
    }

    private static RegistryType resolveRegistryType(ScannedEntry entry) {
        RegistryType byRegistry = null;
        if (entry.explicitRegistry() != null) {
            ResourceLocation registryId;
            try {
                registryId = ResourceLocation.parse(entry.explicitRegistry());
            } catch (Exception e) {
                throw new AnnoLibException("Invalid registry id \"" + entry.explicitRegistry() + "\" on " + entry.source(), e);
            }
            ResourceKey<? extends Registry<?>> key = ResourceKey.createRegistryKey(registryId);
            byRegistry = RegistryType.byKey(key);
            if (byRegistry == null) {
                throw new AnnoLibException("No RegistryType registered for registry " + registryId
                        + " (entry " + entry + "). Call RegistryType.register(...) before registration.");
            }
        }

        RegistryType byType = null;
        if (entry.explicitType() != null) {
            byType = RegistryType.byClass(entry.explicitType());
            if (byType == null) {
                byType = RegistryType.infer(entry.explicitType());
            }
            if (byType == null) {
                throw new AnnoLibException("No RegistryType registered for value type "
                        + entry.explicitType().getName() + " (entry " + entry + ")");
            }
        }

        if (byRegistry != null && byType != null
                && !byRegistry.registryKey().location().equals(byType.registryKey().location())) {
            throw new AnnoLibException("Conflicting registry types for " + entry + ": registry "
                    + byRegistry.registryKey().location() + " vs type " + byType.registryKey().location());
        }

        RegistryType inferred = RegistryType.infer(entry.declaredType());
        RegistryType result = byRegistry != null ? byRegistry : (byType != null ? byType : inferred);
        if (result == null) {
            throw new AnnoLibException("Cannot determine the registry for " + entry
                    + " (declared type " + entry.declaredType().getName()
                    + "). Use @Register(type = ...) or @Register(registry = \"...\").");
        }
        return result;
    }

    /**
     * Returns the registered value for a class-level {@code @Register} entry.
     * Field entries are available through the field itself.
     */
    public static <T> T get(Class<T> annotatedClass) {
        if (!scanned) {
            throw new IllegalStateException("AnnoLib has not scanned annotations yet");
        }
        ScannedEntry entry = BY_ANNOTATED_CLASS.get(annotatedClass);
        if (entry == null) {
            throw new IllegalArgumentException("No class-level @Register entry for " + annotatedClass.getName());
        }
        if (entry.value() == null) {
            throw new IllegalStateException("Entry " + entry.id() + " has not been registered yet");
        }
        return annotatedClass.cast(entry.value());
    }

    /** Returns the auto-generated BlockItem for a block entry, or {@code null}. */
    public static Item getBlockItem(Block block) {
        return BLOCK_ITEMS.get(block);
    }

    /** Internal accessor used by the datagen integration. */
    public static List<ScannedEntry> allEntries() {
        if (!scanned) {
            return List.of();
        }
        return List.copyOf(ENTRIES);
    }

    /** Internal accessor used by the datagen integration. */
    public static List<ScannedTab> allTabs() {
        if (!scanned) {
            return List.of();
        }
        return List.copyOf(TABS);
    }

    /** Internal accessor used by the datagen integration. */
    public static List<ScannedLang> allLangs() {
        if (!scanned) {
            return List.of();
        }
        return List.copyOf(LANGS);
    }

    /** Internal accessor used by the datagen integration. */
    public static List<ScannedRecipe> allRecipes() {
        if (!scanned) {
            return List.of();
        }
        return List.copyOf(RECIPES);
    }
}
