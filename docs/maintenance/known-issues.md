# 已知问题与维护说明

## 1. B03 配置保存与启动调优

2026 年 12 月 18 日修复。总开关、备份、CTOV 大型村庄和高级覆盖共用同一套读写逻辑，每个控件绑定自己的值。CTOV 项随目标模组显示。Chunky 的 `forceLoadExistingChunks` 一旦存在，菜单镜像和启动调优都保留该值。

离线使用模拟控件调用配置菜单源码和真实文件读写，四个开关的 16 种组合均保存并重读成功。将镜像值、Voxy 重建模式设为与 Chunky 相反，分别跑过开与关两次启动调优。客户端界面的点击验证待实机。

## 2. B04 可选的热重载

`roadweaver_api` 列为建议依赖。离线用模拟加载器核对编译后的热重载方法，缺前置、仅有前置、同时注册 Chunky 提供方时的重载次数依次为 0、0、1。文件在通知前已写入。

## 3. B15 构建输入

JDK 21 离线构建通过，模组目录参数见[构建说明](../../README.md#构建说明)。历史单类热补丁脚本 `update-mod.ps1` 仍依赖原开发环境，正式打包走 Gradle。

## 4. `ChunkyAutoGenModeMixin` 锁定范围

- `ChunkyAutoGenModeMixin` 混入 `PlainCraftAutoTuneModMenu$ChunkyAutoGenMode`，将「自动 Chunky 模式」选项强制收敛为仅保留 `"auto"`（「自动」），以防止界面档位与 `PlainCraftAutoTuneSafetyGuard` 的硬件动态规划冲突。
