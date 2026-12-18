# 系统集成与支持矩阵

`lithostitched-c2me-opencl-compat` 在模组初始化阶段（`ModInitializer`）向 C2ME OpenCL AST 代码生成注册表注入两套发射路径。

## 发射器注册与分派架构

```mermaid
flowchart LR
    Init["LithostitchedOpenCLCompat.onInitialize()"] --> R027["LithostitchedOpenCLCompatRegistrar027"]
    Init --> ROld["LithostitchedOpenCLCompatRegistrar"]
    R027 -->|"精确匹配注册"| GFN["GenericFastNoiseNodeOpenCLCEmitter\n(C2ME 0.27+ AST)"]
    ROld -->|"包装原有 DelegateNode 发射器"| DFN["LithostitchedFastNoiseEmitter\n(Lithostitched & Tectonic)"]
    DFN -->|"未命中节点"| Fallback["原有 DelegateNode OpenCLCEmitter"]
```

---

## 支持节点清单

### 1. C2ME 0.27+ `GenericFastNoiseNode` 路径

- **类**：`GenericFastNoiseNodeOpenCLCEmitter`
- **条件**：`node.state != null` 且 `state.noise_type() == 2`（Cellular 噪声）
- **生成内容**：读取 `FNL.RandVecs3D` 随机向量表并生成内联 OpenCL C 辅助函数，支持 `distance_func`（Squared / Manhattan / Hybrid）及全部 7 种 `cellular_return_type`（`0..6`）。

### 2. `DelegateNode` 兼容路径（`LithostitchedFastNoiseEmitter`）

| 来源模组 | 支持的 `DensityFunction` 类型 | 限制条件 |
| --- | --- | --- |
| **Lithostitched** | `FastNoiseDensityFunction` | 仅 `CellularNoiseType` 且 `DistanceFunction.EUCLIDEAN` |
| **Lithostitched** | `AxisDensityFunction` | X / Y / Z 三轴 |
| **Lithostitched** | `MixDensityFunction` | 线性混合（`a * (1 - t) + b * t`，含边界裁剪） |
| **Lithostitched** | `SelectDensityFunction` | 范围选择与 `fallback` |
| **Lithostitched** | `ShiftDensityFunction` | 仅当 `shiftX / Y / Z` 均为恒定 `0.0` 时透传 |
| **Lithostitched** | `MergedDensityFunction` | 展开 `full()` |
| **Lithostitched** | `TransformerDensityFunction` | `Sin`、`Cos`、`Floor`、`Ceil`、`Sqrt`（带符号平方根） |
| **Tectonic** | `ConfigNoise`、`ConfigConstant`、`ConfigClamp`、`Invert` | 直接展开为 C2ME AST 或 OpenCL `fmin/fmax` / 倒数表达 |
