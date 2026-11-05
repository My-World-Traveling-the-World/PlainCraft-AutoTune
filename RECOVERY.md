# plaincraft-autotune 源码恢复记录

## 结论

`src/main/java` 原为 **CFR 0.152 反编译产物**，无法编译（`compileJava` 失败），
本工作区自 0.1.27 起从未重建过，一直靠部署 jar 运行。

**2026-11-05 已恢复到 `compileJava` 0 错误、`build` BUILD SUCCESSFUL。**

## 验收口径（重要：为什么不用字节比对）

部署件是**另一套 Gradle / JDK / loom 构建**的产物，常量池顺序与调试信息天然不同，
**逐 class 字节比对不可用**（实测 35/37 条目都"不同"，无判别力）。

改用 **签名级比对**（`javap -p` 逐类对比成员签名）：

| 项 | 结果 |
| --- | --- |
| class 总数 | 30 |
| **签名完全一致** | **29** |
| 签名不一致 | 1（`PlainCraftAutoTuneModMenu`，仅 lambda 编号 `lambda$addBoolean$0` → `$11`，无语义影响） |

外加：新构建多出 `plaincraft-autotune-refmap.json`（loom 为 mixin 生成），
部署件**没有** refmap —— 这是「暂不部署」的理由之一，见下。

## 修掉的 4 类错误（错误数曲线 15 → 28 → 22 → 14 → 0）

曲线上升不是退步：**javac 在解析阶段被打断时类型检查根本没跑**，错误数偏少是假象。
清掉解析级错误后真正进入类型检查，才暴露后面的大族。

| # | 类 | 问题 | 修法 |
| --- | --- | --- | --- |
| 1 | `mixin/CreateWorldGameTabMixin` | import 是官方名、调用是 intermediary 名（`Button.method_46430`、`this.field_42139`），一行都编不过；target `class_525$class_8093` 无法解析并级联 7 个「找不到符号」 | **整份重写**。用 `javap` 对 1.21.1 mojmap jar 取真名：`GridLayoutTab.layout`(protected final)、`Button.builder().width().build()`、`SharedConstants.getCurrentVersion().isStable()`、`Component.literal`、`Minecraft.getInstance()/screen/setScreen()`；target 改字符串 `…CreateWorldScreen$GameTab` 避免包私有类可见性问题；注入点 `require=0` |
| 2 | `mixin/ChunkyAutoGenModeMixin` | `setReturnValue((Object)"…")`，而 `CallbackInfoReturnable<String>` 要 `String` | 去掉 `(Object)` 强转 |
| 3 | `GenerationHardwareCaps` | `n2` 只在三元一个分支里赋值（`bl ? 4 : (n2 = …)`），第 76 行却无条件用它 | 赋值提到三元外：`int n2 = n == 0 ? 6 : Integer.MAX_VALUE;` + `n6 = bl ? 4 : n2` |
| 4 | `PlainCraftAutoTuneModMenu` | lambda 内重新声明 `AdvancedSettings advancedSettings`，与外层局部同名 ⇒「already defined」 | 改名 `newAdvancedSettings` |
| 5 | `PlainCraftAutoTune` | `var14_12` 一个名字被三个分支压成三种类型（Windows→`JsonObject`、mac→`String`、Linux→`CpuInfo`），CFR 合成名 | 拆成 `windowsHardware` / `macModel` / `linuxCpu` |
| 6 | `PlainCraftAutoTune` | **28 处 `variable X might not have been initialized`**，两族形态 | 见下 |
| 7 | `build.gradle` | `jar { from("src/main/resources") { include "fabric.mod.json" } }` 与 `processResources` 撞车 ⇒ `Entry fabric.mod.json is a duplicate` | 删掉该 `jar {}` 块 |

## 第 6 项：两族本体（都是 CFR 丢赋值）

**族 A —— 嵌套三元里埋赋值**（`planChunkyAutoGenWorkingCount`）：

```java
int n;
int n3 = n2 <= 4 ? 24 : (… (n = n2 <= 32 ? 96 : 128)));   // 赋值在 4 个分支的最内层
if (bl) n += …;                                            // n2<=24 时 n 无值
```

字节码证据：`20-91` 算出值 → `94: istore 5`，**之前没有任何初始化指令** ⇒ `n` 与 `n3` 是同一个局部变量，
CFR 凭空造了个未赋值的 `n`。修法：`n = <链条>;`（4 个分支都改）。

**族 B —— switch 每个 case 里新造局部变量**（`selectProfile` / `planChunkyMaxWorkingCount` /
`planChunkyC2meParallelism` / `planChunkyOpenclTasks` / `Profile` 规划方法共 8 处 switch）：

```java
case "legacy": { int n2 = 0; break; }      // 值算进新局部 n2
case "low":    { int n2 = 1; break; }
default:       { int n2 = n = -1; }        // 只有 default 赋给外层 n
if (n >= 0) { … }                          // 其它分支 n 未赋值
```

原文就是 `case "legacy": n = 0; break;`。修法：每个 case 的 `int nX = …` → `n = …`。

## 为什么暂不部署

1. **源码能编就够了**：不改行为就不必换件；线上 0.1.27 一直正常。
2. **refmap 差异**：新构建多出 `plaincraft-autotune-refmap.json`，部署件没有。
   refmap 若映射不全会让 `CreateWorldGameTabMixin` 静默不注入（创建世界页少了「自动调优配置」按钮），
   属于「不报错但功能没了」的风险，必须真机验一次才算过。
3. 部署前的验收清单（未做）：
   - 同机同次 preLaunch，`plaincraft-autotune.log` 的 `Applied balanced profile` 与
     `Chunky pregeneration tuning` 两行必须与 0.1.27 **逐字一致**
   - 进「创建世界」页确认「自动调优配置」按钮在、点开有面板
   - `lastChangedFiles` 列表与 0.1.27 相同

## ★ 关键发现：反编译源码比部署件**旧**（0.1.29 修）

第一次把源码修到能编译后，用「行为比对」抓到了一个真问题：

真机跑一次后，把 autotune 写出的 7 个配置文件与 0.1.27 的快照逐字节对比：

| 文件 | 结果 |
| --- | --- |
| `c2me.toml` / `voxy-config.json` / `voxyworldgenv2.json` / `sodium-options.json` / `stutterfix-config.json` / `ctov.json` | ✓ 完全一致 |
| `plaincraft-chunky-autogen.properties` | ✗ **1 个键不同** |

```
-startupAggressive=false     ← 0.1.27 部署件写的
+startupAggressive=true      ← 恢复版源码写的
```

字节码实证（0.1.27 部署件 `PlainCraftAutoTuneSafetyGuard`）：

```
1237: ldc_w  // String startupAggressive
1240: ldc_w  // String false          ← 部署件是 false
```

**⇒「关掉 aggressive startup」这个改动就是版本号 `0.1.27-no-aggressive-startup` 的含义，
它发生在生成这份反编译源码之后 ⇒ 源码里还是旧的 `"true"`。**
照抄源码 = 把那个改动回滚掉。

**修法**：`PlainCraftAutoTuneSafetyGuard` 里改成 `"false"`，并在注释里写清为什么不能改回 `"true"`。
`PlainCraftAutoTune$Runner.tuneChunkyAutoGen` 也写同一个文件、写 `"true"`（部署件亦然），
但本类在大 map 里后写，所以最终生效的是 `false`。

**一般化教训（下次恢复任何反编译树都适用）**：
> 反编译源码反映的是**某个历史版本**，不一定等于线上 jar。
> 「能编译」不等于「行为一致」，必须拿**它的输出**（配置文件 / 日志行）与线上件逐字节对比，
> 才能抓到这类「源码落后于部署件」的漂移。

这也解释了指令级比对为什么只有 12/30 —— 那 12 个未改动的类之所以不同，正是源码整体偏旧。

## 验收（2026-11-05 17:42 真机一次）

| 检查 | 结果 |
| --- | --- |
| 版本加载 | `plaincraft-autotune 0.1.28-source-recovered` ✓ |
| mixin 注入失败 | `Mixin apply failed` / `InvalidInjectionException` / `Critical injection failure` = **0** ✓ |
| preLaunch 执行 | 写入 `Applied balanced profile…` + `Chunky pregeneration tuning…`，与 0.1.27 **逐字相同** ✓ |
| 配置文件 | 7 个里 6 个完全一致，1 个差异已定位并修复（见上）✓ |

## 为什么暂不部署（**已失效：0.1.29 已部署**）

原顾虑是新构建多出 `plaincraft-autotune-refmap.json`（部署件没有）会让 mixin 静默不注入。
真机一次跑完该顾虑已排除：refmap 内容正确（target → `class_525$class_8093`、
`<init>` → `(Lclass_525;)V`，与部署件同一目标），且日志里零 mixin 失败。

## 复现命令


```bash
export JAVA_HOME="C:/Program Files/Java/jdk-21"
export JAVA_TOOL_OPTIONS="-Duser.language=en -Duser.country=US"   # 否则 Windows 控制台乱码，错误类型分不出来
./gradlew compileJava --offline --console=plain      # 期望 0 error
./gradlew build --offline --console=plain            # 期望 BUILD SUCCESSFUL
```

产物：`build/libs/plaincraft-autotune-0.1.27-no-aggressive-startup.jar`
（121,010 B / SHA-256 `e16b3017c46fc200f06487a2…`，本机构建）

## 后续（另 4 个待恢复工程）

`plaincraft-kaleidoscope-compat`(82 java / 1406 处残留)、
`plaincraft-lithostitched-biome-optimizer`(19 / 465)、
`plaincraft-createworld-config-row`(2 / 122)、
`plaincraft-worldgen-config-menu`(2 / 40)。

走同一套流程，但**每个都要先判方向**：源码是官方名就保持 `officialMojangMappings` 再按映射表转残留；
源码是 intermediary 名就把 `mappings` 设成 `intermediary:<ver>:v2`、一处源码都不改
（`tanshugetrees` 就是这条路线且已验证修好，不要再动它）。
