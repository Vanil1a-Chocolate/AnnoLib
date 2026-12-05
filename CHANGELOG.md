# Changelog

## 1.5.1

### 工程维护

- 将 `AnnoLibData` 拆分为 `AnnoLibDatagen` 和独立 provider
- 新增不可变 `EntryDeclaration`，与可变 `ScannedEntry` 分离
- 新增 `ScanResult` 快照，datagen 不再依赖多个静态列表访问器
- 拆出 `RegistrationService`、`InterceptorService` 以及命令/配置/实体属性/燃烧/物品属性/组件/描述服务
- `AnnoLib` 从约 1437 行降至 121 行
- `mod_version` 集中到根 `gradle.properties`
- 新增 GitHub Actions CI：单元测试、datagen 校验、生成资源检查和无头服务端审计
- 生产 NeoForge 服务器验证 Mixin：`Item.use` / `Item.useOn` 正常拦截，无需 refmap

### 测试

- 单元测试：16 项
- 服务端 `TestAudit`：36/36
- 客户端 `TestClientAudit`：13/13
- datagen 校验：78/78
- 生产服务端 `TestAudit`：36/36

### 安装要求

- Minecraft 1.21.1
- NeoForge 21.1.222+
- Java 21
- 运行时安装 `annolib-1.5.1.jar` 和 `scannerlib-neoforge-1.1.0.jar`
- 可选安装 `annolib-mixin-1.5.1.jar`

## 1.5.0

### 贴图生成

- 新增 `@Texture`：复制静态 PNG 到生成资源
- 新增 `@AnimatedTexture`：多帧 PNG 合成竖向纹理并生成 `.png.mcmeta`
- 支持已有竖向 PNG：`strip = "..."`
- 支持只写 `.mcmeta`：`frames` 和 `strip` 都为空
- `target` 为空时，物品默认 `item/<id>`，方块默认 `block/<id>`
- `@Model` 的 `texture` 为空时自动使用生成纹理的目标路径
- 源文件相对 `src/main/resources`，找不到时回退到 `src/main/animations`
- 第一版不做 GIF 自动转换

### 测试

- 服务端 `TestAudit`：36 项，36/36 通过
- 客户端 `TestClientAudit`：13 项，13/13 通过
- `testmod/validate-datagen.ps1`：78 项生成文件检查通过
- `annolib:test`：15 项单元测试通过

### 安装要求

- Minecraft 1.21.1
- NeoForge 21.1.222+
- Java 21
- 运行时安装 `annolib-1.5.0.jar` 和 `scannerlib-neoforge-1.1.0.jar`
- 可选安装 `annolib-mixin-1.5.0.jar`

## 1.4.0

### 任意语言键

- 新增 `@Lang` / `@Lang.Entry`
- 不要求 `@Register`，可为 tooltip、命令消息、配置说明等任意 key 生成语言
- 支持 `en` / `zhCn` / `other`
- 同一个 mod 内重复 key 会在启动时报错

### 实体属性

- 新增 `@EntityAttributes` 和 `EntityAttributesHandler`
- 通过 `EntityAttributeCreationEvent` 注册实体默认属性
- 支持多个实体 id、`priority` 和失败回退

### 配方扩展

- 新增 `@CookingRecipe`：`SMELTING` / `BLASTING` / `SMOKING` / `CAMPFIRE`
- 新增 `@StonecuttingRecipe`
- 自动生成 recipe id、进度和类型默认时间

### 测试

- 服务端 `TestAudit`：35 项，35/35 通过
- 客户端 `TestClientAudit`：10 项，10/10 通过
- `testmod/validate-datagen.ps1`：70 项生成文件检查通过
- `annolib:test`：15 项单元测试通过

### 安装要求

- Minecraft 1.21.1
- NeoForge 21.1.222+
- Java 21
- 运行时安装 `annolib-1.4.0.jar` 和 `scannerlib-neoforge-1.1.0.jar`
- 可选安装 `annolib-mixin-1.4.0.jar`

## 1.3.0

### 可选 Mixin 模块

- 新增 `annolib-mixin` 和 `@MixinItemBehavior`
- 新增 `ItemUseHandler`（`Item.use`）和 `ItemUseOnHandler`（`Item.useOn`）
- 支持 `mods` / `items` / `tags` 过滤和 `priority`
- 返回 `null` 继续原逻辑，返回结果取消原逻辑
- 只拦截方法行为，不替换注册对象

### 物品描述与武器示例

- 新增 `@ItemTooltip` 和 `ItemTooltipHandler`
- 基于 `ItemTooltipEvent`，不需要 Mixin
- 支持 `mods` / `items` / `tags` 过滤和 `priority`
- 测试模组新增 `testmod:mana` 自定义属性
- `@ItemAttributes` 给 `#minecraft:swords` 加 +2 攻击力和 +10 魔力
- 客户端 tooltip 动态显示魔力值

### 测试

- 服务端 `TestAudit`：31 项，31/31 通过
- 客户端 `TestClientAudit`：9 项，9/9 通过
- `testmod/validate-datagen.ps1`：56 项生成文件检查通过
- `annolib:test` 单元测试通过

### 安装要求

- Minecraft 1.21.1
- NeoForge 21.1.222+
- Java 21
- 运行时安装 `annolib-1.3.0.jar` 和 `scannerlib-neoforge-1.1.0.jar`
- 可选安装 `annolib-mixin-1.3.0.jar`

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
