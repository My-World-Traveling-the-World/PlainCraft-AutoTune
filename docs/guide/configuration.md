# 配置与界面指南

## 1. 自有配置文件

### `config/plaincraft-autotune.json`

控制 AutoTune 总开关、整机档位、备份策略与高级覆盖项：

| 键名 | 默认值 | 说明 |
| --- | --- | --- |
| `enabled` | `true` | 关闭后在 `preLaunch` 跳过调优写盘 |
| `mode` | `auto` | 整机硬件档位：`auto` / `legacy` / `low` / `balanced` / `high` / `extreme` |
| `writeBackups` | `true` | 修改下游配置文件前在 `config/codex-backups/` 保存备份 |
| `keepCtovLargeVillages` | `true` | 保持 CTOV 大型村庄兼容，不直接粗暴关闭 |
| `advancedOverridesEnabled` | `false` | 为 `true` 时允许下方手动高级参数覆盖自动计算值 |
| `chunkyAutoGenMode` | `auto` | 自动 Chunky 模式（界面中已通过 `ChunkyAutoGenModeMixin` 锁定为「自动」） |
| `chunkyAutoGenRadiusChunks` | `64` | 同步给 `plaincraft-chunky-autogen` 的常规/开局半径（区块） |
| `chunkyAutoGenIntervalMinutes` | `30` | 自动巡检间隔（分钟） |
| `chunkyAutoGenMovementThresholdChunks` | `32` | 移动阈值（区块） |
| `sodiumRenderAhead` | `5` | 同步给 `sodium-options.json` 的 `cpu_render_ahead_limit` |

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
| `config/plaincraft-streams-prewarm.properties` | 若文件存在，写入 `gpuTerrainSampling=false` |
| `config/zfastnoise.mixin.properties` | 检测到 `zfastnoise` 模组时写入 `mixin.perf.biome=false`、`mixin.perf.noise=false` |
| `options.txt` / `dynamicrenderdistance.json` / `betterchunkloading` / `stutterfix` / `xaero` / `structureessentials` / `ctov.json` | 视已安装模组按整机档位协同调优 |

---

## 3. 配置界面入口

- **Mod Menu**：Mod Menu → **PlainCraft AutoTune**。
- **创建世界界面**：在「游戏」标签页底部注入 **「自动调优配置」** 按钮（若同时安装 `plaincraft-worldgen-config-menu`，会被自动整理为「自动调优」横排按钮之一）。
