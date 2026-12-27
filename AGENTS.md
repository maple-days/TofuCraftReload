# TofuCraftReload

> 本文件是该仓库的说明文档：正文在这里，README.md 只保留统一开头与指向这里的链接。

[maple-days/TofuCraftReload](https://github.com/maple-days/TofuCraftReload) 是
[0999312/TofuCraftReload](https://github.com/0999312/TofuCraftReload) 的 fork，服务于《打脸日常》整合包（MapleDays）。
上游是 Minecraft 1.12.2 的豆腐工艺（TofuCraft）重制版。

本 fork 目前的改动是：把构建迁到 **Cleanroom ForgeDevEnv**、适配新 MCP 映射的方法名、修复盐炉崩溃及其他错误 null；
其余游戏逻辑保持上游原样。

## 豆腐工艺是什么

TofuCraftReload 围绕豆腐和豆制品展开：

- 拔草可以找到大豆种子，像小麦、胡萝卜一样种植和收获。
- 制作盐炉得到盐，再做豆腐；模组里还有研磨、压榨、油炸、聚合等机器。
- 有各种豆腐食物和豆腐工具，还有一个独立的豆腐世界与豆腐 Boss。
- 支持 CraftTweaker；`ct_example/000000.zs` 里有机器配方的 ZenScript 示例。

原上游 README 提示模组仍在开发中，游玩时注意备份存档。

## 修复：盐炉界面 Shift 点击崩溃

**症状**：打开盐炉（`cn.mcmod.tofucraft.gui.GuiSaltFurnace`）后，按住 Shift 点击空槽位，客户端崩溃：

```
java.lang.NullPointerException: Cannot invoke "net.minecraft.item.ItemStack.func_190926_b()" because "itemstack7" is null
    at net.minecraft.inventory.Container.slotClick(Container.java:255)
    at net.minecraft.client.multiplayer.PlayerControllerMP.windowClick(PlayerControllerMP.java:593)
```

**根因**：原版 `Container.slotClick` 的 Shift 点击（`QUICK_MOVE`）分支会把 `transferStackInSlot(...)` 的返回值立刻拿去调用 `isEmpty()`，
原版约定这个返回值不能是 `null`（默认实现返回 `ItemStack.EMPTY`）。
但 `src/main/java/cn/mcmod/tofucraft/inventory/ContainerSaltFurnace.java:115` 原来写的是：

```java
ItemStack itemStack = null;
```

空槽（或 `slot == null`）时不会进入 `if (slot != null && slot.getHasStack())`，最后在第 182 行直接把 `null` 返回，
于是原版调用 `itemstack7.isEmpty()` 时空指针。非空槽时才有 `itemStack = itemStack1.copy()`，所以只有 Shift 点击空槽会触发。

**修法**：把初始值改为 `ItemStack.EMPTY`：

```java
ItemStack itemStack = ItemStack.EMPTY;
```

其它 7 个豆腐机器容器的同类方法本来就用 `ItemStack.EMPTY`，没有跟着改。

**验证**：`gradlew.bat build` 已真实编译通过；用 `javap` 看 `build/libs/TofuCraftReload-<mod_version>.jar` 里的
`ContainerSaltFurnace.func_82846_b`，开头和所有早退分支都返回 `ItemStack.EMPTY`（`field_190927_a`）。
本次没有启动客户端做游戏内复测。

## 其他错误 null 的排查与修复

之后又用 SpotBugs 4.8.6（`-effort:max -high`）扫了 `build/classes/java/main`，并逐条人工核对：

- `BlockTofuDoor.getItemDropped`：门的上半格原来返回 `null`。原版 `BlockDoor` 对上半格返回 `Items.AIR`，
  而 `Block.getDrops` 只跳过 `Items.AIR`，`null` 会进入 `new ItemStack(null, ...)`。现改为 `Items.AIR`。
- `BlockApricotLeaves.getWoodType` / `BlockTofuLeaves.getWoodType`：`BlockLeaves` 的这个抽象方法按非空契约使用，
  原来返回 `null` 会让调用方（如外部模组的树叶着色/Tooltip）NPE。两者统一返回 `BlockPlanks.EnumType.OAK` 作为无害的默认树木类型；
  本模组自己的掉落与拾取逻辑本来就已覆写，不依赖该返回值。
- `TileEntityTFCollector.getName()`：原来返回 `null`，违反 `IInventory` / `IWorldNameable` 的名称契约。
  现返回已有的翻译键 `tile.tofucraft.tfcollector.name`，并补了 `getDisplayName()`（`TileEntity.getDisplayName()` 的默认值本身就是 `null`，
  只改 `getName()` 还不够）。
- `TileEntitySaltFurnace.canDrain(Fluid)`：原来直接对 `nigariTank.getFluid()` 取 `getUnlocalizedName()`，空罐会 NPE；
  而且用 `==` 比较 String 也不可靠。现先判空并比较 `Fluid` 实例（与 `FluidStack.isFluidEqual` 判流体的方式一致）。

SpotBugs 剩余的两条 high 级别 NP 提示是 `BiomeProviderTofu.getBiome(BlockPos)` 传 `null` 默认 Biome，以及
`ChunkProviderTofu.recreateStructures` 给 `MapGenBase.generate` 传 `null` ChunkPrimer；两处都与原版 1.12.2 的写法一致，
不是本模组引入的问题，没有改。

## 修复：高汤配方的未注册物品引用（上游 issue #117）

上游 [issue #117](https://github.com/0999312/TofuCraftReload/issues/117) 报告九个配方引用了未注册的 `tofucraft:dashi`。
核对当前源码：独立的 `dashi_bottle` 声明已注释（`ItemLoader.java:268`），高汤现在由
`sauce_bottle` 的 metadata 1 表示（`ItemLoader.java:274-283`），`TofuOreDictLoader.java:35,44` 的 `foodDashi` 也指向
`sauce_bottle:1`。已有的 `dashi.json` 产物、`tofu_food_6.json`、`tofu_food_9.json`、`tsuyubowl_glass_0.json` 都已改用这个表示。

因此把九个配方里的

```json
{ "item": "tofucraft:dashi", "data": 32767 }
```

改成

```json
{ "item": "tofucraft:sauce_bottle", "data": 1 }
```

涉及：`foodset_18.json`、`foodset_26.json`、`foodsetcontain_8.json`、`foodsetcontain_9.json`、
`foodsetcontain_11.json`、`foodsetcontain_11_alt.json`、`foodsetcontain_12.json`、`foodsetcontain_13.json`、
`foodsetcontain_15.json`（都在 `src/main/resources/assets/tofucraft/recipes/`）。

验证：196 个配方 JSON 全部可解析，`recipes/` 中不再有 `tofucraft:dashi`，`gradlew build` 通过。没有启动游戏实机验证。

## 修复：MMLib 2.3.0 启动崩溃与 mod 显示名

MapleTest 运行时装的是 `MMLib-2.3.0.jar`。该版本的 `FoodInfo` 已从
`cn.mcmod_mmf.mmlib.item.food.FoodInfo` 移到 `cn.mcmod_mmf.mmlib.item.info.FoodInfo`，
而 fork 之前仍用仓库里的 MMLib 1.5.0 编译，启动时报：

```
NoClassDefFoundError: cn/mcmod_mmf/mmlib/item/food/FoodInfo
    at cn.mcmod.tofucraft.item.ItemLoader.<clinit>(ItemLoader.java:43)
```

已改为用 [MMLib 2.3.0](https://github.com/0999312/MMLib/tree/1.12.2) 编译：
`libs/MMLib-2.3.0.jar` 通过 `rfg.deobf(project.files(...))` 进入 `implementation`，并更新 `ItemLoader` 的 `FoodInfo` import。
`@Mod` 的依赖下限同步改为 `required-after:mm_lib@[2.3.0,)`。
MMLib 2.3.0 的类还引用了几个可选 API，所以另外把 MMLib 1.12.2 分支自带的
`ToughAsNails-1.12.2-3.1.0.141-universal-deobf.jar`、`Pam's+HarvestCraft+1.12.2zg-deobf.jar`
以及之前已随仓库携带的 `TerraFirmaCraft-MC1.12.2-1.0.6.133-deobf.jar` 作为 `compileOnly`；
它们不打包、也不要求玩家安装。

mod 的显示名改为 `TofuCraftReloaded - Unofficial`：
`gradle.properties` 的 `mod_name` 和生成的 `Tags.MOD_NAME` 控制 `mcmod.info` 的 `name` 与 `TofuMain.NAME`，
这样 FML 的 mod 列表名和 `mcmod.info` 一致。`mod_id`（`tofucraft`）和 `archive_name`（`TofuCraftReload`）保持不变。
`TofuMain.VERSION` / `TofuMain.NAME` 现在都取自生成的 `Tags` 类，不要再写死字面量。

验证：`gradlew build` 通过；产物 `mcmod.info` 与 `TofuMain.NAME` 都是新显示名，`ItemLoader.class` 只引用新的
`mmlib/item/info/FoodInfo` 路径；**还没有启动游戏实机验证**。

## 修复：盐卤右键空气时客户端假消失

`ItemNigari.onItemRightClick` 在客户端 `worldIn.isRemote` 分支原来写的是：

```java
return new ActionResult<ItemStack>(EnumActionResult.PASS, ItemStack.EMPTY);
```

1.12.2 的 `PlayerControllerMP.processRightClick` 只要返回的 `ItemStack` 不是原对象或数量变了，就会执行
`player.setHeldItem(hand, itemstack1)`（`EnumActionResult.PASS` 也一样）。所以客户端按下右键后本地手持槽被设成空；
服务端没有消耗盐卤，之后同步/丢弃又会把真 item 显示回来，看起来像「右键空气消失，按 Q 又回来」。

现在客户端分支返回当前手持的盐卤，保持原对象、原数量：

```java
return new ActionResult<ItemStack>(EnumActionResult.PASS, playerIn.getHeldItem(handIn));
```

服务端逻辑没变：只有命中豆浆类流体（`BlockLoader.SOYMILK` / `SOYMILKHELL` / `ZUNDASOYMILK`）才把该方块换成对应的豆腐块；
生存模式消耗 1 个盐卤并返回玻璃瓶。`gradlew build` 通过，未启动游戏实机验证。

## 修复：天妇罗模型、葱中键选取贴图与 JEI 分类翻译

- `酱汁汉堡肉天妇罗`（FoodInfo 名 `tofuhamburgta`）的模型文件大小写写错了：`ItemRegister` 按
  `item.getInfo()[i].getName()` 查找 `models/item/<name>.json`，但仓库里的文件叫 `tofuHamburgta.json`。
  MapleTest 日志里对应的是 `Exception loading model for variant tofucraft:tofuhamburgta#inventory` /
  `FileNotFoundException: tofucraft:models/item/tofuhamburgta.json`。已把模型改名为小写 `tofuhamburgta.json`
  （贴图 `textures/items/tofuhamburgta.png` 本来就在）。
- `葱`：实机反馈**放置出来的 `blockleek` 方块模型正常，只有中键选取拿到的 `blockleek` 物品是紫黑块**。
  最初以为是旧式 inline blockstate 模型的问题，曾把 `blockleek` / `blockleek_crop` 改成显式模型；这次改造没有修好问题，
  反而因为删了 `blockleek_crop` 的 `inventory` variant 让日志报 `blockleek_crop#inventory` 缺模型，已把那批模型改动全部回退。
  真正原因：`BlockLeek.damageDropped` 返回 16（破坏掉落物 `ItemLoader.material` 的 meta 16），而原版
  `Block.getItem(world, pos, state)` 用 `damageDropped(state)` 作为 `ItemStack` 的 metadata，`Block.getPickBlock` 默认调用它。
  因此中键拿到的是 `tofucraft:blockleek` 的 **meta 16**；而 `blockleek` 的物品模型只注册在 meta 0
  （`BlockRegister.registerRender(LEEK)`），`ItemModelMesher` 查不到 meta 16 的模型，显示紫黑块。
  修法：`BlockLeek` 覆写 `getItem(World, BlockPos, IBlockState)` 返回 `new ItemStack(Item.getItemFromBlock(this), 1, 0)`。
  `damageDropped` 保持 16 不变，破坏后的掉落仍是葱物品。
- JEI 四个分类的 `getTitle()` 使用 `jei.tofucraft.category.{aggregator,advanced_aggregator,compressor,crusher}`，
  但所有 lang 文件都没有这几个键。已给 `en_us.lang`、`zh_cn.lang`、`ja_jp.lang`、`zh_tw.lang` 都补上对应翻译
  （沿用机器名称，例如 `Tofu Aggregator` / `豆腐聚合器`、`Tofu Force Crasher` / `豆腐能粉碎机`）。

`gradlew build` 通过；本轮版本号以 `gradle.properties` 为准。未启动游戏实机验证。

## 新增：1.12.2 版 JEI 补充分类

按照 [lingmu0/jei-tofucraft](https://github.com/lingmu0/jei-tofucraft) 的思路，为 1.12.2 补 JEI 信息分类；
数据全部按本仓库 1.12.2 的实际实现重写，不照搬它的 1.20.1 配方与数值。新增 7 个分类（UID 均为 `tofucraft.*`）：

- `tofucraft.fermentation` 发酵与熟成（6 条）：味噌桶、味噌豆腐桶、豆瓣酱桶、纳豆床、豆曲；
  1.12.2 的成熟味噌桶破坏是 6 味噌 + 空木桶，豆曲是在背包等 18000 刻（不是新版的 2400 刻）。
- `tofucraft.salt_making` 制盐与卤水（3 条）：盐炉需要上方装水的炼药锅、每格水 200 刻产 2 盐 + 20mB 盐卤，
  卤水罐容量 120mB；盐盘每格水晒干先得 1 盐，再瓶取 1 盐卤。
- `tofucraft.tofu_breaking` 豆腐块挖掘拆分（11 条）：按 `BlockTofuBase.quantityDropped` 返回 4 个；精准采集保留整块。
- `tofucraft.world_interaction` 世界内特殊获取（7 条）：嫩豆腐低温冻结成冻豆腐、火/岩浆上方结豆皮、豆渣副产物、
  未成熟大豆收毛豆、豆腐牛挤豆浆、毛豆箭处理史莱姆、羊毛上种豆芽。热源只用下方 2 格内的火/岩浆（3~4 格只有 heat=1，不会生成豆皮）。
- `tofucraft.bittern` 豆浆凝固（3 条）：盐卤右键三种豆浆源，分别得到嫩豆腐/地狱豆腐/毛豆豆腐并返还玻璃瓶。
- `tofucraft.harden` 豆腐压制（2 条）：木棉豆腐压成石豆腐、石豆腐压成钢豆腐。
- `tofucraft.tf_fuel` TF 能量燃料（从 `TofuEnergyMap` 动态读取 19 个物品 + 2 个流体条目）。
  1.12.2 的流体键带消耗量，必须用 `getKey().getAmount()` 显示；`SOYMILKHELL` 是 70mB -> 200 TF，
  不能像新版插件那样把 `entry.getValue()` 当成 mB。

未加 `soymilk_cauldron`（1.12.2 没有炼药锅干酪物品/流程）和 `tofu_work_station`（1.12.2 的 `BlockTofuStation`
只有朝向属性，是纯装饰方块，没有 TileEntity、GUI 或配方工厂）；也没有可套用的 `Bittern/Harden/TofuPot/TFRecipe`
新版 Mixin 目标，1.12.2 没这些 JEI 分类。需要读取燃料表时给 `TofuEnergyMap` 新增了
`getRecipes()` / `getFluidRecipes()` 只读视图（不启用 mixin）。

实现：新增 `InfoRecipe`、`InfoCategory`、`TofuInfoRecipeMaker`、`TfFuelRecipe`、`TfFuelRecipeMaker`、
`CategoryTfFuel`，并在 `JEICompat` 注册；新增浅色底板 `textures/gui/jei_info.png`、`jei_tf_fuel.png`。
语言键用 `jei.tofucraft.category.*` / `jei.tofucraft.*`，
en_us / zh_cn / ja_jp / zh_tw 各 29 条。`gradlew build` 通过；尚未启动客户端检查实际排版。

同一未发布版本里，豆腐喇叭的配方 `recipes/bugle.json` 改为：
第一行空、第二行左铁中豆腐宝石、第三行铁铁铁；铁仍是 4 个 `ingotIron`，豆腐宝石用
`tofucraft:material` 的 metadata 18（豆腐矿掉落物）。

## 构建（Cleanroom ForgeDevEnv）

构建已按 [CleanroomMC/ForgeDevEnv](https://github.com/CleanroomMC/ForgeDevEnv) 模板替换掉旧的 ForgeGradle 2.3 + Gradle 4.8.1：

| 项 | 值 |
|---|---|
| Gradle | 9.7.0（wrapper） |
| 构建插件 | RetroFuturaGradle 2.0.3 |
| Minecraft | 1.12.2 |
| Forge | 14.23.5.2847 |
| MCP 映射 | `stable_39` |
| 编译用 Java | 8（Gradle toolchain，Azul，可由 foojay 自动下载） |
| 启动 Gradle 的 Java | 25 |

注意：**是 Java 25 启动 Gradle，不是用 Java 8 启动这个 wrapper**；编译任务再由 toolchain 使用 Java 8。

Windows 下：

```bat
set "JAVA_HOME=C:\Program Files\Java\azul-25.0.2"
gradlew.bat build
```

PowerShell 下：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\azul-25.0.2'
.\gradlew.bat build
```

- 产物在 `build/libs/`：
  - `TofuCraftReload-<mod_version>.jar`：**安装/发布用这个**，已 reobf；
  - `TofuCraftReload-<mod_version>-dev.jar`：开发环境用，不要发给玩家；
  - `TofuCraftReload-<mod_version>-sources.jar`：源码包。
- 文件名里的 `TofuCraftReload` 来自 `gradle.properties` 的 `archive_name`，不是从 `mod_id` 推导出来的；
  `mod_id = tofucraft` 仍只用于注册名，不要为了让文件名好看去改它。
- 用 `./gradlew build`（或 `gradlew.bat build`）即可；其它 IDE/运行任务由 ForgeDevEnv 提供，例如 `runClient`、`runServer`。
- 如果改了 `build.gradle` 或 `gradle/scripts/*`，回到 IDEA 后要重新同步 Gradle 工程。
- 旧的 `build.bat`、`build_debug.bat`、`eclipse.bat`、`init.bat`、`build - 副本.bat` 是 ForgeGradle 2.3 时代的脚本，已删除；不要照抄旧文档里的命令。

### 构建文件

- `build.gradle`、`settings.gradle`、`gradlew`、`gradlew.bat`、`gradle/wrapper/*`、`gradle/scripts/*` 来自 CleanroomMC/ForgeDevEnv 模板。
- 本项目在 `build.gradle` 中只把 `archivesName` 改成 `propertyString('archive_name')`；项目依赖写在 `gradle/scripts/dependencies.gradle` 末尾。
- `use_mixins = false` 且 `mixin_configs =`（空）。本仓库没有 mixin 配置，不要让模板的默认值把不存在的 `MixinConfigs` 写进清单。
- `use_tags = true`，`tag_class_name = ${root_package}.Tags`，生成 `cn.mcmod.tofucraft.Tags`。
  `TofuMain.VERSION` 现在引用 `Tags.VERSION`；上游原来的 `"@version@"` 占位文本已被移除。
- `mcmod.info` 与 `pack.mcmeta` 使用模板占位符，版本由 `gradle.properties` 的 `mod_version` 注入。

### MCP 映射迁移

旧构建用 `snapshot_20171003`，ForgeDevEnv 默认用 `stable_39`。`stable_39` 改过的 MCP 名字已在 `src/main/java` 里同步（共 54 个 Java 文件，只有改名，没有改逻辑）：

| 旧名 | `stable_39` 名 |
|---|---|
| `setUnlocalizedName` | `setTranslationKey` |
| `EnumFacing.getFront` | `EnumFacing.byIndex` |
| `EnumFacing.getHorizontal` | `EnumFacing.byHorizontalIndex` |
| `EnumFacing.getFrontOffsetX/Y/Z` | `EnumFacing.getXOffset/YOffset/ZOffset` |
| `World.getChunkFromBlockCoords` | `World.getChunk` |
| `Block.onBlockDestroyedByPlayer` | `Block.onPlayerDestroy` |
| `Vec3d.addVector` | `Vec3d.add` |
| `Block.getBlockLayer` | `Block.getRenderLayer` |
| `Block.onEntityCollidedWithBlock` | `Block.onEntityCollision` |
| `CreativeTabs.getTabIconItem` | `CreativeTabs.createIcon` |

### 依赖

`gradle/scripts/dependencies.gradle` 里保留了上游的集成依赖：

- JEI `4.14.3.238`：API 是 `compileOnly`，完整 jar 是 `runtimeOnly`；来自 BlameJared Maven。
- Tinkers' Construct `1.12.2-2.12.0.157`：来自 Progwml6 Maven。
- Mantle `1.12-1.3.3.55`：`curse.maven:mantle-74924:2713386`，走模板已有的 CleanroomMC CurseMaven 仓库。
- CraftTweaker `1.12-4.1.20.718`：来自 BlameJared Maven，POM 会带出 API 与 ZenScript。
- `libs/MMLib-2.3.0.jar`：`implementation`，经 `rfg.deobf(project.files(...))` 去混淆；`TofuMain` 声明 `required-after:mm_lib@[2.3.0,)`。
- MMLib 2.3.0 的 API 依赖（`TerraFirmaCraft-MC1.12.2-1.0.6.133-deobf.jar`、`ToughAsNails-1.12.2-3.1.0.141-universal-deobf.jar`、`Pam's+HarvestCraft+1.12.2zg-deobf.jar`）：只是可选 API 的 `compileOnly`，不打包也不要求玩家安装。
- `libs/SlashBlade-mc1.12-r28-deobf.jar`：可选兼容，作为 `compileOnly`。

旧的 `jei-integration` 依赖在源码里没有引用，迁移时没有保留。

## 目录速览

- `src/main/java/cn/mcmod/tofucraft/`：主代码；`compat/` 下是 Tinkers、JEI、CraftTweaker、SlashBlade、TFC 的兼容层。
- `src/main/resources/`：`mcmod.info`、`pack.mcmeta`、`assets/`。
- `ct_example/000000.zs`：CraftTweaker 机器配方示例，不是模组运行必需的脚本。
- `libs/`：仓库自带的 deobf 编译依赖（见上）。
- `gradle/scripts/`：ForgeDevEnv 的 Gradle 脚本；新增依赖优先放在 `dependencies.gradle`。

## 版本与发布

- 当前版本只看 `gradle.properties` 的 `mod_version`，不要在代码、资源、文档里抄当前数字。
- 版本号必须是严格 SemVer（`MAJOR.MINOR.PATCH`，可带预发布/构建元数据）。上游原来的四段式版本号已不再使用，fork 的基线已整理为三段式。
- 版本只在发版时递增；已发布的版本号绝不复用。tag 用小写 `v` + 完整版本号，打在发布提交上。
- 产物名由 `archive_name` 决定；改 `archive_name` / `mod_id` 时按工作区根 `AGENTS.md` 的改名检查表处理。

## 来源与致谢

- 上游：[0999312/TofuCraftReload](https://github.com/0999312/TofuCraftReload)（MIT，Copyright (c) 2019 0999312，见 [LICENSE](LICENSE)）。
- 原模组作者/贡献者：`bagu_chan`、`0999312` 及上游贡献者；fork 由 MFn233（maple-days）维护。
- 构建模板：[CleanroomMC/ForgeDevEnv](https://github.com/CleanroomMC/ForgeDevEnv)（MIT）。详见 [LICENSE](LICENSE)。
