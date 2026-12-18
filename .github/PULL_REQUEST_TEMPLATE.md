## 变更说明

请简述本次 PR 的改动目的与 OpenCL 代码发射逻辑变化。

## 影响范围

- [ ] `GenericFastNoiseNodeOpenCLCEmitter`（C2ME 0.27+ AST 路径）
- [ ] `LithostitchedFastNoiseEmitter`（`DelegateNode` 兼容路径）
- [ ] 注册逻辑 / `RegistryHarness` 校验夹具
- [ ] 文档 / Gradle 构建

## 自检清单

- [ ] 已使用 JDK 25 工具链通过 `.\gradlew.bat build registryHarness`（产物目标为 Java 21）
- [ ] 若新增节点支持，已在 `RegistryHarness` 中补充校验
- [ ] 未提交任何 `build/` 或个人本地绝对路径
