<div align="center">

# ⚙️ 云游四海 · 硬件自适应启动调优

### PlainCraft AutoTune

在 Fabric `preLaunch` 阶段自动检测 CPU、GPU 与内存，统一调优 C2ME、Chunky、Voxy、Sodium 与 ZGC 软堆上限的自适应启动控制器。

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=flat-square)
![Fabric Loader](https://img.shields.io/badge/Fabric_Loader-%3E%3D0.19.3-DBD0B4?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square)
![Mod ID](https://img.shields.io/badge/Mod_ID-plaincraft--autotune-4A90E2?style=flat-square)
![Version](https://img.shields.io/badge/Version-0.1.31--honest--version-7B68EE?style=flat-square)
![Environment](https://img.shields.io/badge/Environment-Client_%26_Server-2EA44F?style=flat-square)
![License](https://img.shields.io/badge/License-%E6%9C%AA%E5%A3%B0%E6%98%8E-lightgrey?style=flat-square)
[![GitHub Stars](https://img.shields.io/github/stars/My-World-Traveling-the-World/PlainCraft-AutoTune?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-AutoTune/stargazers)
[![GitHub Issues](https://img.shields.io/github/issues/My-World-Traveling-the-World/PlainCraft-AutoTune?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-AutoTune/issues)

[文档中心](docs/README.md) · [配置与界面指南](docs/guide/configuration.md) · [系统集成总览](docs/integration/overview.md) · [已知问题与维护](docs/maintenance/known-issues.md) · [源码恢复记录](RECOVERY.md)

</div>

---

## 核心功能与状态

### ✅ 已实现

- **硬件探测与分档调优（`preLaunch`）**：在所有常规模组初始化前探测 CPU 核心/线程、物理内存、JVM 最大堆以及显卡型号/显存（区分核显与独显），自动选择 `legacy` / `low` / `balanced` / `high` / `extreme` 档位并写入各上游模组配置。
- **按世界高度缩放 C2ME 缓存与硬件上限保护**：`PlainCraftAutoTuneSafetyGuard` 结合 `performanceWorldHeight`（默认 `2176`）计算 `chunkDataCacheSoftLimit` / `chunkDataCacheLimit`，并通过 `GenerationHardwareCaps` 对核显、无显存信息或低显存 GPU 施加 C2ME/OpenCL/Chunky 并发上限保护。
- **安全护栏与已知崩溃规避**：
  - 强制关闭 `plaincraft-streams-prewarm.properties` 的 `gpuTerrainSampling=false`，确保 Streams 统一走 CPU 采样。
  - 若检测到 `zfastnoise`，自动关闭 `mixin.perf.biome` 与 `mixin.perf.noise`。
  - 保持 `voxy-config.json` 中 `dont_use_sodium_builder_threads=true`，避免 Voxy 独立工作线程被 Sodium 线程数相减压到 `1`。
  - 固定 `startupAggressive=false`（`plaincraft-chunky-autogen.properties`）并设置 OpenCL `lowPriorityQueues=true`。
- **分阶段 ZGC 动态控堆（`ZgcMemoryGovernor`）**：在物理内存 `>= 16 GiB` 且 JVM 启用 `-XX:+UseZGC` 时，通过 `HotSpotDiagnosticMXBean` 动态调整 `SoftMaxHeapSize`（常规探索期 / Chunky 预生成期 / 冷却恢复期）。
- **Mod Menu 与创建世界界面入口**：通过 Mod Menu 提供 Cloth Config 配置界面，并在创建世界「游戏」标签页注入「自动调优配置」按钮（`CreateWorldGameTabMixin`）。

### 🧪 实验性

- **ZGC 阶段化软堆切换**：依赖外部或集成调用 `ZgcMemoryGovernor.enterChunkyPhase()` / `exitChunkyPhase()` 触发预生成期与冷却恢复期切换；当前版本自身仅在 `preLaunch` 初始化并应用 `normal` 档软上限。

### ⚠️ 已知限制

- **`fabric.mod.json` 遗漏 `roadweaver_api` 声明**：代码在 `PlainCraftAutoTuneSafetyGuard.reloadStreamingSettings()` 中直接调用 `ChunkyRuntimeApi.reloadSettings()`，但 `fabric.mod.json` 未将 `roadweaver_api` 列入 `depends`，未安装 `roadweaver_api` 时可能在 `preLaunch` 触发 `NoClassDefFoundError`。
- **Mod Menu 部分布尔开关保存错位**：反编译恢复后的 `PlainCraftAutoTuneModMenu` 中有三个开关的 `setSaveConsumer` 误写入 `enabled` 槽位，详见 [已知问题与维护](docs/maintenance/known-issues.md)。
- **构建脚本硬编码本地路径**：`build.gradle` 写死了本地实例目录下的 `cloth-config` 与 `modmenu` jar 路径。

---

## 环境与依赖

| 项目 | 要求 / 说明 |
| --- | --- |
| 运行端 | **客户端 & 服务端通用**（`environment: *`）；UI Mixin 仅在 `client` 侧生效 |
| Minecraft / Loader | Minecraft `1.21.1` / Fabric Loader `>=0.19.3` / Java `21` |
| 声明依赖（`depends`） | `fabricloader >=0.19.3`、`java >=21`（注：实际运行期另依赖 `roadweaver_api`） |
| 建议配合（`suggests`） | `modmenu`、`cloth-config` |

---

## 命令与快捷键

- 本模组**不注册游戏内命令或独立快捷键**。
- 可通过 **Mod Menu → PlainCraft AutoTune** 或 **单人游戏 → 创建新世界 → 游戏标签页 →「自动调优配置」** 打开配置面板。

完整配置说明请阅读 [配置与界面指南](docs/guide/configuration.md)。

---

## 构建说明

1. 先在同级目录 `../plaincraft-worldgen-api` 执行 `:api:contractJar` 生成 `api/build/contract/roadweaver-api-contract-named.jar`（或通过 `-PworldgenApiProjectDir=<路径>` 指定）。
2. 确保 `build.gradle` 引用的 `cloth-config-15.0.140-fabric.jar` 与 `modmenu-11.0.4.jar` 路径在本地可用。
3. 执行离线构建：

```powershell
.\gradlew.bat build --offline --console=plain
```

---

## 许可证

遵循 `src/main/resources/fabric.mod.json` 声明：**`未声明`**。
---

## 🧩 云游四海生态

本项目属于 **[云游四海（PlainCraft）](https://github.com/My-World-Traveling-the-World)** Minecraft 1.21.1 Fabric 开源模组生态：

- 🌏 **[云游四海组织主页](https://github.com/My-World-Traveling-the-World)** — 全生态 44 个公开模组/组件索引与世界生成架构总览
- 🔌 **[PlainCraft-Worldgen-API](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-API)** — 公共世界生成与负载协同前置契约（`roadweaver_api`）
- 🌊 **[Streams-Reflowing](https://github.com/My-World-Traveling-the-World/Streams-Reflowing)** → 🏯 **[PlainCraft-Great-Wall](https://github.com/My-World-Traveling-the-World/PlainCraft-Great-Wall)** → 🛤️ **[Roadweaver-Remastered](https://github.com/My-World-Traveling-the-World/Roadweaver-Remastered)** — 主世界严格串行生成核心三部曲
