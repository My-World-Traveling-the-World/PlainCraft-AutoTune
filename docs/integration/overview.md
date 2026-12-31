# 系统集成总览

`plaincraft-autotune` 提供 C2ME 可在 Mixin 加载期调用的硬件判断入口，`preLaunch` 复用本次启动的探测结果，并在客户端窗口创建后核对实际渲染设备。

## 启动期调优与契约调用流程

```mermaid
sequenceDiagram
    participant CL as OpenCL GPU Selector
    participant FL as Fabric Loader (preLaunch)
    participant AT as PlainCraftAutoTune
    participant SG as PlainCraftAutoTuneSafetyGuard
    participant ZGC as ZgcMemoryGovernor
    participant RW as roadweaver_api (ChunkyRuntimeApi)
    participant CFG as 下游 config/*

    opt 已安装 C2ME OpenCL 选择器
        CL->>AT: HardwareCompatibility.openclPolicy()
        AT-->>CL: auto / gpu / cpu / default
    end
    FL->>AT: onPreLaunch()
    opt enabled
        AT->>CFG: 发布计算偏好、写入基准配置
    end
    FL->>SG: onPreLaunch()
    opt enabled
        SG->>ZGC: initialize() 设置 normal SoftMaxHeapSize
        opt performanceSafetyGuardEnabled
            SG->>CFG: 应用高度缩放缓存、手动参数和安全值
            opt Chunky 已加载且专项调优开启
                SG->>CFG: 更新 Chunky 配置
                SG->>RW: API 可用时调用 ChunkyRuntimeApi.reloadSettings()
            end
        end
    end
```

---

## 跨模组联动说明

| 关联模组 | 交互机制 | 关键约定 |
| --- | --- | --- |
| **`roadweaver_api`** | 编译期绑定 `ChunkyRuntimeApi` | `PlainCraftAutoTuneSafetyGuard` 调 `ChunkyRuntimeApi.reloadSettings()` 通知 `chunky-autogen` 重载配置（注：`preLaunch` 早于 `main` 初始化，若尚未注册则由契约返回 `false`）。 |
| **`plaincraft-chunky-autogen`** | 双向配置同步 + `ChunkyRuntimeApi` | AutoTune 写入 `plaincraft-chunky-autogen.properties` 与系统属性 `chunky.maxWorkingCount`；`Chunky AutoGen` 的 Mod Menu 保存时会回写 `plaincraft-autotune.json`。 |
| **`plaincraft-worldgen-config-menu`** | 创建世界界面按钮整合 | `CreateWorldGameTabMixin` 添加的「自动调优配置」按钮会被 `worldgen-config-menu` 内的 `plaincraftcreateworldrow` 混入识别并重命名为「自动调优」排入同一行。 |
| **`StreamsReflowing`** | 兼容旧版采样保护 | 检测到旧版内置的 `StreamsExactHeightKernel.cl` 时写入 `gpuTerrainSampling=false`，新版河流使用 CPU 池。 |
| **`Voxy` / `Sodium`** | JSON 标量更新 | 两阶段启用共享模式 `dont_use_sodium_builder_threads=false`。Voxy 服务线程默认 8，钠区块构建线程单独配置。 |
| **`C2ME`** | `c2me.toml` 赋值更新 | 按硬件分档写入并行度、OpenCL 队列优先级与按世界高度缩放的块数据缓存限额。 |
| **`plaincraft_integrated_gpu_opencl_compat`** | Mixin 加载期读取 `local.plaincraftautotune.HardwareCompatibility.openclPolicy()` | `cpu` 停用 OpenCL，`gpu` 尝试 GPU，`auto` 筛选设备，`default` 代表 AutoTune 总开关已关闭。选择器和道路均可调用 `isLowEndGpu(String)` 判断枚举出的多个设备。 |
| **RoadWeaver** | `preLaunch` 发布系统属性 | `plaincraft.autotune.openclAllowed` 是统一开关。`plaincraft.autotune.computePreference` 发布本次生效的 `auto`、`gpu` 或 `cpu`。道路自身的采样开关继续生效。 |
| **Voxy / Iris / 菜单** | 客户端 `Window` 创建后复核 OpenGL 能力 | `plaincraft.autotune.reducedEffects` 控制菜单特效。降级时跳过 `VoxyClient.initVoxyClient()`，让 `IrisConfig.areShadersEnabled()` 返回关闭。原 Voxy 开关、Iris 光影包及其启用状态保存在各自文件中。 |
