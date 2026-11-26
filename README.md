# Lithostitched C2ME OpenCL Compat

为 C2ME 0.27 提供 Lithostitched FastNoise 的 OpenCL 发射器。保留通用 FastNoise 与兼容 Tectonic 的 DelegateNode 路径。旧路径源码从本项目 0.1.1 发行件恢复，产物由源码完整编译。

使用 JDK 25 和 Gradle 9.4.1。OpenCL 依赖包含 Java 25 字节码，本工程输出仍以 Java 21 为目标。传入 C2ME 0.27、对应的 OpenCL 模块、Lithostitched 1.8.1 和 Tectonic 3.0.26 的发行件。

```powershell
& $gradle build registryHarness --daemon --console=plain `
    "-Pc2meJar=$c2me" "-PopenClJar=$openCl" "-PlithostitchedJar=$lithostitched" "-PtectonicJar=$tectonic"
```

`registryHarness` 验证两个发射器注册及通用 FastNoise 代码生成。正式成品位于 `build/libs/`。在游戏实例替换同 ID 的旧包。
