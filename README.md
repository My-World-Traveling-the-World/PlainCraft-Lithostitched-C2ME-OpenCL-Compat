<div align="center">

# ⚡ 云游四海 · Lithostitched C2ME OpenCL 兼容桥

### PlainCraft Lithostitched C2ME OpenCL Compat

为 C2ME 0.27+ 与 Lithostitched / Tectonic 密度函数提供 OpenCL GPU 代码发射器，并保留旧版 `DelegateNode` 兼容路径。

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=flat-square)
![Fabric Loader](https://img.shields.io/badge/Fabric_Loader-%3E%3D0.18-DBD0B4?style=flat-square)
![Java Runtime](https://img.shields.io/badge/Java_Runtime-21-ED8B00?style=flat-square)
![Java Build](https://img.shields.io/badge/Build_Toolchain-JDK_25-FF6F00?style=flat-square)
![Mod ID](https://img.shields.io/badge/Mod_ID-lithostitched--c2me--opencl--compat-4A90E2?style=flat-square)
![Version](https://img.shields.io/badge/Version-0.1.1--c2me027-7B68EE?style=flat-square)
![Environment](https://img.shields.io/badge/Environment-Client_%26_Server-2EA44F?style=flat-square)
![License](https://img.shields.io/badge/License-%E6%9C%AA%E5%A3%B0%E6%98%8E-lightgrey?style=flat-square)
[![GitHub Stars](https://img.shields.io/github/stars/My-World-Traveling-the-World/PlainCraft-Lithostitched-C2ME-OpenCL-Compat?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-Lithostitched-C2ME-OpenCL-Compat/stargazers)
[![GitHub Issues](https://img.shields.io/github/issues/My-World-Traveling-the-World/PlainCraft-Lithostitched-C2ME-OpenCL-Compat?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-Lithostitched-C2ME-OpenCL-Compat/issues)

[文档中心](docs/README.md) · [系统集成与支持矩阵](docs/integration/overview.md) · [已知问题与构建说明](docs/maintenance/known-issues.md)

</div>

---

## 核心功能与状态

### ✅ 已实现

- **C2ME 0.27 `GenericFastNoiseNode` OpenCL 发射器**：`LithostitchedOpenCLCompatRegistrar027` 向 `OpenCLCGenData.REGISTRY` 注册 `GenericFastNoiseNodeOpenCLCEmitter`，支持将 Lithostitched FastNoise Cellular（`noise_type() == 2`）直接编译为 OpenCL C 函数（支持距离模式 `0/1/2/3` 与返回类型 `0..6`）。
- **保留 `DelegateNode` 兼容路径（恢复自 0.1.1）**：`LithostitchedOpenCLCompatRegistrar` 包装 `DelegateNode` 发射器，继续覆盖 Lithostitched（`FastNoiseDensityFunction`、`Axis`、`Mix`、`Select`、`Shift`、`Merged`、`Transformer`）与 Tectonic（`ConfigNoise`、`ConfigConstant`、`ConfigClamp`、`Invert`）包装节点，未命中时回退至原发射器。
- **纯净离线 Gradle 构建与 `registryHarness` 校验**：彻底替代早期手工修补脚本，使用独立参数 `-Pc2meJar`、`-PopenClJar`、`-PlithostitchedJar`、`-PtectonicJar` 提取并编译，内置 `RegistryHarness` 主程序验证双路注册与 OpenCL C 代码生成。

### ⚠️ 已知限制

- 当前仅加速 **Cellular** 类型 FastNoise（`GenericFastNoiseNode` 要求 `noise_type == 2`；`DelegateNode` 路径另要求 `EUCLIDEAN` 距离函数与零偏移 `ShiftDensityFunction`），其余噪声类型会抛出 `UnsupportedOperationException` 由 C2ME 回退。
- 构建期需要 **JDK 25** 工具链读取 OpenCL 发行件的 Java 25 字节码（class 69），但产出字节码目标仍锁定为 **Java 21**。

---

## 环境与依赖

| 项目 | 要求 / 说明 |
| --- | --- |
| 运行端 | **客户端 & 服务端通用**（`environment: *`） |
| Minecraft / Loader | Minecraft `1.21.1` / Fabric Loader `>=0.18`（构建目标 `0.19.3`） |
| Java 版本 | 运行期 **Java 21**；构建期 **JDK 25** 工具链（输出 `release = 21`） |
| 必需依赖（`depends`） | `fabricloader >=0.18`、`minecraft 1.21.1`、`java >=21` |
| 建议配合（`suggests`） | `lithostitched`（如 `1.8.1`）、`c2me-opts-dfc`、`c2me-opts-accel-opencl`（C2ME `0.4.0-alpha.0.27`）；另兼容 `tectonic`（如 `3.0.26`） |

---

## 构建与校验

本工程不内置任何硬编码路径，需通过 Gradle `-P` 参数传入 4 个上游发行件 JAR（建议使用 JDK 25 与 Gradle 9.4.1）：

```powershell
.\gradlew.bat build registryHarness --offline --console=plain `
  "-Pc2meJar=<path-to-c2me-0.27.jar>" `
  "-PopenClJar=<path-to-c2me-opts-accel-opencl.jar>" `
  "-PlithostitchedJar=<path-to-lithostitched.jar>" `
  "-PtectonicJar=<path-to-tectonic.jar>"
```

- 正式构建产物位于 `build/libs/`。
- 本模组不提供游戏内命令、快捷键或配置界面。

---

## 许可证

遵循 `src/main/resources/fabric.mod.json` 声明：**`未声明`**。
---

## 🧩 云游四海生态

本项目属于 **[云游四海（PlainCraft）](https://github.com/My-World-Traveling-the-World)** Minecraft 1.21.1 Fabric 开源模组生态：

- 🌏 **[云游四海组织主页](https://github.com/My-World-Traveling-the-World)** — 全生态 44 个公开模组/组件索引与世界生成架构总览
- 🔌 **[PlainCraft-Worldgen-API](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-API)** — 公共世界生成与负载协同前置契约（`roadweaver_api`）
- 🌊 **[Streams-Reflowing](https://github.com/My-World-Traveling-the-World/Streams-Reflowing)** → 🏯 **[PlainCraft-Great-Wall](https://github.com/My-World-Traveling-the-World/PlainCraft-Great-Wall)** → 🛤️ **[Roadweaver-Remastered](https://github.com/My-World-Traveling-the-World/Roadweaver-Remastered)** — 主世界严格串行生成核心三部曲
