# Lithostitched C2ME OpenCL Compat 0.1.1-c2me027

This version is built against C2ME 0.4.0-alpha.0.27. It registers the
`GenericFastNoiseNode` OpenCL emitter using the three-argument 0.27 ABI.
The emitter implements Lithostitched Cellular FastNoise using the same
FastNoise random-vector table and cellular return modes as the existing
compatibility path. The original 0.1.0 JAR is kept as the immutable base
artifact; this project only replaces the initializer and adds the 0.27
registrar/emitter classes.

The `local/` tree contains the migrated legacy DelegateNode emitter source.
It is compiled together with `src/main/java` when producing the patched JAR,
so the old Tectonic/Lithostitched wrapper path remains available under the
new three-argument OpenCL ABI.
