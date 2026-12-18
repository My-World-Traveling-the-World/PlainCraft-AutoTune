# 已知问题与维护说明

## 1. `fabric.mod.json` 遗漏 `roadweaver_api` 依赖声明

- `build.gradle` 中声明了 `compileOnly` 依赖 `roadweaver-api-contract-named.jar`，注释意图为「不装道路也要能跑」。
- 然而 `PlainCraftAutoTuneSafetyGuard.reloadStreamingSettings()` 直接静态调用了 `ChunkyRuntimeApi.reloadSettings()`，未做 `FabricLoader.getInstance().isModLoaded("roadweaver_api")` 判断或 `NoClassDefFoundError` 捕获。
- **影响**：若运行环境未安装提供 `net.shiroha233.roadweaver.api.incoming.ChunkyRuntimeApi` 的模组，`preLaunch` 阶段将直接抛出 `NoClassDefFoundError` 中断启动。维护时需补充 `depends` 声明或在调用处加存在性保护。

## 2. Mod Menu 三个开关的 `setSaveConsumer` 误写同一变量

- 在 `PlainCraftAutoTuneModMenu.java` 第 135–145 行中，以下三个开关的 `setSaveConsumer` 均错误写入了 `blArray[0]`（即「启用自动调优」总开关）：
  1. 「写入备份」（应写入 `blArray2[0]`）
  2. 「保留 CTOV 大型村庄」（应写入 `blArray3[0]`）
  3. 「启用高级参数覆盖」（应写入 `blArray4[0]`）
- **临时绕过方案**：在修复该反编译遗留问题前，请勿仅靠 UI 切换上述三项，建议直接编辑 `config/plaincraft-autotune.json` 中的 `writeBackups`、`keepCtovLargeVillages` 与 `advancedOverridesEnabled`。

## 3. 构建脚本与热更新脚本中的硬编码路径

- `build.gradle` 使用 `modCompileOnly files(...)` 硬编码指向本地实例目录下的 `cloth-config-15.0.140-fabric.jar` 与 `[模组菜单] modmenu-11.0.4.jar`。在其他机器构建前需改用可配置的 Gradle 属性（如 `-PinstanceModsDir`）或确保对应路径存在。
- `update-mod.ps1` 为历史单类补丁脚本，内部硬编码了本地 JDK、实例 mods 与 loom-cache jar 路径，正式产物请使用 `./gradlew.bat build`。

## 4. `ChunkyAutoGenModeMixin` 锁定范围

- `ChunkyAutoGenModeMixin` 混入 `PlainCraftAutoTuneModMenu$ChunkyAutoGenMode`，将「自动 Chunky 模式」选项强制收敛为仅保留 `"auto"`（「自动」），以防止界面档位与 `PlainCraftAutoTuneSafetyGuard` 的硬件动态规划冲突。
