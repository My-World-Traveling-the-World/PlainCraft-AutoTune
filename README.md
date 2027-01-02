<div align="center">

# ⚙️ 云游四海 · 硬件自适应启动调优

### PlainCraft AutoTune

启动时探测处理器、显卡与可用内存，协调 C2ME 和道路的加速策略，并按实际渲染设备调整 Voxy、Iris 光影与菜单特效。

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=flat-square)
![Fabric Loader](https://img.shields.io/badge/Fabric_Loader-%3E%3D0.19.3-DBD0B4?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square)
![Mod ID](https://img.shields.io/badge/Mod_ID-plaincraft--autotune-4A90E2?style=flat-square)
![Version](https://img.shields.io/badge/Version-0.1.41--local-7B68EE?style=flat-square)
![Environment](https://img.shields.io/badge/Environment-Client_%26_Server-2EA44F?style=flat-square)
![License](https://img.shields.io/badge/License-%E6%9C%AA%E5%A3%B0%E6%98%8E-lightgrey?style=flat-square)
[![GitHub Stars](https://img.shields.io/github/stars/My-World-Traveling-the-World/PlainCraft-AutoTune?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-AutoTune/stargazers)
[![GitHub Issues](https://img.shields.io/github/issues/My-World-Traveling-the-World/PlainCraft-AutoTune?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-AutoTune/issues)

[文档中心](docs/README.md) · [配置与界面指南](docs/guide/configuration.md) · [系统集成总览](docs/integration/overview.md) · [已知问题与维护](docs/maintenance/known-issues.md) · [源码恢复记录](RECOVERY.md)

</div>

---

## 0.1.41 Voxy 动态细分

Voxy 细分默认使用 `72`，调整滑块后以玩家保存的值为准。启用「动态帧率保护」后，普通移动与 HyperSpeed 巡航共用一套策略。持续严重掉帧时，临时阈值最高为基准加 `60`，默认从 `72` 逐步升到 `132`。站稳两秒且帧率和内存都有余量时，远景可以细化到 `64`。菜单始终显示基准值。[配置与帧率阈值](docs/guide/configuration.md)

## 0.1.40 跑图与预生成

跑图时，每 250 毫秒检查短时掉帧，负载恢复后逐档放宽后台工作量。堆压力达到第 2 档后，内存采样间隔缩到 100 毫秒。Chunky 和 C2ME 可以根据最近一次 GC 后的实际堆占用调整预生成并发。

## 0.1.39 独立内存保护

单人世界开始加载时，AutoTune 按本次 JVM 最大堆、回收后占用和 GC 耗时评估内存压力。进入世界后，动态帧率保护额外观察整机 CPU、游戏进程和渲染帧率。手动预生成及开局预热优先使用可用算力，内存紧张时限制新任务。关闭动态帧率保护后，内存监测仍然工作。

## 0.1.37 配置清理

两个启动阶段均已移除 VoxyWorldGenV2、ThreadTweak 和 SmoothBoot 的配置写入。旧文件由各自模组管理。自动调优菜单保留 Voxy 服务线程和 Sodium 区块构建线程，默认启用「使用钠的线程」。[配置写入范围](docs/guide/configuration.md)

## 核心功能与状态

### ✅ 已实现

- **光影兼容**。启用光影时，Flywheel 1.0.4 的默认模式按优先级选择受支持的渲染后端。关闭光影后会重新选择。Iris 1.8.14 beta 1 读取方块映射时，按方块注册表修正水稻、稻穗和苍白之心的旧属性。
- **动态帧率保护**。进入世界后，每秒根据渲染帧率和游戏进程的 CPU 占用调整地图烘焙、远景缓存保存节奏。暂停或切到后台时降低并发，连续稳定 5 秒后逐档恢复。可在「自动调优」中切换，重启生效。
- **WorldEdit 大状态表按需构建**。安装 WorldEdit 7.3.8 时，合法状态数达到 1,024 的方块在首次切换属性时，由 WorldEdit 为用到的状态构建转换表。多线程首次访问共享结果。
- **世界生成加速**。菜单提供「自动选择」「GPU 优先」「CPU 优先」。C2ME 的 OpenCL 选择器在 Mixin 加载期读取策略，道路从 `preLaunch` 获取相同的计算偏好。CPU 回退保留 C2ME 多线程。
- **图形兼容模式**。高性能设备默认沿用玩家的 Voxy 与 Iris 配置。低端设备自动简化菜单特效，暂停本次启动的 Voxy 和光影。选择「完整效果」可在硬件支持时恢复显示。
- **硬件探测与分档调优**。探测 CPU 核心与可用线程、物理内存、可用内存、JVM 最大堆以及显卡型号和显存，自动选择 `legacy` / `low` / `balanced` / `high` / `extreme` 档位并写入各上游模组配置。
- **按世界高度缩放 C2ME 缓存与硬件上限保护**：`PlainCraftAutoTuneSafetyGuard` 结合 `performanceWorldHeight`（默认 `2176`）计算 `chunkDataCacheSoftLimit` / `chunkDataCacheLimit`，并通过 `GenerationHardwareCaps` 对核显、无显存信息或低显存 GPU 施加 C2ME/OpenCL/Chunky 并发上限保护。
- **安全护栏与已知崩溃规避**：
  - 仅检测到旧版 Streams 内置 OpenCL 采样内核时才将 `gpuTerrainSampling` 设为 `false`。新版河流自行管理 CPU 采样。
  - 若检测到 `zfastnoise`，自动关闭 `mixin.perf.biome` 与 `mixin.perf.noise`。
  - Voxy 默认使用 8 个服务线程，开启「使用钠的线程」。共享模式下，Voxy 会根据钠的构建线程数分配独立工作线程。
  - 固定 `startupAggressive=false`（`plaincraft-chunky-autogen.properties`）并设置 OpenCL `lowPriorityQueues=true`。
- **分阶段 ZGC 动态控堆（`ZgcMemoryGovernor`）**：在物理内存 `>= 16 GiB` 且 JVM 启用 `-XX:+UseZGC` 时，通过 `HotSpotDiagnosticMXBean` 动态调整 `SoftMaxHeapSize`（常规探索期 / Chunky 预生成期 / 冷却恢复期）。
- **Mod Menu 与创建世界界面入口**：通过 Mod Menu 提供 Cloth Config 配置界面，并在创建世界「游戏」标签页注入「自动调优配置」按钮（`CreateWorldGameTabMixin`）。

### 🧪 实验性

- **ZGC 阶段化软堆切换**：依赖外部或集成调用 `ZgcMemoryGovernor.enterChunkyPhase()` / `exitChunkyPhase()` 触发预生成期与冷却恢复期切换；当前版本自身仅在 `preLaunch` 初始化并应用 `normal` 档软上限。

### ⚙️ 配置保存与联动

世界生成加速与图形兼容模式分别保存，重启游戏后生效。仅修改计算偏好时，画质由图形兼容模式决定。自动降级通过运行时开关生效，原光影包、Voxy 启用状态与 C2ME 手动设备选项可随时复用。检测阈值和兼容插件接口见[配置指南](docs/guide/configuration.md)与[集成总览](docs/integration/overview.md)。

从 `0.1.32-local` 起，两个 `preLaunch` 入口共同遵守总开关。关闭后跳过硬件探测、ZGC 初始化及配置写入。将「C2ME/Chunky 预生成调优」设为「关闭」时沿用常规 C2ME/OpenCL 参数，跳过 Chunky 专项调优。

菜单把本次编辑的字段合入最新配置。只改备份开关时，Chunky 开局与常规工作数、延迟和 Xaero 配置均由原文件决定。开启高级覆盖后，Voxy、Sodium、StutterFix 等线程设置按手动值生效。保留 CTOV 大型村庄时，已有正权重继续使用。

已有区块补齐选项以 Chunky 自己的配置为准。启动时完成 Chunky 专项调优后，AutoTune 会通过可用的公共世界生成 API 通知已注册的 Chunky 重新读取文件。详见[维护记录](docs/maintenance/known-issues.md)。

---

## 环境与依赖

| 项目 | 要求 / 说明 |
| --- | --- |
| 运行端 | **客户端 & 服务端通用**（`environment: *`）；UI Mixin 仅在 `client` 侧生效 |
| Minecraft / Loader | Minecraft `1.21.1` / Fabric Loader `>=0.19.3` / Java `21` |
| 声明依赖（`depends`） | `fabricloader >=0.19.3`、`java >=21` |
| 建议配合（`suggests`） | `roadweaver_api`、`modmenu`、`cloth-config` |

---

## 命令与快捷键

- 本模组**不注册游戏内命令或独立快捷键**。
- 可通过 **Mod Menu → PlainCraft AutoTune** 或 **单人游戏 → 创建新世界 → 游戏标签页 →「自动调优配置」** 打开配置面板。

完整配置说明请阅读 [配置与界面指南](docs/guide/configuration.md)。

---

## 构建说明

1. 先在同级目录 `../plaincraft-worldgen-api` 执行 `:api:contractJar` 生成 `api/build/contract/roadweaver-api-contract-named.jar`（或通过 `-PworldgenApiProjectDir=<路径>` 指定）。
2. 将 Cloth Config 15.0.140、Mod Menu 11.0.4 和内嵌 Flywheel 1.0.4 的 Ponderer 1.7.1.5 放入 `libs/upstream`，或用 `-PinstanceModsDir=<目录>` 指向实例的模组目录。也可直接提供 `flywheel-fabric-1.21.1-1.0.4.jar`。这些依赖仅用于编译。
3. 执行离线构建：

```powershell
.\gradlew.bat build --rerun-tasks --offline --max-workers=2 --console=plain
```

### OptiCores 1.1.1 与 Sodium 0.8.13

使用已启动过的 1.21.1 Fabric 实例、JDK 21 和 Python 3，在本仓根目录执行 `python tools/opticores/build.py "<实例路径>"`。工具从本机读取 OptiCores、Sodium、Fabric API、加载器及映射后的游戏类，输出到 `build/opticores`。安装时用新包替换原来的 OptiCores。修正版沿用原模组的树叶剔除逻辑，适配 Sodium 的模型参数与无返回值回调。

---

## 许可证

遵循 `src/main/resources/fabric.mod.json` 声明：**`未声明`**。
---

## 🧩 云游四海生态

本项目属于 **[云游四海（PlainCraft）](https://github.com/My-World-Traveling-the-World)** Minecraft 1.21.1 Fabric 开源模组生态：

- 🌏 **[云游四海组织主页](https://github.com/My-World-Traveling-the-World)** — 全生态 44 个公开模组/组件索引与世界生成架构总览
- 🔌 **[PlainCraft-Worldgen-API](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-API)** — 公共世界生成与负载协同前置契约（`roadweaver_api`）
- 🌊 **[Streams-Reflowing](https://github.com/My-World-Traveling-the-World/Streams-Reflowing)** → 🏯 **[PlainCraft-Great-Wall](https://github.com/My-World-Traveling-the-World/PlainCraft-Great-Wall)** → 🛤️ **[Roadweaver-Remastered](https://github.com/My-World-Traveling-the-World/Roadweaver-Remastered)** — 主世界严格串行生成核心三部曲
