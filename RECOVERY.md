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
