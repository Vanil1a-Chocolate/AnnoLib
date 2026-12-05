# AnnoLib

[简体中文](README.md) | **English**

An annotation-driven registration library for NeoForge **1.21.1**.

- **AnnoLib** (`annolib`): annotations for registration, language/model datagen, creative tabs, spawn eggs, recipes, data maps, commands, key mappings, configs, network packets, registration interception, item attributes, components, and tooltips.

- Minecraft: **1.21.1**
- NeoForge: **21.1.222+**
- Java: **21**
- AnnoLib mod id: `annolib`

## Features

- **Annotation-driven registration**: put `@Register` on a static field or class; AnnoLib registers it in the owning mod's namespace.
- **Field and class entries**: static fields give full control over constructors and `Item.Properties`; class entries support a no-arg constructor.
- **Registry inference**: `Item`, `Block`, `EntityType`, and many other common registry types are inferred from the field/class type. Custom registry types are supported.
- **Automatic BlockItem**: blocks register a matching `BlockItem` by default; this can be disabled.
- **Language datagen**: `@Translation` writes `en_us.json`, `zh_cn.json`, and any additional locale; `@Lang` writes arbitrary translation keys without `@Register`.
- **Model datagen**: item models, blockstates, `cube_all`, stairs/slab/fence models, and BlockItem models.
- **Texture datagen**: `@Texture` copies static PNGs; `@AnimatedTexture` composes frame PNGs into a vertical texture and writes `.png.mcmeta`.
- **Spawn eggs and entity attributes**: `@SpawnEgg` registers the egg item; `@EntityAttributes` registers default entity attributes.
- **Tags**: `@Tag` generates item/block tags, including `c:` common tags and explicit targets for existing entries.
- **Recipes**: `@ShapedRecipe` / `@ShapelessRecipe` generate crafting recipes; `@CookingRecipe` / `@StonecuttingRecipe` generate cooking and stonecutting recipes with advancements.
- **Data maps**: `@Fuel` / `@Compostable` generate NeoForge data maps; `@Flammable` configures block fire behavior.
- **Commands and keys**: `@Command` registers server commands; `@KeyMapping` registers client key mappings.
- **Configs**: `@Config` registers `ModConfigSpec` instances on the owning mod container.
- **Packets**: `@Packet` / `@PacketHandler` provide annotation-driven payload registration and codecs.
- **Stable interception**: `@Intercept` adds before/after hooks to AnnoLib-managed entries; `@Register(factory = ...)` supports safe wrapping.
- **Item attributes/components/tooltips**: `@ItemAttributes` adds attributes through NeoForge events; `@ItemComponents` modifies default data components; `@ItemTooltip` appends descriptions through `ItemTooltipEvent`.
- **Optional Mixin behaviors**: `annolib-mixin` adds `@MixinItemBehavior` interception for `Item.use` / `Item.useOn` on any item.
- **Startup validation**: duplicate ids, invalid ids, non-static fields, null fields, missing constructors, and unknown registries fail with clear errors.

## Annotation overview

### AnnoLib annotations

| Annotation | Target | Purpose |
| --- | --- | --- |
| `@Register` | field / class | Register an entry, infer its registry, auto-register BlockItems, use a safe factory, add it to a creative tab |
| `@Translation` | field / class | Generate `en_us`, `zh_cn`, and other locale keys |
| `@Lang` | field / class | Generate language entries for arbitrary translation keys without `@Register` |
| `@Model` | field / class | Generate item/block models and blockstates; `type` supports `CUBE_ALL`, `STAIRS`, `SLAB`, `FENCE` |
| `@Texture` | field / class | Copy a static PNG into generated resources for `@Model` |
| `@AnimatedTexture` | field / class | Compose frame PNGs into a vertical texture and write `.png.mcmeta`; also supports an existing strip |
| `@SpawnEgg` | `EntityType` field / class | Register a spawn egg with colors, model, language, and optional creative tab |
| `@EntityAttributes` | class | Register default entity attributes through `EntityAttributeCreationEvent` |
| `@Tag` | field / class | Generate ITEM / BLOCK tags, including `targets` for existing entries |
| `@ShapedRecipe` | field / class | Generate a shaped recipe and advancement |
| `@ShapelessRecipe` | field / class | Generate a shapeless recipe and advancement |
| `@CookingRecipe` | field / class | Generate smelting/blasting/smoking/campfire recipes |
| `@StonecuttingRecipe` | field / class | Generate stonecutting recipes |
| `@Fuel` | Item / Block field / class | Generate a furnace fuel data map entry |
| `@Compostable` | Item / Block field / class | Generate a compostable data map entry |
| `@Flammable` | Block / BlockItem field / class | Configure block fire behavior during common setup |
| `@CreativeTab` | class | Define a custom creative tab |
| `@Command` | class | Register a Brigadier root command; the class implements `AnnoCommand` |
| `@KeyMapping` | field | Register a client `KeyMapping` |
| `@Config` | field | Register a `ModConfigSpec` on the owning mod container |
| `@Packet` | record class | Declare an annotation-driven network packet |
| `@PacketHandler` | class | Declare a packet handler |
| `@Intercept` | class | Intercept AnnoLib-managed entries with mod/id/registry filters and before/after hooks |
| `@ItemAttributes` | class | Add attribute modifiers to any item through `ItemAttributeModifierEvent` |
| `@ItemComponents` | class | Modify default data components of any item through `ModifyDefaultComponentsEvent` |
| `@ItemTooltip` | class | Append tooltip lines to any item through `ItemTooltipEvent` |
| `@MixinItemBehavior` | class | Optional Mixin module; intercept `Item.use` / `Item.useOn` on any item |

### Helper types

| Type | Purpose |
| --- | --- |
| `ModelType` | `CUBE_ALL` / `STAIRS` / `SLAB` / `FENCE` |
| `TagType` | `ITEM` / `BLOCK` |
| `PacketDirection` | `PLAY_TO_SERVER` / `PLAY_TO_CLIENT` |
| `RegistryType` | Custom registry mapping and type inference |
| `AnnoCommand` | Builder interface for `@Command` classes |
| `EntryInterceptor` | Before/after callback interface for `@Intercept` classes |
| `EntryContext` | Interceptor context: mod, id, registry, declared type, current value |
| `EntryFactory` | Factory interface for `@Register(factory = ...)` |
| `EntryFactoryContext` | Factory context: mod, id, registry, declared type |
| `ItemComponentsHandler` | Component modifier callback for `@ItemComponents` |
| `EntityAttributesHandler` | Default attribute builder for `@EntityAttributes` |
| `ItemTooltipHandler` | Tooltip append callback for `@ItemTooltip` |
| `ItemUseHandler` | `Item.use` callback for `@MixinItemBehavior` |
| `ItemUseOnHandler` | `Item.useOn` callback for `@MixinItemBehavior` |
| `MixinUseContext` | Context for Mixin `Item.use` |
| `AnnoPackets` | Runtime packet sending helpers; included in the `annolib` implementation jar, not in `annolib-api` |

> Most datagen annotations (`@Translation`, `@Model`, `@Tag`, `@ShapedRecipe` / `@ShapelessRecipe`) must be placed on the same field or class as `@Register`.

## Project layout

```text
anno/
├── api/         # annolib-api: annotations and public API; not a mod
├── annolib/     # NeoForge implementation and mod jar; embeds the API classes
├── annolib-mixin/ # optional Mixin behavior extension
├── testmod/     # example mod
├── README.md
└── README.en.md
```

## Build

```bash
# Windows
gradlew.bat build

# Generate test mod data
gradlew.bat :testmod:runData

# Start the test client
gradlew.bat :testmod:runClient
```

## Release and installation

Release artifacts:

```text
annolib/build/libs/annolib-1.5.0.jar          # NeoForge mod; contains the API classes
annolib/build/libs/annolib-1.5.0-sources.jar
annolib-mixin/build/libs/annolib-mixin-1.5.0.jar # optional Mixin behavior extension
annolib-mixin/build/libs/annolib-mixin-1.5.0-sources.jar
api/build/libs/annolib-api-1.5.0.jar          # optional compile-time API artifact
api/build/libs/annolib-api-1.5.0-sources.jar
```

Only these jars are needed at runtime:

```text
mods/
├── annolib-1.5.0.jar
├── scannerlib-neoforge-1.1.0.jar
└── annolib-mixin-1.5.0.jar   # optional; only for Mixin behavior support
```

`annolib` declares `scannerlib >= 1.1.0` in `neoforge.mods.toml`. ScannerLib is not embedded in the AnnoLib jar.

`annolib-api` is a normal compile-time jar for other libraries/mods. It is **not** a standalone mod and must not be placed in `mods/`; the `annolib` mod jar already contains the API classes.

> The current `annolib-api` still references NeoForge/Minecraft types. Fabric support is planned for a later version.

See [`CHANGELOG.md`](CHANGELOG.md) for version notes.

## Using AnnoLib in another mod

### 1. Add the dependency

Publish AnnoLib to your local Maven repository:

```bash
gradlew.bat :annolib:publishToMavenLocal
```

Then add it to your `build.gradle`:

```groovy
repositories {
    mavenLocal()
    // Or use the generated local Maven repository:
    // maven { url = uri("path/to/anno/annolib/repo") }
}

dependencies {
    implementation "io.anno:annolib:1.5.0"
}
```

For libraries that only need the API surface:

```groovy
dependencies {
    compileOnly "io.anno:annolib-api:1.5.0"
}
```

A runtime installation still needs the `annolib` mod jar; `annolib-api` is not installed as a mod.

For a Gradle multi-project setup like `testmod`:

```groovy
dependencies {
    compileOnly project(':api')
    compileOnly project(':annolib')
    localRuntime project(':api')
    localRuntime project(':annolib')
}
```

> `annolib`'s `neoforge.mods.toml` declares its runtime dependency; NeoForge reports a missing dependency at startup.

### 2. Declare the runtime dependency

In your `src/main/resources/META-INF/neoforge.mods.toml`:

```toml
[[dependencies.your_mod_id]]
modId = "annolib"
type = "required"
versionRange = "[1.5.0,)"
ordering = "AFTER"
side = "BOTH"
```

### 3. Start using it

No initialization code is required. Write entries directly:

```java
public final class ModItems {
    @Register("ruby")
    @Translation(en = "Ruby", zhCn = "红宝石")
    public static final Item RUBY = new Item(new Item.Properties());
}
```

AnnoLib processes `@Register` entries during startup and registers them as `your_mod_id:ruby`.

## Annotation reference

### `@Register`

| Attribute | Default | Description |
| --- | --- | --- |
| `value` | `""` | Registry path after the namespace. Empty derives a snake_case name from the field or class. May also be `"namespace:path"`. |
| `namespace` | `""` | Namespace; defaults to the mod that owns the class. |
| `registry` | `""` | Explicit registry id, such as `"minecraft:item"` or `"mymod:custom"`. |
| `type` | `Object.class` | Explicit registry value type, such as `Item.class`; inferred when omitted. |
| `tab` | `""` | Creative tab id. A value without a namespace uses the entry's namespace, e.g. `"main"`; use `"minecraft:building_blocks"` for a vanilla tab. |
| `blockItem` | `true` | For blocks, auto-register a `BlockItem` with the same id. Set `false` if you register it yourself. |
| `factory` | `EntryFactory.class` | Optional factory that creates the final registered object. The field must be empty and non-final. |

Supported targets:

```java
// Static field (recommended)
@Register("ruby")
public static final Item RUBY = new Item(new Item.Properties());

// Class (requires a no-arg constructor)
@Register("ruby_sword")
public class RubySword extends SwordItem {
    public RubySword() {
        super(Tiers.DIAMOND, new Item.Properties());
    }
}
```

### Safe wrapping: `@Register(factory = ...)`

To wrap an item in a custom subclass before registration, let a factory create the final object. Do not construct an object and then replace it:

```java
@Register(value = "ruby_wrapped", factory = RubyItemFactory.class)
@Translation(en = "Wrapped Ruby", zhCn = "包装红宝石")
@Model(texture = "item/ruby")
public static Item RUBY_WRAPPED; // filled by AnnoLib
```

```java
public final class RubyItemFactory implements EntryFactory {
    @Override
    public Object create(EntryFactoryContext context) {
        return new WrappedRubyItem(new Item.Properties().stacksTo(16));
    }
}
```

- The factory field must be `static`, non-final, and initially empty. AnnoLib fills it after registration.
- The factory needs a no-arg constructor; its result must match the field type and registry.
- Construct the final object only once. In NeoForge 1.21.1, constructing an `Item` / `Block` creates an intrusive holder; discarding a constructed instance causes `Some intrusive holders were not registered` at startup.
- Factory entries currently support fields only, not class entries.

Automatic id conversion examples:

- `RUBY_SWORD` -> `ruby_sword`
- `RubySword` -> `ruby_sword`
- `rubySword` -> `ruby_sword`

### `@Intercept`

Add before/after logic to AnnoLib-managed `@Register` entries:

```java
@Intercept(
        mods = {"testmod"},
        ids = {"testmod:ruby_wrapped"},
        registries = {"minecraft:item"},
        priority = 0
)
public final class RubyWrappedInterceptor implements EntryInterceptor {
    @Override
    public void beforeRegister(EntryContext context) {
        // Before registration: mutate the current object in place.
    }

    @Override
    public void afterRegister(EntryContext context) {
        // After registration: read-only.
    }
}
```

- `mods`: match the owner mod id or namespace; empty means any.
- `ids`: match registry ids; a trailing `*` is a prefix wildcard; empty means any.
- `registries`: match registry ids such as `minecraft:item` or `item`; empty means any.
- `priority`: higher values run first in `beforeRegister`; `afterRegister` runs in reverse order.
- `beforeRegister` can mutate the current object in place, but cannot return a replacement.
- To wrap an item/block, use `@Register(factory = ...)` instead of constructing an extra object.
- `@Intercept` only applies to AnnoLib-managed entries; it does not intercept vanilla or independently registered third-party objects.

`EntryContext` provides:

```java
context.modId();        // owning mod
context.id();           // registry id
context.registryKey();  // registry key
context.declaredType(); // field/class declared type
context.field();        // whether this is a field entry
context.source();       // source location
context.value();        // current object; afterRegister sees the registered object
```

### `@MixinItemBehavior`

`annolib-mixin` is an optional Mixin behavior module. It intercepts `Item.use` / `Item.useOn` on vanilla and modded items. It is not a dependency of the main AnnoLib jar; install `annolib-mixin-1.5.0.jar` only if you need it.

```java
@MixinItemBehavior(items = "minecraft:diamond_sword")
public final class DiamondSwordBehavior implements ItemUseHandler {
    @Override
    public InteractionResultHolder<ItemStack> use(MixinUseContext context) {
        // null means: continue vanilla/mod behavior
        return null;
    }
}
```

- `mods` / `items` / `tags` filter matching items; `items` accepts a trailing `*` wildcard.
- Higher `priority` values run first.
- Implement `ItemUseHandler` for `Item.use`; implement `ItemUseOnHandler` for `Item.useOn`.
- Return `null` to continue; return a result to cancel the original method.
- It intercepts behavior without replacing the `Item` object.
- Only `Item.use` and `Item.useOn` are supported in this first version. There is no global registry replacement.
- The module depends on `annolib` and `scannerlib`; do not install it if you do not need Mixin behavior.

### `@Translation`

```java
@Register("ruby_apple")
@Translation(
    en = "Ruby Apple",
    zhCn = "红宝石苹果",
    value = {"ja_jp=ルビーアップル"}
)
public static final Item RUBY_APPLE = ...;
```

- Empty `en` is derived from the id, e.g. `ruby_sword` -> `Ruby Sword`.
- Empty `zhCn` does not generate a Chinese key.
- `value` supports arbitrary locales in `locale=text` form (or `locale:text`).

### `@Lang`

Generate language entries for arbitrary translation keys; no `@Register` is required:

```java
@Lang(key = "tooltip.testmod.mana", en = "Mana", zhCn = "魔力")
public final class WeaponLang {
}

@Lang(entries = {
        @Lang.Entry(key = "tooltip.testmod.mana", en = "Mana", zhCn = "魔力"),
        @Lang.Entry(key = "tooltip.testmod.weapon", en = "AnnoLib Weapon", zhCn = "AnnoLib 武器")
})
public final class WeaponLang {
}
```

- Supports `en` / `zhCn` / `other = {"ja_jp=マナ"}`.
- Empty `en` falls back to a humanized last key segment.
- Duplicate keys in the same mod fail during startup.
- Useful for tooltips, command messages, config comments, and GUI text.

### `@Model`

```java
@Register("ruby_sword")
@Model(handheld = true) // use the item/handheld parent
public static final Item RUBY_SWORD = ...;

@Register("ruby")
@Model(texture = "item/custom_ruby") // custom texture
public static final Item CUSTOM_RUBY = ...;

@Register("special_block")
@Model(generate = false) // provide your own blockstate/model
public static final Block SPECIAL_BLOCK = ...;

@Register("ruby_stairs")
@Model(type = ModelType.STAIRS)
public static final Block RUBY_STAIRS = new StairBlock(...);

@Register("ruby_slab")
@Model(type = ModelType.SLAB)
public static final Block RUBY_SLAB = new SlabBlock(...);

@Register("ruby_fence")
@Model(type = ModelType.FENCE)
public static final Block RUBY_FENCE = new FenceBlock(...);
```

- Default item texture: `<namespace>:item/<id>`
- Default block texture: `<namespace>:block/<id>`
- If a texture does not exist, datagen **skips** that model with a warning instead of failing the whole run.
- `type` supports `CUBE_ALL` (default), `STAIRS`, `SLAB`, `FENCE`:
  - `CUBE_ALL`: `cube_all` block model and a simple blockstate.
  - `STAIRS`: straight/inner/outer models and full facing blockstates; the block must be a `StairBlock`.
  - `SLAB`: bottom/top/double models and blockstates; the block must be a `SlabBlock`.
  - `FENCE`: post/side models, multipart blockstate, and inventory model; the block must be a `FenceBlock`.
- Stairs, slabs, and fences currently use one texture for all faces. Use `generate = false` if you need separate side/top/bottom textures.
- Other custom block shapes should use `generate = false`.

### `@Texture` / `@AnimatedTexture`

`@Texture` copies a static PNG; `@AnimatedTexture` composes frame PNGs into a vertical strip and writes `.png.mcmeta`:

```java
@Register("ruby")
@Model
@Texture(source = "assets/testmod/textures/item/ruby.png")
public static final Item RUBY = ...;

@Register("ruby_animated")
@Model
@AnimatedTexture(
        frames = {
                "assets/testmod/textures/item/ruby.png",
                "assets/testmod/textures/item/ruby_apple.png"
        },
        frametime = 10
)
public static final Item RUBY_ANIMATED = ...;
```

- `source` / `frames` / `strip` are relative to `src/main/resources`; `src/main/animations` is tried as a fallback.
- Empty `target` uses `item/<id>` for items and `block/<id>` for blocks.
- `@Texture` copies a static PNG.
- `@AnimatedTexture` supports three modes:
  - `frames = {...}`: compose a vertical PNG and write `frames`, `frametime`, and `interpolate`.
  - `strip = "...png"`: copy a pre-composed strip and only write `.mcmeta`.
  - Both empty: only write `.mcmeta`; the target PNG must already exist.
- All frames must be square and the same size; `frametime` is in ticks (20 ticks = 1 second).
- Output: `src/generated/resources/assets/<modid>/textures/<target>.png` and `.png.mcmeta`.
- When `@Model(texture = ...)` is empty, the model uses the generated target automatically.
- GIF conversion is not included in this version; export GIFs to frame PNGs first.

### `@SpawnEgg`

```java
@Register("ruby_cow")
@Translation(en = "Ruby Cow", zhCn = "红宝石牛")
@SpawnEgg(background = 0x8B0000, highlight = 0xFF5555, tab = "testmod:main")
public static final EntityType<Cow> RUBY_COW = EntityType.Builder
        .of(Cow::new, MobCategory.CREATURE)
        .sized(0.9F, 1.4F)
        .build("ruby_cow");
```

- Only valid on an `EntityType` entry. It registers an egg item in the same namespace with default id `<entity id>_spawn_egg`.
- `value` overrides the egg id; `background` / `highlight` are `0xRRGGBB` colors.
- `tab` assigns the egg to a creative tab; if omitted, it falls back to `@Register(tab = "...")`. The entity itself is not added to the tab.
- Generates the egg language key (`<entity name> Spawn Egg`) and an item model with parent `minecraft:item/template_spawn_egg`.
- Uses NeoForge's `DeferredSpawnEggItem`; the entity is registered before the item registry, so no manual deferred supplier is needed.
- Entity attributes, spawn rules, and renderers are still largely the mod's responsibility. Entity attributes can be registered with `@EntityAttributes`; the test mod also registers a `CowRenderer`.

### `@EntityAttributes`

Register default attributes for entity types:

```java
@EntityAttributes(entities = "testmod:ruby_cow")
public final class RubyCowAttributes implements EntityAttributesHandler {
    @Override
    public AttributeSupplier.Builder create(EntityType<? extends LivingEntity> type) {
        return Cow.createAttributes().add(Attributes.MAX_HEALTH, 30.0D);
    }
}
```

- The class must implement `EntityAttributesHandler` and have a no-arg constructor.
- `entities` accepts multiple ids; a value without a namespace uses the owning mod.
- Higher `priority` values run first; the first successful handler wins.
- A handler that returns `null` or throws is skipped and the next handler is tried.
- The target entity type must not already have a default attribute supplier; NeoForge rejects duplicates.
- This only handles `EntityAttributeCreationEvent`; spawn rules and renderers remain separate.

### `@Tag`

```java
@Tag("c:gems/ruby")
@Register("ruby")
@Translation(en = "Ruby", zhCn = "红宝石")
public static final Item RUBY = ...;

@Tag(value = "c:storage_blocks/ruby", type = {TagType.BLOCK, TagType.ITEM})
@Register("ruby_block")
@Translation(en = "Block of Ruby", zhCn = "红宝石块")
public static final Block RUBY_BLOCK = ...;
```

- `value` supports one or more tags.
- `type` supports `TagType.ITEM` / `TagType.BLOCK`; default is `ITEM`.
- A tag without a namespace uses the entry's namespace; `c:` is used for common tags.
- For block entries, the `ITEM` tag uses the auto-generated BlockItem; if `blockItem = false`, it is skipped with a warning.
- `runData` writes to `data/<namespace>/tags/item/...` or `data/<namespace>/tags/block/...`.

Tags can also target existing entries:

```java
@Tag(value = "c:gems", targets = {"minecraft:diamond", "minecraft:emerald"})
public final class GemTags {
}
```

- `targets` contains item/block ids; ids without a namespace use the annotation owner's namespace.
- Empty `targets` keeps the original behavior: tag the `@Register` entry.
- Unregistered targets log a warning during datagen and are skipped.
- With `type = ITEM`, targets are item ids; with `type = BLOCK`, targets are block ids.

### `@ShapedRecipe` / `@ShapelessRecipe`

```java
@ShapedRecipe(
        pattern = {"###", "###", "###"},
        key = {"#=testmod:ruby"}
)
@Register("ruby_block")
public static final Block RUBY_BLOCK = ...;

@ShapelessRecipe(ingredients = "testmod:ruby_block", count = 9)
@Register("ruby")
public static final Item RUBY = ...;
```

- Empty `result` uses the annotated entry's id.
- Empty `id` uses the result path.
- `count` supports 1-99.
- Shaped recipes: `pattern` has 1-3 rows of 1-3 characters; space is an empty slot; `key` entries are `symbol=item` or `symbol=#tag`.
- Shapeless recipes: each `ingredients` entry is an item id or `#tag`; repeat an entry to require multiple items.
- Item ids without a namespace use the entry's namespace.
- The recipe category is currently fixed at `RecipeCategory.MISC`; write JSON directly if you need another category.

### `@CookingRecipe` / `@StonecuttingRecipe`

Generate cooking and stonecutting recipes; no `@Register` is required:

```java
@CookingRecipe(
        type = CookingRecipe.Type.SMELTING,
        input = "testmod:ruby",
        result = "minecraft:redstone",
        experience = 0.7F
)
public final class RubySmeltingRecipe {
}

@StonecuttingRecipe(
        input = "testmod:ruby_block",
        result = "testmod:ruby_slab",
        count = 2
)
public final class RubySlabStonecuttingRecipe {
}
```

- `type` supports `SMELTING` / `BLASTING` / `SMOKING` / `CAMPFIRE`.
- `input` accepts `#tag`; a value without a namespace uses the owning mod.
- A `cookingTime` below 1 uses the type default: smelting 200, blasting/smoking 100, campfire 600.
- `experience` is 0.0-1.0; `count` is 1-99.
- Empty `id` derives `result_from_input_type`; set distinct ids for multiple recipes.
- Recipes and advancements are generated; result items are not registered.

### `@Fuel` / `@Compostable` / `@Flammable`

```java
@Fuel(burnTime = 1600)
@Register("ruby")
public static final Item RUBY = ...;

@Compostable(chance = 0.65F, villager = true)
@Register("ruby_apple")
public static final Item RUBY_APPLE = ...;

@Flammable(encouragement = 5, flammability = 20)
@Register("ruby_fence")
public static final Block RUBY_FENCE = ...;
```

- `@Fuel(burnTime = ...)`: adds the item to `neoforge:data_maps/item/furnace_fuels.json`; burn time is in ticks, 200 ticks per item smelted.
- `@Compostable(chance = ..., villager = ...)`: adds the item to `neoforge:data_maps/item/compostables.json`; `chance` is 0-1 and `villager` controls whether farmers can use it.
- `@Flammable(encouragement = ..., flammability = ...)`: NeoForge 1.21.1 has no flammability data map, so AnnoLib calls `FireBlock#setFlammable` during common setup. `encouragement` controls fire spread speed and `flammability` controls burn odds; common values are `5` / `20`.
- `@Fuel` / `@Compostable` can be on `Item` or `Block` entries; blocks use their generated BlockItem. `@Flammable` can be on `Block` or `BlockItem` entries.
- With `blockItem = false`, `@Fuel` / `@Compostable` are skipped with a warning.

### `@ItemAttributes`

Add attribute modifiers to any registered item, including vanilla and modded items. This example gives every sword in `#minecraft:swords` 2 attack damage and 10 points of a custom mana attribute:

```java
// Register the custom attribute first; descriptionId uses attribute.<namespace>.<path>
@Register("mana")
@Translation(en = "Mana", zhCn = "魔力")
public static final Attribute MANA = new RangedAttribute(
        "attribute.testmod.mana", 0.0D, 0.0D, 1000.0D).setSyncable(true);

@ItemAttributes(
        tags = "minecraft:swords",
        value = {
                @ItemAttributes.Modifier(
                        attribute = "minecraft:generic.attack_damage",
                        amount = 2.0,
                        operation = AttributeModifier.Operation.ADD_VALUE,
                        slot = EquipmentSlotGroup.MAINHAND
                ),
                @ItemAttributes.Modifier(
                        attribute = "testmod:mana",
                        amount = 10.0,
                        operation = AttributeModifier.Operation.ADD_VALUE,
                        slot = EquipmentSlotGroup.MAINHAND
                )
        }
)
public final class VanillaSwordTweaks {
}
```

- `mods` / `items` / `tags` filter target items; `items` accepts a trailing `*` wildcard.
- `value` can contain multiple `@ItemAttributes.Modifier` entries.
- `attribute` defaults to the `minecraft` namespace when omitted.
- An empty `id` generates a stable modifier id; set it manually to override.
- Applied at runtime through `ItemAttributeModifierEvent`; the item object is not replaced.
- `tags` filtering runs during attribute queries, when item tags are loaded.
- A missing attribute logs one warning and is skipped; it does not crash the client/server.

### `@ItemTooltip`

Append tooltip lines to any item through NeoForge's `ItemTooltipEvent`; no Mixin is needed:

```java
@ItemTooltip(tags = "minecraft:swords")
public final class WeaponTooltip implements ItemTooltipHandler {
    @Override
    public void append(ItemTooltipEvent event) {
        double mana = event.getItemStack().getAttributeModifiers().modifiers().stream()
                .filter(entry -> entry.attribute().value() == ModAttributes.MANA)
                .mapToDouble(entry -> entry.modifier().amount())
                .sum();
        if (mana > 0.0D) {
            event.getToolTip().add(Component.translatable("attribute.testmod.mana")
                    .append(Component.literal(": +" + mana)));
        }
    }
}
```

- The class must implement `ItemTooltipHandler` and have a no-arg constructor.
- `mods` / `items` / `tags` filter target items; `items` accepts a trailing `*` wildcard.
- Higher `priority` values run first.
- The handler can read the current item's attributes, components and data to build a dynamic description.
- It only changes tooltips; it does not replace registry objects or item behavior.

### `@ItemComponents`

Modify default data components of any item:

```java
@ItemComponents(items = "minecraft:apple")
public final class AppleComponents implements ItemComponentsHandler {
    @Override
    public void modify(Item item, DataComponentPatch.Builder builder) {
        builder.set(DataComponents.MAX_STACK_SIZE, 16);
    }
}
```

- The class must implement `ItemComponentsHandler` and have a no-arg constructor.
- `mods` / `items` filter target items; `items` accepts a trailing `*` wildcard.
- Applied through `ModifyDefaultComponentsEvent` after registration, for vanilla and modded items.
- Only modifies components; it does not replace the `Item` object or break item identity.
- Item tags may not be bound at this stage, so `tags` filtering is not supported.

### `@Command`

```java
@Command(value = "ruby", permission = 0)
public final class RubyCommand implements AnnoCommand {
    @Override
    public void build(LiteralArgumentBuilder<CommandSourceStack> root, CommandBuildContext context) {
        root.executes(ctx -> {
            ctx.getSource().sendSuccess(() -> Component.literal("Ruby command works!"), false);
            return 1;
        });
    }
}
```

- The class must implement `AnnoCommand` and have a no-arg constructor; AnnoLib creates the root command and calls `build`.
- `value` is the root name without `/`; `permission` is the required permission level, `-1` means unrestricted (default).
- Registered during `RegisterCommandsEvent`; works in single-player and on dedicated servers.
- Command classes and `AnnoCommand` are common classes; do not reference client-only classes directly.

### `@KeyMapping`

```java
public final class TestKeyMappings {
    @KeyMapping
    public static final KeyMapping RUBY_KEY = new KeyMapping(
            "key.testmod.ruby",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.testmod");
}
```

- The field must be `static` and of type `net.minecraft.client.KeyMapping`.
- Registered on the client during `RegisterKeyMappingsEvent`; duplicate mappings are not added.
- Put classes containing `KeyMapping` in client-only code. AnnoLib only loads these fields on the client.
- Translation keys (`key.*`, `key.categories.*`) are still provided by the mod; AnnoLib does not generate key-mapping language keys yet.

### `@Config`

```java
public final class TestConfig {
    @Config(type = ModConfig.Type.COMMON)
    public static final ModConfigSpec SPEC = buildSpec();

    private static ModConfigSpec buildSpec() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.define("ruby_enabled", true);
        return builder.build();
    }
}
```

- The field must be `static` and of type `ModConfigSpec`.
- Registered on the owning mod's `ModContainer` during mod construction, before config loading; no manual `registerConfig` is needed.
- `type` supports `COMMON` / `CLIENT` / `SERVER`; default is `COMMON`.
- `fileName` can override the config file name; the default is NeoForge's `<modid>-<type>.toml`.
- Read values through the `ConfigValue`s in `SPEC`; do not access registries while building the spec.

### `@CreativeTab`

```java
@CreativeTab(value = "main", icon = "ruby")
@Translation(en = "Test Mod", zhCn = "测试模组")
public final class ModTabs {
}
```

- Can be placed on any class.
- If `icon` is empty, the first tab entry is used as the icon.
- Add entries with `@Register(tab = "your_mod_id:main")`; within the same namespace, `"main"` is enough.
- Vanilla tabs are supported: `@Register(tab = "minecraft:building_blocks")`.

Full example:

```java
@Register(value = "ruby_sword", tab = "testmod:main")
@Translation(en = "Ruby Sword", zhCn = "红宝石剑")
@Model(handheld = true)
public class RubySword extends SwordItem {
    public RubySword() {
        super(Tiers.DIAMOND, new Item.Properties());
    }
}
```

### `@Packet` / `@PacketHandler`

AnnoLib registers packets automatically; no `RegisterPayloadHandlersEvent` listener is needed.

```java
@Packet(value = "sync_config", direction = PacketDirection.PLAY_TO_CLIENT)
public record SyncConfigPacket(String key, String value) {
}
```

```java
@PacketHandler(SyncConfigPacket.class)
public final class ClientSyncHandler {
    public static void handle(SyncConfigPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            // client logic
        });
    }
}
```

Sending:

```java
AnnoPackets.sendToServer(new RequestPacket());
AnnoPackets.sendToPlayer(player, new SyncConfigPacket("theme", "dark"));
AnnoPackets.sendToAllPlayers(new SyncConfigPacket("theme", "dark"));
AnnoPackets.sendToPlayersTrackingEntity(entity, new SyncConfigPacket("theme", "dark"));
```

How it works:

- AnnoLib walks every mod event bus and hooks `RegisterPayloadHandlersEvent` automatically.
- Each mod registers only two internal channels: `annolib_c2s` / `annolib_s2c`; users do not write payload types.
- Automatic codecs support `boolean` / `byte` / `short` / `int` / `long` / `float` / `double`, `String`, `UUID`, `ResourceLocation`, `ItemStack`, `BlockPos`, `Component`, `enum`, `byte[]`, `CompoundTag`, and `Tag`.
- For custom formats, add a static `CODEC` field to the record or use `@Packet(codec = "fieldName")`.
- Handler classes are lazy-loaded; clientbound handlers are not loaded on a dedicated server, so client-only code can live there.

Limitations:

- Only one-way PLAY-stage packets are supported.
- Payload records must be loadable on both sides; do not put client-only classes in record fields.
- Handler methods must be `public static void handle(PayloadType, IPayloadContext)`.
- If automatic hooking is unavailable in an environment, call `AnnoLibNetwork.register(modEventBus, MODID)` from the mod constructor as a fallback.

## Datagen

AnnoLib hooks `GatherDataEvent` for **each mod** and only generates that mod's own entries.

Enable data generation in your mod's `build.gradle`:

```groovy
runs {
    data {
        arguments.addAll '--mod', project.mod_id, '--all',
                '--output', file('src/generated/resources/').getAbsolutePath(),
                '--existing', file('src/main/resources/').getAbsolutePath()
    }
}

sourceSets.main.resources {
    srcDir('src/generated/resources')
}
```

Put textures at:

```text
src/main/resources/assets/<modid>/textures/item/<id>.png
src/main/resources/assets/<modid>/textures/block/<id>.png
```

Then run:

```bash
gradlew.bat :testmod:runData
```

In your own mod this is usually `gradlew.bat runData`.

Generated files include:

```text
src/generated/resources/assets/<modid>/lang/en_us.json
src/generated/resources/assets/<modid>/lang/zh_cn.json
src/generated/resources/assets/<modid>/models/item/<id>.json
src/generated/resources/assets/<modid>/models/item/<entity_id>_spawn_egg.json
src/generated/resources/assets/<modid>/models/block/<block_id>.json
src/generated/resources/data/neoforge/data_maps/item/furnace_fuels.json
src/generated/resources/data/neoforge/data_maps/item/compostables.json
src/generated/resources/assets/<modid>/blockstates/<block_id>.json
```

Notes:

- The language provider **merges** existing lang files; it does not overwrite your own `LanguageProvider` output.
- Because of merging, removing an entry does not remove its old lang key automatically; delete the generated lang file and rerun `runData` if needed.
- The model provider writes `models/item` / `models/block` / `blockstates` directly. Use `@Model(generate = false)` if you want full control and to avoid duplicate files.

## Blocks and BlockItems

By default:

```java
@Register("ruby_block")
@Translation(en = "Block of Ruby", zhCn = "红宝石块")
public static final Block RUBY_BLOCK = new Block(BlockBehaviour.Properties.of()
        .strength(5.0F, 6.0F)
        .requiresCorrectToolForDrops());
```

This registers:

- `your_mod_id:ruby_block` (Block)
- `your_mod_id:ruby_block` (BlockItem)
- Block model, blockstate, and BlockItem model
- The BlockItem in the creative tab if `tab` is set

If you register the BlockItem yourself (for custom item properties), use:

```java
@Register(value = "ruby_block", blockItem = false)
```

Then register a matching or differently named `BlockItem` entry yourself.

## Custom registries

AnnoLib includes mappings for common vanilla registries: `Item`, `Block`, `EntityType`, `BlockEntityType`, `MobEffect`, `SoundEvent`, `ParticleType`, `CreativeModeTab`, `MenuType`, `RecipeSerializer`, `RecipeType`, `Attribute`, `Fluid`, `Potion`, `Enchantment`, and `DataComponentType`.

Register a custom mapping first:

```java
RegistryType.register(MyThing.class, MyRegistries.MY_THING, "my_thing");
```

Do this in the mod constructor or a `NewRegistryEvent` listener, before the first `RegisterEvent`. Then:

```java
@Register(value = "example", registry = "mymod:my_thing")
public static final MyThing EXAMPLE = new MyThing(...);
```

You can omit `registry` if the field type matches a registered `RegistryType`.

> AnnoLib only registers entries into existing registries. It does not create new registries; use NeoForge's `NewRegistryEvent` / `RegistryBuilder` for that.

## Runtime API

```java
// Instance of a class-level entry
RubySword sword = AnnoLib.get(RubySword.class);

// Auto-generated BlockItem for a block
Item blockItem = AnnoLib.getBlockItem(ModBlocks.RUBY_BLOCK);

// All entries (mainly for datagen/debugging)
AnnoLib.allEntries();
AnnoLib.allTabs();
```

For field entries, use the field directly; `AnnoLib.get` is unnecessary.

## Behavior and limitations

- Entries are prepared during the **first `RegisterEvent`**; custom `RegistryType`s must be registered before that.
- Field entries load and initialize their owning class during registration. Do not access unavailable registries from field initializers.
- Field values must be the final registered object (for example `Item` or `Block`); `DeferredHolder` / `DeferredItem` wrappers are not supported.
- `@Register(factory = ...)` fields must be empty and non-final; the factory constructs the final object exactly once.
- `@Intercept` only applies to AnnoLib-managed `@Register` entries. The optional `annolib-mixin` module provides method-level `Item.use` / `Item.useOn` interception; it does not replace registry objects.
- Class entries need a **no-arg constructor** and must be instantiable; put `@Translation` / `@Model` on the class.
- Field entries put `@Translation` / `@Model` on the field; annotations on the containing class do not apply to field entries.
- One jar should contain one mod. With multiple mods in one jar, entries belong to the first mod's namespace; override with `@Register(namespace = "...")`.
- A `namespace` override changes both registration and generated resource namespaces; `runData` only generates resources for the matching namespace.
- The current release focuses on registration, datagen, annotation packets, commands/keys, configs, item attributes/components/tooltips, and optional Mixin behaviors. It does not include special recipes (furnace/stonecutter), entity attributes, spawn rules, or client render types.
- Spawn eggs only register the item, language keys, and model; entity attributes, spawn rules, and renderers are the mod's responsibility.
- Tags currently support `ITEM` / `BLOCK`.
- Recipes currently support shaped/shapeless and always use `MISC`.
- Automatic block models are `cube_all` by default; `@Model(type = ...)` additionally supports stairs, slabs, and fences. Other shapes need `generate = false`.
- Packets currently support one-way PLAY-stage traffic; payload records must remain loadable on both sides.
- Network handler classes are lazy-loaded; clientbound handlers are not initialized on dedicated servers.

## Example mod

`testmod` demonstrates:

- Field-based items, food, and swords
- Class-based items
- A factory-wrapped item (`ruby_wrapped`) with `@Intercept` before/after hooks
- Blocks with automatic BlockItems
- English, Chinese, and Japanese language files
- Item/block/BlockItem model generation
- Item/block tags (`c:gems/ruby`, `c:storage_blocks/ruby`)
- Shaped/shapeless recipe generation
- Fuel/compost data maps (`ruby` / `ruby_apple`) and block flammability (`ruby_fence`)
- `@ItemAttributes` adds attack damage and custom `testmod:mana` to `#minecraft:swords`; `@ItemTooltip` shows the mana; `@ItemComponents` changes the vanilla apple stack size
- `annolib-mixin` intercepting `Item.use` / `Item.useOn` on a diamond sword
- `@Tag(targets = ...)` adding vanilla diamond/emerald to `c:gems`
- `/ruby` command and `key.testmod.ruby` key mapping
- `testmod-common.toml` config (`ruby.enabled` / `ruby.damage_bonus`)
- A cow entity and spawn egg (`testmod:ruby_cow` / `testmod:ruby_cow_spawn_egg`)
- Stairs/slab/fence model generation
- A custom creative tab
- `runData` generation
- Annotation packets: client sends `TestRequestPacket`, server replies with `TestResponsePacket`

## Verification status

Verified on the development machine:

- `gradlew.bat build` succeeds
- `:testmod:runData` generates language files, item models, block models, blockstates (including stairs/slab/fence), spawn egg models, static/animated textures, item/block tags, shaped/shapeless/cooking/stonecutting recipes, and fuel/compost data maps
- `testmod/validate-datagen.ps1` checks 78 generated files and contents; all pass
- Server `TestAudit` checks 36 registration/tag/recipe/data-map/attribute/component/tooltip/entity-attribute/texture/command/config/Mixin items; 36/36 pass
- 1.2.0 release validation: a locally published `annolib-1.2.0.jar` + `scannerlib-neoforge-1.1.0.jar` starts in an independent project; core `TestAudit` 26/26
- Client `TestClientAudit` checks 13 key mapping/creative tab/resource/lang/config/tooltip-localization/texture items; 13/13 pass
- `:annolib:test` runs 16 unit tests; all pass
- Production validation: an independent NeoForge 21.1.222 server loaded `annolib-1.5.0` + `annolib-mixin-1.5.0` + `scannerlib-1.1.0` + `testmod-1.5.0`; the Mixin intercepted `Item.use` / `Item.useOn`, and `TestAudit` passed 36/36 with no refmap
- `@Texture` generates `ruby_copied.png`; `@AnimatedTexture` generates a 16x32 `ruby_animated.png` and a `.png.mcmeta` with `frametime=10`
- Fuel data map: `ruby` burns for 1600 ticks; compost data map: `ruby_apple` chance 0.65
- `@Flammable` applies 5/20 to `testmod:ruby_fence`
- `@ItemComponents` sets the vanilla apple max stack to 16
- `@ItemAttributes` adds +2 attack damage and +10 mana to both `minecraft:diamond_sword` and `minecraft:iron_sword`
- The client tooltip for `minecraft:diamond_sword` contains `Mana: +10`
- `runData` writes `data/c/tags/item/gems.json` with `minecraft:diamond` and `minecraft:emerald`
- `/ruby` is registered and executes successfully
- `key.testmod.ruby` is registered on the client and the game enters the world normally
- `testmod-common.toml` loads with `ruby.enabled` / `ruby.damage_bonus`
- `@Intercept` loads one interceptor and runs before/after hooks for `testmod:ruby_wrapped`
- `ruby_wrapped` is created by the factory, matches the field, and has max stack size 16
- Client creative tab contains 9 entries
- Annotation packet round trip completes with `pong: hello from client`
- `PacketCodecsTest` verifies record codec encoding/decoding
- `PacketHandlerInvokerTest` verifies lazy handler dispatch
- `AnnotationDataTest` verifies recipe/tag/spawn-egg/model/translation/fuel/compostable/flammable parsing and invalid-value rejection

## Test commands

```bash
gradlew.bat :annolib:test
gradlew.bat :testmod:runData
powershell -ExecutionPolicy Bypass -File testmod/validate-datagen.ps1
gradlew.bat :testmod:runServer
gradlew.bat :testmod:runClient
```

`runServer` / `runClient` execute `TestAudit` / `TestClientAudit`; a failure throws an exception.

## Annotation test coverage

| Annotation | Verification |
| --- | --- |
| `@Register` | item/block/class registration, namespace, factory field identity |
| `@Translation` | `en_us` / `zh_cn` / `ja_jp` keys and content |
| `@Lang` | arbitrary key generation in en/zh; the client tooltip uses the key for localized text |
| `@Model` | item models, stairs/slab/fence blockstates, block models, spawn egg model |
| `@Texture` | static PNG copied to the target path |
| `@AnimatedTexture` | frames composed into a 16x32 vertical PNG with correct `.mcmeta` frametime/frames |
| `@SpawnEgg` | egg item, entity type, model, language |
| `@EntityAttributes` | `testmod:ruby_cow` default max health is 30 |
| `@Tag` | entry tags, item/block tags, `targets` for vanilla items |
| `@ShapedRecipe` | recipe exists, type is shaped, pattern is correct |
| `@ShapelessRecipe` | recipe exists, type is shapeless, result count is correct |
| `@CookingRecipe` | smelting/smoking recipes exist with correct type, time, and experience |
| `@StonecuttingRecipe` | stonecutting recipes exist with correct result and count |
| `@Fuel` | runtime `getBurnTime` is 1600 |
| `@Compostable` | runtime compost chance is 0.65 |
| `@Flammable` | `FireBlock` ignite/burn are 5/20 |
| `@CreativeTab` | server registration and 9 client tab entries |
| `@Command` | command node exists and `/ruby` executes |
| `@KeyMapping` | client key list contains `key.testmod.ruby` |
| `@Config` | config loaded with correct boolean and numeric values |
| `@Packet` / `@PacketHandler` | client receives `pong: hello from client` |
| `@Intercept` | before/after hooks execute; factory field matches registry object |
| `@ItemAttributes` | diamond and iron swords in `#minecraft:swords` have +2 attack damage and +10 mana modifiers |
| `@ItemComponents` | vanilla apple max stack is 16 |
| `@ItemTooltip` | diamond sword tooltip contains `Mana: +10` |
| `@MixinItemBehavior` | `Item.use` / `Item.useOn` are intercepted for a diamond sword, and `null` passes through correctly |

## License

MIT
