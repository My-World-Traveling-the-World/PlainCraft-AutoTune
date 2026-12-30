# 配置与界面指南

## 1. 自有配置文件

### `config/plaincraft-autotune.json`

控制 AutoTune 总开关、整机档位、备份策略与高级覆盖项：

| 键名 | 默认值 | 说明 |
| --- | --- | --- |
| `enabled` | `true` | 关闭后两个 `preLaunch` 入口都跳过调优、ZGC 初始化与写盘 |
| `mode` | `auto` | 整机硬件档位：`auto` / `legacy` / `low` / `balanced` / `high` / `extreme` |
| `writeBackups` | `true` | 菜单、基准调优和安全护栏在改写已有配置前保存原文到 `config/codex-backups/`。自动诊断信息单独更新 |
| `keepCtovLargeVillages` | `true` | 启用 CTOV 大型村庄并保留已有正权重，权重缺失或小于等于 0 时补为 1。由世界生成菜单控制大型村庄开关时请关闭此项 |
| `advancedOverridesEnabled` | `false` | 为 `true` 时允许下方手动高级参数覆盖自动计算值 |
| `chunkyPregenerationMode` | `auto` | `auto` / `off` / `safe` / `fast` / `max`。`off` 沿用常规 C2ME/OpenCL 配置，跳过 Chunky 配置、并发系统属性和热重载 |
| `chunkyAutoGenMode` | `auto` | 自动 Chunky 模式（界面中已通过 `ChunkyAutoGenModeMixin` 锁定为「自动」） |
| `chunkyAutoGenRadiusChunks` | `64` | 同步给 `plaincraft-chunky-autogen` 的常规/开局半径（区块） |
| `chunkyAutoGenIntervalMinutes` | `30` | 自动巡检间隔（分钟） |
| `chunkyAutoGenMovementThresholdChunks` | `32` | 移动阈值（区块） |
| `advancedOverrides.sodiumRenderAhead` | `5` | 同步给 `sodium-options.json` 的 `advanced.cpu_render_ahead_limit` |

菜单比较开屏和保存时的控件值，只把改过的字段合入当前文件。总开关和 Chunky 专项调优开启时，修改自动半径会同步常规和开局半径。修改开局工作数、常规工作数或延迟时，只有启用高级覆盖才会同步对应字段。`forceLoadExistingChunks` 以 Chunky 已有值为准。

高级参数优先读取 `advancedOverrides`，同名旧版根字段用作回退。关闭高级覆盖后，启动时采用自动策略，保留已保存的手动值。渲染、模拟和动态视距三个控件沿用整合包固定值 `6`。

| 高级配置字段 | 写入目标 |
| --- | --- |
| `c2meParallelism`、`noTickConcurrentLoads` | `c2me.toml` 的 `globalExecutorParallelism`、`maxConcurrentChunkLoads` |
| `chunkyC2meParallelism`、`chunkyOpenclTasksPerDevice` | Chunky 的 `performanceC2meParallelism`、`performanceOpenclMaxTasks`。运行期 C2ME 并发限制还取决于 Chunky 自身的 `performanceC2meParallelismMode` |
| `voxyServiceThreads`、`voxyMaxQueueSize`、`voxyMaxActiveTasks` | `voxy-config.json` 的 `service_threads` 和 `voxyworldgenv2.json` 的队列与活跃任务上限 |
| `sodiumChunkBuilderThreads` | `sodium-options.json` 的 `performance.chunk_builder_threads` |
| `stutterWorkerCount`、`stutterThreadPriority` | `stutterfix-config.json` 的 `main_worker_executor_count` 和 `render_thread_priority` |
| `predictionLoadingSpeed`、`predictionArea`、`smartChunkLoadingSpeed` | `betterchunkloading.json` 的预测速度、区域和智能加载速度 |

### `config/plaincraft-zgc-memory.properties`

控制 `ZgcMemoryGovernor` 动态调整 ZGC `SoftMaxHeapSize`：

| 键名 | 默认值 | 范围 | 说明 |
| --- | --- | --- | --- |
| `enabled` | `true` | `true` / `false` | 是否启用 ZGC 动态软上限（需物理内存 `>= 16 GiB` 且 JVM 启用 `UseZGC`） |
| `normalSoftMaxPercent` | `0` | `0..100` | 手动覆盖常规阶段软上限百分比（`0` 表示自动计算） |
| `chunkySoftMaxPercent` | `0` | `0..100` | 手动覆盖预生成阶段软上限百分比（`0` 表示自动计算） |
| `normalSoftMaxMiB` | `0` | `>= 0` | 手动覆盖常规阶段软上限（MiB，优先级高于百分比） |
| `chunkySoftMaxMiB` | `0` | `>= 0` | 手动覆盖预生成阶段软上限（MiB，优先级高于百分比） |
| `restoreDelaySeconds` | `60` | `0..600` | Chunky 退出后恢复常规软上限前的冷却延迟（秒） |

> 自动目标依据物理内存分档：`<20 GiB`、`20–27 GiB`、`28–39 GiB`、`>=40 GiB`，并在 `plaincraft.zgc.*` 系统属性中发布运行状态。

---

## 2. 受管下游配置文件

在 `preLaunch` 阶段，`PlainCraftAutoTune` 与 `PlainCraftAutoTuneSafetyGuard` 会按需更新以下文件：

| 目标文件 | 主要写入项 |
| --- | --- |
| `config/c2me.toml` | `globalExecutorParallelism`、`maxConcurrentChunkLoads`、`maxConcurrentTasksPerDevice`、`useSmallerBatches`、`lowPriorityQueues`、`doExplicitFlushes`、`enableNvidiaFastCompilation`、`chunkDataCacheSoftLimit`、`chunkDataCacheLimit` |
| `config/plaincraft-chunky-autogen.properties` | `profile`、`openclBaseBiomeMode=hybrid-v1`、`startupAggressive=false`、`pattern=region`、开局/稳态/传送/硬上限工作数、自适应参数、Voxy 背压与动态线程参数、硬件评分诊断字段 |
| `config/voxy-config.json` | `service_threads`、`dont_use_sodium_builder_threads=true` |
| `config/voxyworldgenv2.json` | `maxQueueSize`、`maxActiveTasks` |
| `config/sodium-options.json` | `cpu_render_ahead_limit`（以及 `chunk_builder_threads`） |
| `config/plaincraft-streams-prewarm.properties` | 仅安装包含旧采样内核的 Streams 且已有预热文件时写入 `gpuTerrainSampling=false` |
| `config/zfastnoise.mixin.properties` | 检测到 `zfastnoise` 模组时写入 `mixin.perf.biome=false`、`mixin.perf.noise=false` |
| `options.txt` / `dynamicrenderdistance.json` / `betterchunkloading` / `stutterfix` / `xaero` / `structureessentials` / `ctov.json` | 视已安装模组按整机档位协同调优 |

---

## 3. 配置界面入口

- **Mod Menu**：Mod Menu → **PlainCraft AutoTune**。
- **创建世界界面**：在「游戏」标签页底部注入 **「自动调优配置」** 按钮（若同时安装 `plaincraft-worldgen-config-menu`，会被自动整理为「自动调优」横排按钮之一）。
