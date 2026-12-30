# 系统集成总览

`plaincraft-autotune` 在 Fabric 生命周期最早阶段（`preLaunch`）运行，承担整机硬件定档、安全参数兜底与跨模组配置同步职责。

## 启动期调优与契约调用流程

```mermaid
sequenceDiagram
    participant FL as Fabric Loader (preLaunch)
    participant AT as PlainCraftAutoTune
    participant SG as PlainCraftAutoTuneSafetyGuard
    participant ZGC as ZgcMemoryGovernor
    participant RW as roadweaver_api (ChunkyRuntimeApi)
    participant CFG as 下游 config/*

    FL->>AT: onPreLaunch()
    opt enabled
        AT->>CFG: 探测 CPU/GPU/RAM 写入基准配置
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
| **`Voxy` / `Sodium`** | JSON 标量更新 | 强制 `dont_use_sodium_builder_threads=true`，防止 Voxy 独立线程数被 Sodium 线程数相减归 1。 |
| **`C2ME`** | `c2me.toml` 赋值更新 | 按硬件分档写入并行度、OpenCL 队列优先级与按世界高度缩放的块数据缓存限额。 |
