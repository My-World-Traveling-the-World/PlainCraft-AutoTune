## 变更说明

请简述本次 PR 的改动目的与调优逻辑变化。

## 影响范围

- [ ] 硬件检测与分档（`PlainCraftAutoTune` / `GenerationHardwareCaps`）
- [ ] 启动安全护栏与联动写盘（`PlainCraftAutoTuneSafetyGuard`）
- [ ] ZGC 动态控堆（`ZgcMemoryGovernor`）
- [ ] Mod Menu / 创建世界按钮（`PlainCraftAutoTuneModMenu` / Mixin）
- [ ] 文档 / 构建脚本

## 自检清单

- [ ] 已确认离线 Gradle 编译通过，且改动未破坏各目标配置文件格式
- [ ] 若修改与 `Chunky AutoGen` 联动键值，已核对 `docs/integration/overview.md`
- [ ] 未提交任何 `build/`、日志、备份文件或个人本地绝对路径
