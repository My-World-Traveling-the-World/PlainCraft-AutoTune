# 已知问题与维护说明

## 0.1.34-local 硬件兼容与自动降级

JDK 21 离线全量构建通过，57 项测试通过，跳过 0 项。其中 25 项覆盖核显、软件渲染、双显卡、显存与内存门槛、手动偏好及恢复条件。菜单与两阶段启动回归另核对了 C2ME 手动设备开关、Voxy 服务线程默认 8 和共享钠线程，以及 Iris 光影包原文。

Windows 的 `Win32_VideoController.AdapterRAM` 为 32 位，在测试机上只报 4095 MiB。同一 PnP 设备的 `HardwareInformation.qwMemorySize` 返回 RTX 4060 显存 8188 MiB。探测优先用后者，并排除已停用设备和虚拟显示适配器。

使用临时配置、Fabric Loader 0.20.1 的 `Knot.init`、Sodium 0.8.13、Voxy 0.2.15-beta 与 Iris 1.8.14-beta.1 验证了窗口、Voxy 及 Iris 混入。模拟 RTX 4060、UHD 630、RTX 4060 三次渲染器回调，确认低端时跳过 Voxy 实例工厂注册，Iris 光影可临时关闭、恢复，并尊重原有手动关闭。实际窗口显示、进世界后的渲染与帧率仍需实机验证。

## 0.1.33-local Voxy 线程

两个启动入口共用 `configureVoxyThreads`。Voxy 的「使用钠的线程」与 `dont_use_sodium_builder_threads` 互为反值，启动写入 `false`。Voxy 的 `service_threads` 默认 8，Chunky 的运行期调度预算另行计算。

## 0.1.32-local 配置保存与启动回归

2026 年 12 月 29 日完成离线验证。两个 `preLaunch` 入口分别读取 `enabled`，安全护栏还会读取 Chunky 的 `performanceSafetyGuardEnabled`。`chunkyPregenerationMode=off` 时沿用常规 C2ME/OpenCL 参数，跳过 Chunky 文件、系统属性和重载。ZGC 沿用独立配置并受总开关控制。

菜单比较开屏和保存时的字段，把差异合入最新 JSON。此前只切换备份开关也会把 Chunky 开局工作数、常规工作数、延迟从 `4 / 46 / 90` 改成停用的高级值 `16 / 16 / 60`。现在这个场景逐字节保留 Chunky 文件。Voxy、Sodium、StutterFix、Better Chunk Loading、C2ME 的手动值贯穿保存、重读与两阶段启动。保留 CTOV 大型村庄时，仅为缺失或非正权重补 `1`。

下游配置写入共用临时文件替换与 `writeBackups` 策略。同一秒内两次写入保留独立备份。若 AutoTune JSON 损坏，启动和菜单均中止写入并保留原文。

JDK 21、Gradle 8.8 执行 `build --rerun-tasks --offline --max-workers=2 --console=plain`，18 项测试通过，跳过 0 项。测试使用临时配置目录、模拟 Fabric Loader 和硬件数据，直接调用菜单存取方法以及两阶段调优逻辑。另用既有模拟控件复核四个开关的 16 种组合、两种已有区块补齐值和三种 API 加载情形，重载次数依次为 `0 / 0 / 1`。客户端界面与实际启动待验证。

## 1. B03 配置保存与启动调优

2026 年 12 月 18 日修复。总开关、备份、CTOV 大型村庄和高级覆盖共用同一套读写逻辑，每个控件绑定自己的值。CTOV 项随目标模组显示。Chunky 的 `forceLoadExistingChunks` 一旦存在，菜单镜像和启动调优都保留该值。

离线使用模拟控件调用配置菜单源码和真实文件读写，四个开关的 16 种组合均保存并重读成功。将镜像值、Voxy 重建模式设为与 Chunky 相反，分别跑过开与关两次启动调优。客户端界面的点击验证待实机。

## 2. B04 可选的热重载

`roadweaver_api` 列为建议依赖。离线用模拟加载器核对编译后的热重载方法，缺前置、仅有前置、同时注册 Chunky 提供方时的重载次数依次为 0、0、1。文件在通知前已写入。

## 3. B15 构建输入

JDK 21 离线构建通过，模组目录参数见[构建说明](../../README.md#构建说明)。历史单类热补丁脚本 `update-mod.ps1` 仍依赖原开发环境，正式打包走 Gradle。

## 4. `ChunkyAutoGenModeMixin` 锁定范围

- `ChunkyAutoGenModeMixin` 混入 `PlainCraftAutoTuneModMenu$ChunkyAutoGenMode`，将「自动 Chunky 模式」选项强制收敛为仅保留 `"auto"`（「自动」），以防止界面档位与 `PlainCraftAutoTuneSafetyGuard` 的硬件动态规划冲突。
