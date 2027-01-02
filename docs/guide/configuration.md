# 配置与界面指南

## 1. 自有配置文件

### `config/plaincraft-autotune.json`

控制 AutoTune 总开关、整机档位、备份策略与高级覆盖项：

| 键名 | 默认值 | 说明 |
| --- | --- | --- |
| `enabled` | `true` | 关闭后两个 `preLaunch` 入口都跳过调优、ZGC 初始化与写盘 |
| `dynamicFrameBudget` | `true` | 动态帧率保护，控制跑图后台负载和 Voxy 渲染细分。切换后重启游戏生效。 |
| `mode` | `auto` | 整机硬件档位：`auto` / `legacy` / `low` / `balanced` / `high` / `extreme` |
| `computePreference` | `auto` | 世界生成加速。`auto` 自动选择，`gpu` GPU 优先，`cpu` CPU 优先 |
| `graphicsCompatibility` | `auto` | 图形兼容模式。`auto` 自动降级，`full` 完整效果，`reduced` 简化效果 |
| `writeBackups` | `true` | 菜单、基准调优和安全护栏在改写已有配置前保存原文到 `config/codex-backups/`。自动诊断信息单独更新 |
| `keepCtovLargeVillages` | `true` | 启用 CTOV 大型村庄并保留已有正权重，权重缺失或小于等于 0 时补为 1。由世界生成菜单控制大型村庄开关时请关闭此项 |
| `advancedOverridesEnabled` | `false` | 为 `true` 时允许下方手动高级参数覆盖自动计算值 |
| `chunkyPregenerationMode` | `auto` | `auto` / `off` / `safe` / `fast` / `max`。`off` 沿用常规 C2ME/OpenCL 配置，跳过 Chunky 配置、并发系统属性和热重载 |
| `chunkyAutoGenMode` | `auto` | 自动 Chunky 模式（界面中已通过 `ChunkyAutoGenModeMixin` 锁定为「自动」） |
| `chunkyAutoGenRadiusChunks` | `64` | 同步给 `plaincraft-chunky-autogen` 的常规/开局半径（区块） |
| `chunkyAutoGenIntervalMinutes` | `30` | 自动巡检间隔（分钟） |
| `chunkyAutoGenMovementThresholdChunks` | `32` | 移动阈值（区块） |
| `advancedOverrides.sodiumRenderAhead` | `5` | 同步给 `sodium-options.json` 的 `advanced.cpu_render_ahead_limit` |

### 世界生成加速与图形兼容模式

两个选项在重启游戏后生效。开启自动调优时，旧配置缺少这些字段会采用 `auto`。

- 「自动选择」优先尝试可用独显。无物理 GPU、只有核显或低端显卡、已知显存不超过 3072 MiB，或内存紧张时使用 CPU。内存紧张的条件为 JVM 最大堆低于 6144 MiB、总内存低于 8192 MiB 或启动时可用内存低于 1536 MiB，满足任一已知条件即可。
- 「GPU 优先」允许尝试核显或低显存设备。缺少物理显卡、设备能力不足、驱动或内核编译失败时回退 CPU。C2ME 的设备选择器和道路会各自检查实际设备及内核。
- 「CPU 优先」让 C2ME 与道路走 CPU 生成路径，保留 C2ME 的多线程执行器。`-Dplaincraft.autotune.openclAllowed=false` 可在启动参数里禁用这两条 GPU 路径。
- 「自动降级」依据显卡、内存与实际 OpenGL 渲染设备控制 Voxy、Iris 光影和菜单特效。处理器可用线程数不超过 4、手选 `legacy` 或 `low` 档位也会简化画面。双显卡电脑可由独显执行计算、由核显渲染简化界面。
- 「简化效果」暂停当前会话的 Voxy 和 Iris 光影，减少菜单特效。「完整效果」在能力满足时沿用原有开关。整合包的 Photon 使用 GLSL 4.30，Voxy 还需计算着色器与间接绘制计数支持。更换硬件后可切回「自动降级」重新检测。

`config/plaincraft-autotune.json` 的 `lastDetectedHardware.availableMemoryMb` 记录启动时的可用内存，`lastCompatibility` 记录计算策略、原因及窗口建立前的图形预判。游戏日志中的 `[PlainCraft AutoTune] Renderer=` 记录窗口实际使用的显卡与最终降级结果。GPU 加速是否成功以对应模组进世界时的设备和内核日志为准。

### 跑图时的短时卡顿

开启动态帧率保护后，250 毫秒内出现两帧耗时超过目标帧时长的 1.5 倍，后台任务就会短暂让出 CPU，持续 500 毫秒。目标 60 FPS 时对应每帧超过 25 毫秒。持续掉帧由原有的负载采样接管。手动 Chunky 和开局预热优先使用可用算力，堆压力单独控制。

### Voxy 跑图细节

Voxy 细分值越小，远景越细。AutoTune 仅在配置缺少 `sub_division_size` 时填入 `72`。玩家修改滑块后立即按新值计算，重新进游戏也沿用该值。Voxy 0.2.15 的第 43 档对应整合包默认值 `72`。动态调整只作用于绘制，菜单持续显示玩家选定的基准。

普通移动和高速巡航共用每秒一次的帧率采样。开始巡航或切换维度时先回到基准。目标帧率取游戏上限和 60 FPS 中较低的一项。以下以目标 60 FPS、基准 72 举例。

| 情况 | 调整方式 |
| --- | --- |
| 单次掉帧 | 先收紧后台工作，保留远景精度 |
| 移动时连续两次低于目标的 85% | 36 至 50 FPS 时每秒加 4，常规调整至 80 |
| 持续低于目标的 60% | 低于 36 FPS 时每秒加 8，最多到 132。其他基准值的上限为基准加 60，最高 256 |
| 帧率恢复 | 内存压力较低时先按每秒 8 恢复，接近基准后每秒 4。移动中达到目标的 95% 可恢复至基准 |
| 站稳两秒 | 达到目标的 75% 且内存压力较低时可逐步回到基准。达到 95% 且无内存压力时可额外细化 8，默认到 64，最低 28。再次移动时结束额外细化 |

配套 HyperSpeed 的配置版本 22 默认跟随该策略。手动启用独立巡航细分或锁定单层 LOD 时，飞行画质由对应的巡航预设决定。

### 菜单保存与高级覆盖

菜单比较开屏和保存时的控件值，只把改过的字段合入当前文件。总开关和 Chunky 专项调优开启时，修改自动半径会同步常规和开局半径。修改开局工作数、常规工作数或延迟时，只有启用高级覆盖才会同步对应字段。`forceLoadExistingChunks` 以 Chunky 已有值为准。

高级参数优先读取 `advancedOverrides`，同名旧版根字段用作回退。关闭高级覆盖后，启动时采用自动策略，保留已保存的手动值。渲染、模拟和动态视距三个控件沿用整合包固定值 `6`。

| 高级配置字段 | 写入目标 |
| --- | --- |
| `c2meParallelism`、`noTickConcurrentLoads` | `c2me.toml` 的 `globalExecutorParallelism`、`maxConcurrentChunkLoads` |
| `openclAllowGpuDevices` | 高级覆盖开启且设为 `false` 时，单独禁止 C2ME 使用 OpenCL。C2ME 自身的 `openclAccel.enabled` 与 `allowGPUDevices` 手动禁用值优先 |
| `chunkyC2meParallelism`、`chunkyOpenclTasksPerDevice` | Chunky 的 `performanceC2meParallelism`、`performanceOpenclMaxTasks`。运行期 C2ME 并发限制还取决于 Chunky 自身的 `performanceC2meParallelismMode` |
| `voxyServiceThreads` | `voxy-config.json` 的 `service_threads`，默认 8 |
| `sodiumChunkBuilderThreads` | `sodium-options.json` 的 `performance.chunk_builder_threads` |
| `stutterWorkerCount`、`stutterThreadPriority` | `stutterfix-config.json` 的 `main_worker_executor_count` 和 `render_thread_priority` |
| `predictionLoadingSpeed`、`predictionArea`、`smartChunkLoadingSpeed` | `betterchunkloading.json` 的预测速度、区域和智能加载速度 |

### 0.1.37 旧版配置

AutoTune 已移除对 `voxyworldgenv2.json`、`threadtweak.json` 和 `smoothboot.json` 的读写。升级后已有文件可由对应模组继续使用。旧存档或配置中的 VoxyWorldGenV2 生成半径、队列上限和活跃任务上限已退出调优菜单，旧覆盖值由 AutoTune 忽略。Voxy 本体的服务线程、Sodium 共享开关和 Chunky 运行期调度各自生效。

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
| `config/voxy-config.json` | `service_threads` 默认 8，手动覆盖优先。`dont_use_sodium_builder_threads=false` 对应「使用钠的线程」开启。`sub_division_size` 缺省时写入 72。 |
| `config/sodium-options.json` | `cpu_render_ahead_limit`（以及 `chunk_builder_threads`） |
| `config/particle_core_config.toml` | 按视距调整已有的 `maxParticlesPerSheet`。当 `particle_core` 与 `dsurround`、`worldalive`、`eg_particle_interactions` 中任意一个同时启用时，启动阶段写入 `asynchronousTicking = false`。首次安装或重置配置时也补齐此项。 |
| `config/plaincraft-streams-prewarm.properties` | 仅安装包含旧采样内核的 Streams 且已有预热文件时写入 `gpuTerrainSampling=false` |
| `config/zfastnoise.mixin.properties` | 检测到 `zfastnoise` 模组时写入 `mixin.perf.biome=false`、`mixin.perf.noise=false` |
| `options.txt` / `dynamicrenderdistance.json` / `betterchunkloading` / `stutterfix` / `xaero` / `structureessentials` / `ctov.json` | 视已安装模组按整机档位协同调优 |

---

当上述冲突组合存在时，启动后可检查 `asynchronousTicking`。移除冲突组合后，此项由玩家决定。关闭 AutoTune 总开关时可手动将该项设为 `false` 后重新启动游戏。

## 3. 配置界面入口

- **Mod Menu**：Mod Menu → **PlainCraft AutoTune**。
- **创建世界界面**：在「游戏」标签页底部注入 **「自动调优配置」** 按钮（若同时安装 `plaincraft-worldgen-config-menu`，会被自动整理为「自动调优」横排按钮之一）。
