# 已知问题与构建说明

## 1. 纯 Gradle 构建恢复与参数依赖

- 当前仓库已恢复为**纯 Gradle 离线可复现构建**，替代了早期依赖人工解压/零散补丁脚本的方式。
- `build.gradle` 依赖 `extractC2meDfc` 任务从 `-Pc2meJar` 中提取内嵌的 `c2me-fabric-opts-dfc-mc1.21.1-0.4.0-alpha.0.27.jar` 与 `c2me-fabric-base-mc1.21.1-0.4.0-alpha.0.27-all.jar` 到 `build/compile-inputs/`，并强制要求传入 `-PopenClJar`、`-PlithostitchedJar` 与 `-PtectonicJar`；缺少任一属性将在配置或任务执行阶段立即抛出 `GradleException`。
- **JDK 版本双轨要求**：由于上游 OpenCL 发行件包含 Java 25（class version 69）字节码，`build.gradle` 指定了 `toolchain.languageVersion = JavaLanguageVersion.of(25)` 用于 `compileJava` 和 `registryHarness`，同时通过 `options.release = 21` 保证输出 JAR 可在 Java 21 游戏环境中运行。

## 2. 注册表冻结时的反射写入

- 在部分加载顺序下，`OpenCLCGenData.REGISTRY` 可能已被提前冻结，常规 `registerExactMatch(...)` 会抛出 `IllegalStateException` 或 `IllegalArgumentException`。
- `LithostitchedOpenCLCompatRegistrar027` 与 `LithostitchedOpenCLCompatRegistrar` 通过反射访问 `CodeGenRegistry.exactMatches` 映射表完成注入/包装。若未来 C2ME 重命名该字段或改为不可变 Map，注册将失败并打印 `[Lithostitched C2ME OpenCL Compat] C2ME 0.27 GenericFastNoiseNode registration failed.`。

## 3. 未支持的噪声与密度函数行为

- 非 Cellular 类型的 `GenericFastNoiseNode`（`noise_type != 2`）会直接抛出 `UnsupportedOperationException`，交由 C2ME 上层处理或回退 CPU 路径。
- `DelegateNode` 路径对 `FastNoiseDensityFunction` 仅支持欧氏距离（`EUCLIDEAN`），且 `ShiftDensityFunction` 仅支持零偏移。

## 4. `gradle.properties` 中的冗余属性

- `gradle.properties` 中仍保留 `fabric_version=0.104.0+1.21.1`，但 `build.gradle` 与 `fabric.mod.json` 仅依赖 `fabricloader` 而不依赖 `fabric-api`。
