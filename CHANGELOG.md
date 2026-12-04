# Changelog

## Unreleased

### Optional Mixin module

- Added `annolib-mixin` with `@MixinItemBehavior`
- Added `ItemUseHandler` for `Item.use`
- Added `ItemUseOnHandler` for `Item.useOn`
- Supports mod/item/tag filters and priorities
- Returns `null` to continue original behavior, or a result to cancel it
- No registry object replacement

### Item tooltips and weapon example

- Added `@ItemTooltip` and `ItemTooltipHandler`
- Tooltip handlers support `mods` / `items` / `tags` filters and priorities
- Uses `ItemTooltipEvent`; no Mixin required
- Added the `testmod:mana` example attribute
- `@ItemAttributes` now applies +2 attack damage and +10 mana to `#minecraft:swords`
- The client tooltip shows the matching mana value

### Testing

- Server `TestAudit` now covers 31 checks, including tag-based attributes and mana
- Client `TestClientAudit` now covers 9 checks, including the weapon tooltip

## 1.2.0

### 结构

- 拆分为 `api`（`annolib-api`）和 `annolib`（NeoForge 实现）
- `annolib` mod jar 内含 API class，现有用户依赖方式不变
- `annolib-api` 可用于只编译注解/API 的库

### 注册与 datagen

- `@Register`：字段/类注册、自动注册表推断、自动 BlockItem、创造栏、`factory` 安全包装
- `@Translation`：`en_us`、`zh_cn` 及任意 locale
- `@Model`：物品/方块模型、blockstate，支持 `CUBE_ALL`、`STAIRS`、`SLAB`、`FENCE`
- `@Tag`：item/block tag，支持 `targets` 给已有条目加 tag
- `@ShapedRecipe` / `@ShapelessRecipe`：合成配方和进度

### 运行时内容

- `@SpawnEgg`：实体刷怪蛋、颜色、模型、语言、创造栏
- `@Fuel` / `@Compostable`：NeoForge 燃料/堆肥数据映射
- `@Flammable`：方块燃烧属性
- `@Command` / `AnnoCommand`：根命令注册
- `@KeyMapping`：客户端按键注册
- `@Config`：`ModConfigSpec` 自动注册
- `@Packet` / `@PacketHandler`：PLAY 阶段注解网络包
- `@Intercept`：AnnoLib 条目的注册前/后钩子
- `@ItemAttributes`：通过 `ItemAttributeModifierEvent` 给任意物品加属性
- `@ItemComponents`：通过 `ModifyDefaultComponentsEvent` 修改任意物品的默认组件

### 稳定性

- 注册前包装使用 `@Register(factory = ...)`，避免产生未注册的 intrusive holder
- `@Intercept` 只允许原地修改，不允许替换注册对象
- `@ItemAttributes` / `@ItemComponents` 不替换物品对象，支持原版和其他模组物品

### 测试

- `AnnotationDataTest`：注解解析、非法 recipe/tag/fuel/compostable/flammable 等
- 服务端 `TestAudit`：26 项运行时检查
- 客户端 `TestClientAudit`：8 项客户端检查
- `testmod/validate-datagen.ps1`：56 项生成文件检查
- 客户端网络包完整往返验证
- 使用本地 Maven 发布的 `annolib-1.2.0.jar` + `scannerlib-neoforge-1.1.0.jar` 在独立工程启动服务端，`TestAudit` 26/26 通过

### 安装要求

- Minecraft 1.21.1
- NeoForge 21.1.222+
- Java 21
- 运行时同时安装：
  - `annolib-1.2.0.jar`
  - `scannerlib-neoforge-1.1.0.jar`

### 已知限制

- 不自动注册实体渲染器、实体属性、生成规则或 loot table
- 方块模型只支持 `CUBE_ALL`、`STAIRS`、`SLAB`、`FENCE`
- 合成配方只支持 shaped/shapeless，分类固定为 `MISC`
- 网络包只支持 PLAY 阶段单向包
- 当前版本不包含全局 Mixin 拦截
- `annolib-api` 仍引用 NeoForge/Minecraft 类型，Fabric 适配尚未实现
