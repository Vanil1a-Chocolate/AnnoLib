# AnnoLib

**简体中文** | [English](README.en.md)

面向 NeoForge **1.21.1** 的注解驱动注册库。

- **AnnoLib**（`annolib`）：通过注解完成注册、语言/模型 datagen、创造栏、刷怪蛋、配方、数据映射、命令、按键、配置、网络包、注册拦截、物品属性、组件和 tooltip。

- Minecraft: **1.21.1**
- NeoForge: **21.1.222**
- Java: **21**
- AnnoLib mod id: `annolib`

## 特性

- **注解驱动注册**：在静态字段或类上写 `@Register`，自动注册到对应模组的命名空间。
- **正确的命名空间**：每个条目默认注册到**它所属模组**的命名空间下，不会出现所有物品都跑到 `annolib:` 的问题。
- **字段 + 类两种写法**：
  - 静态字段：完整控制构造函数、`Item.Properties`、食物、工具等参数（推荐）。
  - 类注解：保留旧项目那种“无参构造 + 自动实例化”的写法。
- **自动推断注册表**：根据字段类型或类继承链判断是 `Item`、`Block`、`EntityType` 等；也支持自定义注册表。
- **自动 BlockItem**：方块默认自动注册同 id 的 `BlockItem`，可以关闭。
- **语言生成**：`@Translation` 生成 `en_us.json`、`zh_cn.json` 以及任意其他语言；`@Lang` 为任意 translation key 生成语言，不要求 `@Register`。
- **模型生成**：物品模型（普通/手持）、方块 blockstate、`cube_all` 方块模型、楼梯/台阶/栅栏模型、BlockItem 模型。
- **贴图生成**：`@Texture` 复制静态 PNG；`@AnimatedTexture` 将多帧 PNG 合成竖向纹理并生成 `.png.mcmeta`。
- **刷怪蛋与实体属性**：`@SpawnEgg` 为实体自动注册刷怪蛋物品；`@EntityAttributes` 注册实体默认属性。
- **Tag 生成**：`@Tag` 生成 item/block tag，支持 `c:` 公共 tag 和自定义 tag。
- **配方生成**：`@ShapedRecipe` / `@ShapelessRecipe` 生成有序/无序合成配方；`@CookingRecipe` / `@StonecuttingRecipe` 生成烹饪和切石机配方及进度。
- **数据映射**：`@Fuel` / `@Compostable` 生成 NeoForge 燃料/堆肥数据映射；`@Flammable` 设置方块燃烧属性。
- **命令与按键**：`@Command` 自动注册服务端命令，`@KeyMapping` 自动注册客户端按键绑定。
- **配置注册**：`@Config` 自动把 `ModConfigSpec` 注册到所属模组的配置容器。
- **稳定注册拦截**：`@Intercept` 对 AnnoLib 管理的条目执行注册前/后钩子；`@Register(factory = ...)` 支持安全包装，避免产生未注册的 intrusive holder。
- **物品属性、组件与描述**：`@ItemAttributes` 通过 NeoForge 属性事件给任意物品加属性；`@ItemComponents` 修改任意物品的默认数据组件；`@ItemTooltip` 通过 `ItemTooltipEvent` 给任意物品追加描述。
- **可选 Mixin 行为扩展**：`annolib-mixin` 通过 `@MixinItemBehavior` 拦截任意物品的 `Item.use` / `Item.useOn`。
- **创造栏**：`@CreativeTab` 定义创造栏，`@Register(tab = "...")` 把条目加进去；也可以直接加到原版栏。
- **注解网络包**：`@Packet` / `@PacketHandler` 自动注册 NeoForge payload、自动编解码、提供发送辅助，减少每个包手写 `RegisterPayloadHandlersEvent` 的样板代码。
- **启动时校验**：重复 id、无效 id、非静态字段、字段为 null、缺少无参构造、未知注册表等都会给出明确错误，而不是静默失败。

## 注解总览

### AnnoLib 注解

| 注解 | 目标 | 作用 |
| --- | --- | --- |
| `@Register` | 字段 / 类 | 注册条目；自动推断注册表；自动 BlockItem；`factory` 安全包装；`tab` 加入创造栏 |
| `@Translation` | 字段 / 类 | 生成 `en_us`、`zh_cn` 及其他 locale 的语言键 |
| `@Lang` | 字段 / 类 | 为任意 translation key 生成语言文件，不要求 `@Register` |
| `@Model` | 字段 / 类 | 生成物品模型、方块模型和 blockstate；`type` 支持 `CUBE_ALL` / `STAIRS` / `SLAB` / `FENCE` |
| `@Texture` | 字段 / 类 | 复制静态 PNG 到生成资源，供 `@Model` 使用 |
| `@AnimatedTexture` | 字段 / 类 | 多帧 PNG 合成竖向纹理并生成 `.png.mcmeta`；也支持已有竖条 |
| `@SpawnEgg` | `EntityType` 字段 / 类 | 自动注册刷怪蛋物品，生成颜色、模型、语言和创造栏条目 |
| `@EntityAttributes` | 类 | 通过 `EntityAttributeCreationEvent` 注册实体默认属性 |
| `@Tag` | 字段 / 类 | 生成 ITEM / BLOCK tag，支持 `c:` 公共 tag 和 `targets` 给已有条目加 tag |
| `@ShapedRecipe` | 字段 / 类 | 生成有序合成配方和进度 |
| `@ShapelessRecipe` | 字段 / 类 | 生成无序合成配方和进度 |
| `@CookingRecipe` | 字段 / 类 | 生成熔炉/高炉/烟熏炉/营火配方 |
| `@StonecuttingRecipe` | 字段 / 类 | 生成切石机配方 |
| `@Fuel` | Item / Block 字段 / 类 | 生成 NeoForge 熔炉燃料数据映射 |
| `@Compostable` | Item / Block 字段 / 类 | 生成 NeoForge 堆肥数据映射 |
| `@Flammable` | Block / BlockItem 字段 / 类 | 在 common setup 阶段设置方块的燃烧属性 |
| `@CreativeTab` | 类 | 定义自定义创造栏 |
| `@Command` | 类 | 注册 Brigadier 根命令；类必须实现 `AnnoCommand` |
| `@KeyMapping` | 字段 | 注册客户端 `KeyMapping` |
| `@Config` | 字段 | 把 `ModConfigSpec` 注册到所属模组的配置容器 |
| `@Packet` | record 类 | 声明注解网络包 |
| `@PacketHandler` | 类 | 声明网络包处理类 |
| `@Intercept` | 类 | 拦截 AnnoLib 管理的条目，支持按 mod / id / registry 过滤，提供注册前/后钩子 |
| `@ItemAttributes` | 类 | 通过 `ItemAttributeModifierEvent` 给任意物品添加属性修饰符 |
| `@ItemComponents` | 类 | 通过 `ModifyDefaultComponentsEvent` 修改任意物品的默认数据组件 |
| `@ItemTooltip` | 类 | 通过 `ItemTooltipEvent` 给任意物品追加 tooltip 描述 |
| `@MixinItemBehavior` | 类 | 可选 Mixin 模块；拦截任意物品的 `Item.use` / `Item.useOn` |

### 辅助类型

| 类型 | 作用 |
| --- | --- |
| `ModelType` | `CUBE_ALL` / `STAIRS` / `SLAB` / `FENCE` |
| `TagType` | `ITEM` / `BLOCK` |
| `PacketDirection` | `PLAY_TO_SERVER` / `PLAY_TO_CLIENT` |
| `RegistryType` | 自定义注册表映射和类型推断 |
| `AnnoCommand` | `@Command` 类的构建接口 |
| `EntryInterceptor` | `@Intercept` 类的注册前/后回调接口 |
| `EntryContext` | 拦截器上下文：mod、id、注册表、声明类型、当前值 |
| `EntryFactory` | `@Register(factory = ...)` 使用的工厂接口 |
| `EntryFactoryContext` | 工厂上下文：mod、id、注册表、声明类型 |
| `ItemComponentsHandler` | `@ItemComponents` 类的组件修改回调接口 |
| `EntityAttributesHandler` | `@EntityAttributes` 类的默认属性构建接口 |
| `ItemTooltipHandler` | `@ItemTooltip` 类的描述追加回调接口 |
| `ItemUseHandler` | `@MixinItemBehavior` 的 `Item.use` 回调接口 |
| `ItemUseOnHandler` | `@MixinItemBehavior` 的 `Item.useOn` 回调接口 |
| `MixinUseContext` | Mixin `Item.use` 上下文 |
| `AnnoPackets` | 运行时网络包发送辅助（在 `annolib` 实现 jar 中，不在 `annolib-api`） |

> 大多数 datagen 注解（`@Translation`、`@Model`、`@Tag`、`@ShapedRecipe` / `@ShapelessRecipe` 等）需要和 `@Register` 写在同一个字段或类上。

## 项目结构

```
anno/
├── api/         # annolib-api：注解和公开 API，不单独作为 mod 运行
├── annolib/     # NeoForge 实现和 mod jar，内含 API
├── annolib-mixin/ # 可选 Mixin 行为扩展
├── testmod/     # 示例模组（字段式、类式、食物、方块、BlockItem、创造栏等）
├── README.md
└── README.en.md
```

## 构建

```bash
# Windows
gradlew.bat build

# 运行示例模组的数据生成
gradlew.bat :testmod:runData

# 启动示例客户端
gradlew.bat :testmod:runClient
```

## 发布与安装

发布产物：

```text
annolib/build/libs/annolib-1.5.0.jar          # NeoForge mod，内含 API
annolib/build/libs/annolib-1.5.0-sources.jar
annolib-mixin/build/libs/annolib-mixin-1.5.0.jar # 可选：Mixin 行为扩展
annolib-mixin/build/libs/annolib-mixin-1.5.0-sources.jar
api/build/libs/annolib-api-1.5.0.jar          # 可选：只编译 API 时使用
api/build/libs/annolib-api-1.5.0-sources.jar
```

运行时只需要安装：

```text
mods/
├── annolib-1.5.0.jar
├── scannerlib-neoforge-1.1.0.jar
└── annolib-mixin-1.5.0.jar   # 可选，仅使用 Mixin 行为扩展时安装
```

`annolib` 的 `neoforge.mods.toml` 已声明 `scannerlib >= 1.1.0`，缺失时 NeoForge 会在启动日志中提示。当前不把 ScannerLib 打进 AnnoLib jar。

`annolib-api` 是给其他库/模组编译 API 时使用的普通 jar，不是独立 mod，不要放进 `mods/`；`annolib` mod jar 已经内含 API class。

> 当前 `annolib-api` 仍然引用 NeoForge/Minecraft 类型；Fabric 适配留到后续版本。

版本变更见 [`CHANGELOG.md`](CHANGELOG.md)。

## 在其他模组中接入

### 1. 获取依赖

先发布 AnnoLib 到本地 Maven：

```bash
gradlew.bat :annolib:publishToMavenLocal
```

然后在你的模组 `build.gradle` 中：

```groovy
repositories {
    mavenLocal()
    // 或者使用仓库生成的本地 maven：
    // maven { url = uri("path/to/anno/annolib/repo") }
}

dependencies {
    implementation "io.anno:annolib:1.5.0"
}
```

如果只是给其他库编译 API，不想依赖整个 NeoForge 实现，可以用：

```groovy
dependencies {
    compileOnly "io.anno:annolib-api:1.5.0"
}
```

运行时仍然需要 `annolib` mod jar；`annolib-api` 不单独放进 `mods/`。

如果是在同一个 Gradle 多项目里开发（像 `testmod` 那样），用：

```groovy
dependencies {
    compileOnly project(':annolib')
    localRuntime project(':annolib')
}
```

> `annolib` 的 `neoforge.mods.toml` 已声明运行时依赖；缺失时 NeoForge 会在启动日志中提示。

### 2. 声明运行时依赖

在你的 `src/main/resources/META-INF/neoforge.mods.toml` 中：

```toml
[[dependencies.你的modid]]
modId = "annolib"
type = "required"
versionRange = "[1.5.0,)"
ordering = "AFTER"
side = "BOTH"
```

### 3. 开始使用

不需要在模组主类里写任何初始化代码。直接写条目即可：

```java
public final class ModItems {
    @Register("ruby")
    @Translation(en = "Ruby", zhCn = "红宝石")
    public static final Item RUBY = new Item(new Item.Properties());
}
```

AnnoLib 会在启动时处理 `@Register` 条目，并在 `RegisterEvent` 中注册为 `你的modid:ruby`。

## 注解说明

### `@Register`

| 属性 | 默认值 | 说明 |
| --- | --- | --- |
| `value` | `""` | 注册 id（冒号后的部分）。为空时从字段名/类名自动转 snake_case。也可以写成 `"namespace:path"`。 |
| `namespace` | `""` | 命名空间，默认是条目所属模组的 modid。 |
| `registry` | `""` | 显式指定注册表，例如 `"minecraft:item"`、`"mymod:custom"`。 |
| `type` | `Object.class` | 显式指定注册表值类型，例如 `Item.class`。为空时自动推断。 |
| `tab` | `""` | 创造栏 id。不带命名空间时使用条目自己的命名空间，例如 `"main"`；原版栏写 `"minecraft:building_blocks"`。 |
| `blockItem` | `true` | 方块是否自动注册同 id 的 `BlockItem`。自己注册 BlockItem 时设为 `false`。 |
| `factory` | `EntryFactory.class` | 可选工厂，用于一次性创建最终注册对象。字段必须为空且非 final。 |

支持的目标：

```java
// 静态字段（推荐）
@Register("ruby")
public static final Item RUBY = new Item(new Item.Properties());

// 类（需要无参构造）
@Register("ruby_sword")
public class RubySword extends SwordItem {
    public RubySword() {
        super(Tiers.DIAMOND, new Item.Properties());
    }
}
```

### 安全包装：`@Register(factory = ...)`

如果需要在注册前把物品包装成自定义子类，必须让工厂创建最终对象，不能先构造一个再替换：

```java
@Register(value = "ruby_wrapped", factory = RubyItemFactory.class)
@Translation(en = "Wrapped Ruby", zhCn = "包装红宝石")
@Model(texture = "item/ruby")
public static Item RUBY_WRAPPED; // 由 AnnoLib 填充
```

```java
public final class RubyItemFactory implements EntryFactory {
    @Override
    public Object create(EntryFactoryContext context) {
        return new WrappedRubyItem(new Item.Properties().stacksTo(16));
    }
}
```

- 工厂字段必须是 `static`、非 final、且初始值为空；AnnoLib 在注册成功后填入创建的对象。
- 工厂必须有无参构造，返回类型要匹配字段类型和注册表。
- 只构造最终对象一次。NeoForge 1.21.1 中 `Item` / `Block` 构造时会创建 intrusive holder；丢弃一个已构造实例会导致启动时报 `Some intrusive holders were not registered`。
- 工厂条目目前只支持字段式写法，不支持 `@Register` 类式条目。

自动 id 转换示例：

- `RUBY_SWORD` → `ruby_sword`
- `RubySword` → `ruby_sword`
- `rubySword` → `ruby_sword`

### `@Intercept`

用注解对 AnnoLib 管理的 `@Register` 条目增加注册前/注册后逻辑：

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
        // 注册前：可以修改当前对象
    }

    @Override
    public void afterRegister(EntryContext context) {
        // 注册后：只读
    }
}
```

- `mods`：按所有者 mod id 或命名空间匹配；空数组表示不限。
- `ids`：按注册 id 匹配，末尾 `*` 表示前缀通配；空数组表示不限。
- `registries`：按注册表匹配，可写 `minecraft:item` 或 `item`；空数组表示不限。
- `priority`：数值越大，`beforeRegister` 越先执行；`afterRegister` 按相反顺序执行。
- `beforeRegister` 只能原地修改当前对象，**不能返回替换对象**。
- 需要包装成自定义 `Item` / `Block` 时使用 `@Register(factory = ...)`，不要先构造原对象再替换。
- `@Intercept` 只作用于 AnnoLib 管理的条目，不拦截原版或其他模组自己注册的对象。

`EntryContext` 提供：

```java
context.modId();        // 条目所属 mod
context.id();           // 注册 id
context.registryKey();  // 注册表 key
context.declaredType(); // 字段/类的声明类型
context.field();        // 是否字段式条目
context.source();       // 源码位置
context.value();        // 当前对象；afterRegister 时是已注册对象
```

### `@MixinItemBehavior`

`annolib-mixin` 是可选的 Mixin 行为扩展模块，用于拦截原版和其他模组物品的行为。它不是主 jar 的依赖，只有安装 `annolib-mixin-1.5.0.jar` 时才生效。

```java
@MixinItemBehavior(items = "minecraft:diamond_sword")
public final class DiamondSwordBehavior implements ItemUseHandler {
    @Override
    public InteractionResultHolder<ItemStack> use(MixinUseContext context) {
        // 返回 null 表示交还给原版/原模组逻辑
        return null;
    }
}
```

- 支持 `mods` / `items` / `tags` 过滤，`items` 支持末尾 `*` 通配。
- `priority` 数值越大越先执行。
- 实现 `ItemUseHandler` 可拦截 `Item.use`；实现 `ItemUseOnHandler` 可拦截 `Item.useOn`。
- 返回 `null` 继续原逻辑；返回非空结果会取消原逻辑。
- 只拦截方法行为，不替换 `Item` 对象，避免破坏物品身份。
- 当前只支持 `Item.use` / `Item.useOn`；不包含全局注册表替换。
- 这个模块依赖 `annolib` 和 `scannerlib`；不需要 Mixin 功能时不要安装它。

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

- `en` 为空时自动从 id 生成，例如 `ruby_sword` → `Ruby Sword`。
- `zhCn` 为空时不会生成中文键。
- `value` 支持任意 locale，格式为 `locale=文本`（也支持 `locale:文本`）。

### `@Lang`

给任意 translation key 生成语言文件，不要求 `@Register`：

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

- 支持 `en` / `zhCn` / `other = {"ja_jp=マナ"}`。
- 不写 `en` 时使用 key 最后一段的可读形式。
- 同一个 mod 内 key 重复会在启动时报错。
- 适合 tooltip、命令消息、配置说明和 GUI 文本。

### `@Model`

```java
@Register("ruby_sword")
@Model(handheld = true) // 使用 item/handheld 父模型
public static final Item RUBY_SWORD = ...;

@Register("ruby")
@Model(texture = "item/custom_ruby") // 自定义纹理
public static final Item CUSTOM_RUBY = ...;

@Register("special_block")
@Model(generate = false) // 自己写 blockstate/模型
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

- 默认物品纹理：`<namespace>:item/<id>`
- 默认方块纹理：`<namespace>:block/<id>`
- 纹理不存在时 datagen 会**跳过**该模型并打印警告，不会让整个数据生成失败。
- `type` 支持 `CUBE_ALL`（默认）、`STAIRS`、`SLAB`、`FENCE`：
  - `CUBE_ALL`：`cube_all` 方块模型 + 简单 blockstate。
  - `STAIRS`：自动生成直线/内角/外角模型和完整朝向 blockstate；方块必须是 `StairBlock`。
  - `SLAB`：自动生成 bottom/top/double 模型和 blockstate；方块必须是 `SlabBlock`。
  - `FENCE`：自动生成 post/side 模型、multipart blockstate 和物品栏模型；方块必须是 `FenceBlock`。
- 楼梯/台阶/栅栏当前使用同一张纹理作为所有面；需要不同侧面/顶面时请使用 `generate = false` 自行生成。
- 其他自定义形状的方块请使用 `generate = false` 并自行生成。

### `@Texture` / `@AnimatedTexture`

`@Texture` 复制静态 PNG；`@AnimatedTexture` 把多帧 PNG 合成竖向纹理并生成 `.png.mcmeta`：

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

- `source` / `frames` / `strip` 相对于 `src/main/resources`；找不到时会再尝试 `src/main/animations`。
- `target` 为空时，物品默认 `item/<id>`，方块默认 `block/<id>`。
- `@Texture` 只复制静态 PNG。
- `@AnimatedTexture` 有三种模式：
  - `frames = {...}`：把多张帧图合成竖向 PNG，并写入 `frames`、`frametime`、`interpolate`。
  - `strip = "...png"`：复制已拼好的竖向 PNG，只写 `.mcmeta`。
  - `frames` 和 `strip` 都为空：只写 `.mcmeta`，要求目标 PNG 已存在。
- 所有帧必须是正方形、尺寸一致；`frametime` 单位为 tick，20 tick = 1 秒。
- 生成位置：`src/generated/resources/assets/<modid>/textures/<target>.png` 和 `.png.mcmeta`。
- `@Model(texture = ...)` 为空时自动使用生成纹理的目标路径。
- 第一版不把 GIF 自动转成 PNG；GIF 需要先导出为多帧 PNG。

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

- 只能写在 `EntityType` 条目上；会自动注册同命名空间的刷怪蛋物品，默认 id 为 `<实体 id>_spawn_egg`。
- `value` 可覆盖刷怪蛋 id；`background` / `highlight` 是 `0xRRGGBB` 颜色。
- `tab` 可为刷怪蛋指定创造栏；省略时回退到 `@Register(tab = "...")`。刷怪蛋加入创造栏时不会把实体本身加进去。
- 自动生成刷怪蛋语言键（`<实体名> Spawn Egg` / `<实体名>刷怪蛋`）和父模型为 `minecraft:item/template_spawn_egg` 的物品模型。
- 刷怪蛋使用 NeoForge 的 `DeferredSpawnEggItem`，实体在物品注册表之前完成注册，因此不需要手写延迟供应商。
- 实体属性、生成规则、渲染器等仍需模组自己注册；刷怪蛋只负责物品和颜色。实体属性可以用 `@EntityAttributes` 注册；测试模组还注册了 `CowRenderer`。

### `@EntityAttributes`

自动注册实体默认属性：

```java
@EntityAttributes(entities = "testmod:ruby_cow")
public final class RubyCowAttributes implements EntityAttributesHandler {
    @Override
    public AttributeSupplier.Builder create(EntityType<? extends LivingEntity> type) {
        return Cow.createAttributes().add(Attributes.MAX_HEALTH, 30.0D);
    }
}
```

- 类必须实现 `EntityAttributesHandler` 并提供无参构造。
- `entities` 支持多个 id；不写命名空间时使用所属 mod。
- `priority` 越大越先执行；第一个成功返回的 handler 生效。
- handler 返回 `null` 或抛异常时继续尝试下一个 handler。
- 目标实体不能已经有默认属性供应商；NeoForge 会拒绝重复注册。
- 只负责 `EntityAttributeCreationEvent`，不注册生成规则或渲染器。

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

- `value` 支持一个或多个 tag。
- `type` 支持 `TagType.ITEM` / `TagType.BLOCK`，默认 `ITEM`。
- 不带命名空间的 tag 使用条目自己的 namespace；`c:` 用于公共 tag。
- 方块条目的 `ITEM` tag 自动使用自动生成的 BlockItem；`blockItem = false` 时会跳过并打印警告。
- `runData` 输出到 `data/<namespace>/tags/item/...` 或 `data/<namespace>/tags/block/...`。

也可以给已有条目加 tag：

```java
@Tag(value = "c:gems", targets = {"minecraft:diamond", "minecraft:emerald"})
public final class GemTags {
}
```

- `targets` 写物品/方块 id，不带命名空间时使用注解所属模组的 namespace。
- `targets` 为空时保持原来的行为：给被 `@Register` 注解的条目加 tag。
- 目标未注册时会在 datagen 阶段打印警告并跳过，不会导致整个生成失败。
- `type` 为 `ITEM` 时目标是物品 id；为 `BLOCK` 时目标是方块 id。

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

- `result` 为空时使用被注解条目的 id。
- `id` 为空时使用 result 的 path。
- `count` 支持 1-99。
- 有序配方：`pattern` 为 1-3 行、每行 1-3 个字符，空格表示空位；`key` 格式为 `符号=物品` 或 `符号=#tag`。
- 无序配方：`ingredients` 每项为物品 id 或 `#tag`；重复写同一项表示数量。
- 物品 id 不带命名空间时使用条目自己的 namespace。
- 目前配方分类固定为 `RecipeCategory.MISC`；需要其他分类时请直接写 recipe JSON。

### `@CookingRecipe` / `@StonecuttingRecipe`

生成烹饪和切石机配方，不要求 `@Register`：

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

- `type` 支持 `SMELTING` / `BLASTING` / `SMOKING` / `CAMPFIRE`。
- `input` 支持 `#tag`；不带命名空间时使用所属 mod。
- `cookingTime` 小于 1 时使用类型默认值：熔炉 200、高炉/烟熏炉 100、营火 600。
- `experience` 支持 0.0-1.0；`count` 支持 1-99。
- `id` 为空时自动生成 `result_from_input_type`；多个配方可以设置不同 `id`。
- 只生成配方和进度，不注册结果物品。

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

- `@Fuel(burnTime = ...)`：把物品加入 `neoforge:data_maps/item/furnace_fuels.json`，`burnTime` 单位为 tick，200 tick 烧炼一个物品。
- `@Compostable(chance = ..., villager = ...)`：把物品加入 `neoforge:data_maps/item/compostables.json`；`chance` 为 0-1，`villager` 表示村民能否使用。
- `@Flammable(encouragement = ..., flammability = ...)`：NeoForge 1.21.1 没有燃烧数据映射，AnnoLib 会在 common setup 阶段调用 `FireBlock#setFlammable`；`encouragement` 控制火势蔓延速度，`flammability` 控制方块被烧毁的概率，常用值都是 `5` / `20`。
- `@Fuel` / `@Compostable` 可以写在 `Item` 或 `Block` 条目上；方块会自动使用生成的 BlockItem。`@Flammable` 可以写在 `Block` 或 `BlockItem` 条目上。
- 方块条目设置 `blockItem = false` 时，`@Fuel` / `@Compostable` 会跳过并打印警告。

### `@ItemAttributes`

给任意已注册物品添加属性修饰符，包括原版和其他模组的物品。下面的例子给 `#minecraft:swords` 中的每把剑加 2 点攻击力和 10 点自定义魔力：

```java
// 先注册自定义属性；descriptionId 使用 attribute.<namespace>.<path>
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

- `mods` / `items` / `tags` 用于过滤目标物品；`items` 支持末尾 `*` 通配。
- `value` 可以包含多个 `@ItemAttributes.Modifier`。
- `attribute` 不写命名空间时默认为 `minecraft`。
- `id` 为空时自动生成稳定的 modifier id；需要覆盖时手动指定。
- 通过 `ItemAttributeModifierEvent` 在运行时添加，不替换物品对象，支持原版和其他模组物品。
- `tags` 过滤在属性查询时执行，此时物品 tag 已加载。
- 属性不存在时记录一次警告并跳过，不会导致客户端/服务端崩溃。

### `@ItemTooltip`

给任意物品追加 tooltip 行，使用 NeoForge 的 `ItemTooltipEvent`，不需要 Mixin：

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

- 类必须实现 `ItemTooltipHandler` 并提供无参构造。
- `mods` / `items` / `tags` 过滤目标物品；`items` 支持末尾 `*` 通配。
- `priority` 数值越大越先执行。
- 可以读取当前物品的属性、组件和 NBT，再动态生成描述。
- 只修改 tooltip，不改变物品注册对象或行为。

### `@ItemComponents`

修改任意物品的默认数据组件：

```java
@ItemComponents(items = "minecraft:apple")
public final class AppleComponents implements ItemComponentsHandler {
    @Override
    public void modify(Item item, DataComponentPatch.Builder builder) {
        builder.set(DataComponents.MAX_STACK_SIZE, 16);
    }
}
```

- 类必须实现 `ItemComponentsHandler` 并提供无参构造。
- `mods` / `items` 过滤目标物品；`items` 支持末尾 `*` 通配。
- 通过 `ModifyDefaultComponentsEvent` 在注册后修改默认组件，支持原版和其他模组物品。
- 只修改组件，不替换 `Item` 对象；不会破坏物品身份。
- 这个阶段物品 tag 可能还未绑定，因此不支持 `tags` 过滤。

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

- 类必须实现 `AnnoCommand` 并提供无参构造；AnnoLib 负责创建根命令和调用 `build`。
- `value` 是不带 `/` 的根命令名；`permission` 为所需权限等级，`-1` 表示不限制（默认）。
- 在服务端启动的 `RegisterCommandsEvent` 中注册，单人/专用服务器都生效。
- 命令类和 `AnnoCommand` 是双端类，不要在里面直接引用客户端专用类。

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

- 字段必须是 `static` 且类型为 `net.minecraft.client.KeyMapping`。
- 客户端启动时在 `RegisterKeyMappingsEvent` 中自动注册；同一个 mapping 不会被重复添加。
- 含 `KeyMapping` 的类应放在客户端专用代码中；AnnoLib 只在客户端加载这些字段，专用服务器不会碰它们。
- 按键名称/分类的翻译键（`key.*`、`key.categories.*`）仍需模组自己提供；AnnoLib 目前不生成按键 lang。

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

- 字段必须是 `static` 且类型为 `ModConfigSpec`。
- 在模组构造阶段注册到该字段所属模组的 `ModContainer`，早于配置加载，不需要在主类里手写 `registerConfig`。
- `type` 支持 `COMMON` / `CLIENT` / `SERVER`，默认 `COMMON`。
- `fileName` 可指定配置文件名，默认使用 NeoForge 的 `<modid>-<type>.toml`。
- 配置项通过 `SPEC` 里的 `ConfigValue` 读取；配置类本身不要做注册表访问。

### `@CreativeTab`

```java
@CreativeTab(value = "main", icon = "ruby")
@Translation(en = "Test Mod", zhCn = "测试模组")
public final class ModTabs {
}
```

- 定义在任意类上即可。
- `icon` 为空时使用该创造栏的第一个条目作为图标。
- 条目通过 `@Register(tab = "你的modid:main")` 加入；同一个命名空间下可以省略命名空间，写成 `"main"`。
- 也支持直接加入原版创造栏：`@Register(tab = "minecraft:building_blocks")`。

完整示例：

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

AnnoLib 会自动注册网络包，不需要写 `RegisterPayloadHandlersEvent` 监听器。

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
            // 客户端逻辑
        });
    }
}
```

发送：

```java
AnnoPackets.sendToServer(new RequestPacket());
AnnoPackets.sendToPlayer(player, new SyncConfigPacket("theme", "dark"));
AnnoPackets.sendToAllPlayers(new SyncConfigPacket("theme", "dark"));
AnnoPackets.sendToPlayersTrackingEntity(entity, new SyncConfigPacket("theme", "dark"));
```

工作方式：

- AnnoLib 会遍历所有 mod 的事件总线，自动挂接 `RegisterPayloadHandlersEvent`；
- 每个 mod 只注册 `annolib_c2s` / `annolib_s2c` 两个内部通道，用户侧不需要自己写 payload 类型；
- 自动 codec 支持：`boolean` / `byte` / `short` / `int` / `long` / `float` / `double`、`String`、`UUID`、`ResourceLocation`、`ItemStack`、`BlockPos`、`Component`、`enum`、`byte[]`、`CompoundTag`、`Tag`；
- 需要自定义格式时，在 record 里写静态 `CODEC` 字段，或写 `@Packet(codec = "字段名")`；
- handler 类懒加载，clientbound handler 不会在专用服务器上加载，客户端专用代码可以安全地放在 handler 类里。

限制：

- 目前只支持 PLAY 阶段的单向包；
- payload record 必须在双端可加载，不要把客户端专用类放进 record 字段；
- handler 方法必须是 `public static void handle(PayloadType, IPayloadContext)`；
- 如果某个环境无法自动 hook，可在主类构造函数调用 `AnnoLibNetwork.register(modEventBus, MODID)` 作为 fallback。

## Datagen

AnnoLib 会为**每个模组**挂接 `GatherDataEvent`，只生成该模组自己的条目。

在你的模组 `build.gradle` 中启用数据生成：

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

纹理放在：

```
src/main/resources/assets/<modid>/textures/item/<id>.png
src/main/resources/assets/<modid>/textures/block/<id>.png
```

然后运行（本仓库的示例模组）：

```bash
gradlew.bat :testmod:runData
```

在你的模组项目里通常就是 `gradlew.bat runData`。

会生成：

```
src/generated/resources/assets/<modid>/lang/en_us.json
src/generated/resources/assets/<modid>/lang/zh_cn.json
src/generated/resources/assets/<modid>/models/item/<id>.json
src/generated/resources/assets/<modid>/models/item/<entity_id>_spawn_egg.json
src/generated/resources/assets/<modid>/models/block/<block_id>.json
src/generated/resources/data/neoforge/data_maps/item/furnace_fuels.json
src/generated/resources/data/neoforge/data_maps/item/compostables.json
src/generated/resources/assets/<modid>/blockstates/<block_id>.json
```

说明：

- 语言 provider 会**合并**目标模组已有的 lang 文件，不会把你自己 `LanguageProvider` 生成的内容整个覆盖掉。
- 因为使用合并策略，删除某个条目后对应的旧 lang key 不会自动消失；需要时删除生成的 lang 文件再运行 `runData`。
- 模型 provider 会直接生成 `models/item` / `models/block` / `blockstates` 文件。如果某个条目的模型你希望完全自己控制，请写 `@Model(generate = false)`，避免两边生成同一个文件。

## 方块与 BlockItem

默认情况下：

```java
@Register("ruby_block")
@Translation(en = "Block of Ruby", zhCn = "红宝石块")
public static final Block RUBY_BLOCK = new Block(BlockBehaviour.Properties.of()
        .strength(5.0F, 6.0F)
        .requiresCorrectToolForDrops());
```

会同时注册：

- `你的modid:ruby_block`（Block）
- `你的modid:ruby_block`（BlockItem）
- 方块模型、blockstate、BlockItem 模型
- 如果写了 `tab`，创造栏里加入的是 BlockItem

如果你自己注册 BlockItem（例如需要自定义物品属性），把方块注解改成：

```java
@Register(value = "ruby_block", blockItem = false)
```

然后自己注册一个同 id 或不同 id 的 `BlockItem` 条目。

## 自定义注册表

AnnoLib 内置了常用原版注册表映射：`Item`、`Block`、`EntityType`、`BlockEntityType`、`MobEffect`、`SoundEvent`、`ParticleType`、`CreativeModeTab`、`MenuType`、`RecipeSerializer`、`RecipeType`、`Attribute`、`Fluid`、`Potion`、`Enchantment`、`DataComponentType`。

自定义注册表先注册映射：

```java
RegistryType.register(MyThing.class, MyRegistries.MY_THING, "my_thing");
```

推荐放在模组构造函数或 `NewRegistryEvent` 监听器里（必须在第一个 `RegisterEvent` 之前）。然后：

```java
@Register(value = "example", registry = "mymod:my_thing")
public static final MyThing EXAMPLE = new MyThing(...);
```

或者省略 `registry`，只要字段类型能匹配到已注册的 `RegistryType` 即可。

> AnnoLib 只负责**向已存在的注册表注册条目**，不会创建新的注册表。新注册表请使用 NeoForge 的 `NewRegistryEvent` / `RegistryBuilder`。

## 运行时 API

```java
// 取类注解条目的实例
RubySword sword = AnnoLib.get(RubySword.class);

// 取方块自动生成的 BlockItem
Item blockItem = AnnoLib.getBlockItem(ModBlocks.RUBY_BLOCK);

// 取所有条目（主要给 datagen/调试用）
AnnoLib.allEntries();
AnnoLib.allTabs();
```

字段式条目的实例直接使用字段本身即可，不需要 `AnnoLib.get`。

## 行为与限制

- 条目注册在**第一个 `RegisterEvent`** 时统一准备；自定义 `RegistryType` 必须在这之前注册好。
- 字段式条目会在注册时加载并初始化其所在类。不要在字段初始化时访问尚不可用的注册表。
- 字段值必须是最终要注册的对象本身（例如 `Item`、`Block`），不支持 `DeferredHolder` / `DeferredItem` 之类的包装类型。
- `@Register(factory = ...)` 的字段必须为空且非 final；工厂只构造最终对象一次。
- `@Intercept` 只作用于 AnnoLib 管理的 `@Register` 条目；可选 `annolib-mixin` 只提供 `Item.use` / `Item.useOn` 方法级拦截，不包含全局注册表替换。
- 类式条目需要**无参构造**，并且类必须是可实例化的；`@Translation` / `@Model` 写在类上。
- 字段式条目把 `@Translation` / `@Model` 写在字段上；写在持有类上不会应用到字段条目。
- 一个 jar 推荐只包含一个 mod。一个 jar 多个 mod 时，注解条目会归到第一个 mod 的命名空间；可以用 `@Register(namespace = "...")` 覆盖。
- `namespace` 覆盖会改变条目的注册命名空间，也会改变 datagen 生成的资源命名空间；`runData` 只会为对应命名空间的模组生成资源。
- 当前版本聚焦注册、datagen、注解网络包、命令/按键、配置、物品属性/组件/描述和可选 Mixin 行为，不包含：熔炉/切石机等特殊配方、实体属性、刷怪规则、客户端渲染类型。
- 刷怪蛋只自动注册物品、语言和模型；实体属性、生成规则和渲染器仍需模组自己注册。
- Tag 目前支持 `ITEM` / `BLOCK` 两种类型。
- 合成配方目前支持 shaped / shapeless，分类固定为 `MISC`。
- 自动生成的方块模型默认是 `cube_all`；`@Model(type = ...)` 另支持楼梯、台阶和栅栏。其他形状请关闭自动模型并自行生成。
- 网络包目前只支持 PLAY 阶段的单向包；payload record 必须保持双端可加载。
- 网络 handler 类采用懒加载，clientbound handler 不会在专用服务器上初始化。

## 示例模组

`testmod` 展示了：

- 字段式普通物品、食物、剑
- 类式物品
- 工厂包装物品 `ruby_wrapped` + `@Intercept` 前后钩子
- 方块 + 自动 BlockItem
- 中英文及其他语言
- 物品/方块/BlockItem 模型生成
- item/block tag 生成（`c:gems/ruby`、`c:storage_blocks/ruby`）
- 有序/无序合成配方生成
- 燃料 / 堆肥数据映射（`ruby` / `ruby_apple`）和方块燃烧属性（`ruby_fence`）
- `@ItemAttributes` 给 `#minecraft:swords` 加攻击力和自定义 `testmod:mana` 属性，`@ItemTooltip` 显示魔力，`@ItemComponents` 修改原版苹果堆叠数
- `annolib-mixin` 拦截 `Item.use` / `Item.useOn`（测试模组用钻石剑验证）
- `@Tag(targets = ...)` 把原版钻石/绿宝石加入 `c:gems`
- 注解命令 `/ruby` 和客户端按键 `key.testmod.ruby`
- COMMON 配置 `testmod-common.toml`（`ruby.enabled` / `ruby.damage_bonus`）
- 实体 + 刷怪蛋生成（`testmod:ruby_cow` / `testmod:ruby_cow_spawn_egg`）
- 楼梯 / 台阶 / 栅栏模型生成（`ruby_stairs` / `ruby_slab` / `ruby_fence`）
- 自定义创造栏
- `runData` 数据生成
- 注解网络包：客户端登录发送 `TestRequestPacket`，服务端回复 `TestResponsePacket`

## 验证状态

本仓库在开发机上已验证：

- `gradlew.bat build` 构建通过
- `gradlew.bat :testmod:runData` 正常生成 lang、物品模型、方块模型、blockstate（含楼梯/台阶/栅栏）、刷怪蛋模型、静态/动态贴图、item/block tag、shaped/shapeless/烹饪/切石机配方和燃料/堆肥数据映射
- `testmod/validate-datagen.ps1` 检查 78 项生成文件和内容，全部通过
- 服务端 `TestAudit` 检查 36 项注册、tag、配方、数据映射、属性、组件、描述、实体属性、贴图、命令、配置和 Mixin 行为，36/36 通过
- 1.2.0 发布验证：使用本地 Maven 发布的 `annolib-1.2.0.jar` + `scannerlib-neoforge-1.1.0.jar` 在独立工程启动服务端，`TestAudit` 26/26 通过
- 客户端 `TestClientAudit` 检查 13 项按键、创造栏、资源、lang、配置、tooltip 本地化和贴图资源，13/13 通过
- `:annolib:test` 单元测试 16 项通过
- 生产环境验证：独立 NeoForge 21.1.222 服务器加载 `annolib-1.5.0` + `annolib-mixin-1.5.0` + `scannerlib-1.1.0` + `testmod-1.5.0`，Mixin 成功拦截 `Item.use` / `Item.useOn`，`TestAudit` 36/36；无需 refmap
- `@Texture` 生成 `ruby_copied.png`；`@AnimatedTexture` 生成 16×32 的 `ruby_animated.png` 和 `frametime=10` 的 `.png.mcmeta`
- `testmod` 生成 `neoforge/data_maps/item/furnace_fuels.json`（`ruby` 1600 tick）和 `compostables.json`（`ruby_apple` 0.65）
- 服务端日志确认 `@Flammable` 对 `testmod:ruby_fence` 应用了 `5/20` 燃烧属性
- 服务端日志确认 `@ItemComponents` 把 `minecraft:apple` 的默认堆叠数改为 16
- 服务端日志确认 `@ItemAttributes` 给 `minecraft:diamond_sword` 和 `minecraft:iron_sword` 添加了 `+2` 攻击力和 `+10` 魔力修饰符
- 客户端 tooltip 确认 `minecraft:diamond_sword` 显示 `魔力: +10`
- `runData` 生成 `data/c/tags/item/gems.json`，包含 `minecraft:diamond` 和 `minecraft:emerald`
- 服务端日志确认注册并执行命令 `/ruby`
- 客户端日志确认注册按键 `key.testmod.ruby`，并正常进入世界
- 服务端日志确认注册并加载 `testmod-common.toml`，配置项为 `ruby.enabled` / `ruby.damage_bonus`
- 服务端日志确认 `@Intercept` 加载 1 个拦截器，`beforeRegister` / `afterRegister` 对 `testmod:ruby_wrapped` 执行
- `testmod:ruby_wrapped` 由工厂创建为 `WrappedRubyItem`，字段与注册对象一致，最大堆叠 16
- `gradlew.bat :testmod:runClient` 客户端启动成功，日志显示 9 个条目加入 `testmod:main` 创造栏
- `gradlew.bat :testmod:runServer` 专用服务端启动成功，条目正常注册
- `testmod` 自动注册 2 个注解网络包（`test_request` / `test_response`）
- 客户端日志确认收到 `pong: hello from client`，注解网络包完成一次完整往返
- `PacketCodecsTest` 验证 record 自动 codec 的编码/解码
- `PacketHandlerInvokerTest` 验证 handler 懒加载和调用
- `AnnotationDataTest` 验证 recipe、tag、spawn egg、model、translation、fuel、compostable、flammable 的解析和非法值拒绝

## 测试命令

```bash
gradlew.bat :annolib:test
gradlew.bat :testmod:runData
powershell -ExecutionPolicy Bypass -File testmod/validate-datagen.ps1
gradlew.bat :testmod:runServer
gradlew.bat :testmod:runClient
```

`runServer` / `runClient` 启动后会执行 `TestAudit` / `TestClientAudit`，失败会抛出异常。

## 注解测试覆盖

| 注解 | 验证内容 |
| --- | --- |
| `@Register` | 物品/方块/类注册、namespace、factory 字段与注册对象一致 |
| `@Translation` | `en_us` / `zh_cn` / `ja_jp` 语言键和内容 |
| `@Lang` | 任意 key 的 en/zh 语言键生成，客户端 tooltip 使用该 key 显示本地化文本 |
| `@Model` | 物品模型、楼梯/台阶/栅栏 blockstate、block 模型、刷怪蛋模型 |
| `@Texture` | 静态 PNG 复制到目标路径 |
| `@AnimatedTexture` | 多帧合成为 16×32 竖向 PNG，`.mcmeta` 的 frametime/frames 正确 |
| `@SpawnEgg` | 刷怪蛋物品、实体类型、模型和语言 |
| `@EntityAttributes` | `testmod:ruby_cow` 默认最大生命值为 30 |
| `@Tag` | 条目 tag、block/item tag、`targets` 给原版物品加 tag |
| `@ShapedRecipe` | 配方存在、类型为 shaped、pattern 正确 |
| `@ShapelessRecipe` | 配方存在、类型为 shapeless、结果数量正确 |
| `@CookingRecipe` | 熔炉/烟熏炉配方存在，类型、时间和经验正确 |
| `@StonecuttingRecipe` | 切石机配方存在，结果和数量正确 |
| `@Fuel` | 运行时 `getBurnTime` 为 1600 |
| `@Compostable` | 运行时堆肥概率为 0.65 |
| `@Flammable` | `FireBlock` 的 ignite/burn 分别为 5/20 |
| `@CreativeTab` | 服务端注册、客户端创造栏包含 9 个条目 |
| `@Command` | 命令节点存在且 `/ruby` 执行成功 |
| `@KeyMapping` | 客户端按键列表包含 `key.testmod.ruby` |
| `@Config` | 配置已加载，布尔和数值项正确 |
| `@Packet` / `@PacketHandler` | 客户端登录发送请求，客户端收到 `pong: hello from client` |
| `@Intercept` | before/after 均执行，factory 字段和注册对象一致 |
| `@ItemAttributes` | `#minecraft:swords` 的钻石剑/铁剑存在 +2 攻击力和 +10 魔力 modifier |
| `@ItemComponents` | 原版苹果最大堆叠为 16 |
| `@ItemTooltip` | 钻石剑 tooltip 包含 `魔力: +10` |
| `@MixinItemBehavior` | `Item.use` / `Item.useOn` 对钻石剑完成拦截，`null` 时正确 pass-through |

## 许可

MIT
