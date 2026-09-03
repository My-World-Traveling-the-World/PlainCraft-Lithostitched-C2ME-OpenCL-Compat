package local.lsc2meopencl;

import com.ishland.c2me.base.common.integration.lithostitched.FNLBindings;
import com.ishland.c2me.opts.dfc.common.ast.integration.lithostitched.misc.GenericFastNoiseNode;
import com.ishland.c2me.opts.dfc.common.gen.meta.ValuesMethodDefF64;
import com.ishland.c2me.opts.dfc.common.gen.opencl.OpenCLCEmitter;
import com.ishland.c2me.opts.dfc.common.gen.opencl.OpenCLCGenFunctionContext;

import java.lang.reflect.Field;

/** OpenCL emitter for the node introduced by C2ME 0.27. */
public final class GenericFastNoiseNodeOpenCLCEmitter
        implements OpenCLCEmitter<GenericFastNoiseNode> {
    public static final GenericFastNoiseNodeOpenCLCEmitter INSTANCE =
            new GenericFastNoiseNodeOpenCLCEmitter();

    private static final float[] RAND_VECS_3D = readRandomVectors();

    private GenericFastNoiseNodeOpenCLCEmitter() {
    }

    @Override
    public String doCLGen(GenericFastNoiseNode node, OpenCLCGenFunctionContext context, String name) {
        FNLBindings.FNLState state = node.state;
        if (state == null) {
            throw new UnsupportedOperationException("Lithostitched FastNoise node has no parsed state");
        }
        if (state.noise_type() != 2) {
            throw new UnsupportedOperationException(
                    "Lithostitched FastNoise noise type is not yet supported by OpenCL: "
                            + state.noise_type());
        }

        ValuesMethodDefF64 x = context.newVarF64(node.inputX);
        ValuesMethodDefF64 y = context.newVarF64(node.inputY);
        ValuesMethodDefF64 z = context.newVarF64(node.inputZ);
        String function = context.getGlobalContext().nextMethodName("plaincraft_lithostitched_cellular");
        context.getGlobalContext().appendRaw(helperSource(function));

        return "return " + function + "("
                + state.seed() + ", "
                + Float.toHexString(state.frequency()) + "f, "
                + Float.toHexString(state.cellular_jitter_mod()) + "f, "
                + state.cellular_distance_func() + ", "
                + state.cellular_return_type() + ", "
                + context.getDelegateVar(x) + ", "
                + context.getDelegateVar(y) + ", "
                + context.getDelegateVar(z) + ");\n";
    }

    private static float[] readRandomVectors() {
        try {
            Class<?> fnl = Class.forName(
                    "dev.worldgen.lithostitched.api.worldgen.densityfunction.fastnoise.FNL");
            Field field = fnl.getDeclaredField("RandVecs3D");
            field.setAccessible(true);
            return ((float[]) field.get(null)).clone();
        } catch (ReflectiveOperationException | ClassCastException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    private static String helperSource(String function) {
        StringBuilder vectors = new StringBuilder(RAND_VECS_3D.length * 14 + 32);
        vectors.append("{");
        for (float value : RAND_VECS_3D) {
            vectors.append(Float.toHexString(value)).append("f,");
        }
        vectors.append("}");
        return ("static constant const float %1$s_rand_vecs3d[1024] = %2$s;\n"
                + "static int %1$s_round(const double v) { return v >= 0.0 ? (int)(v + 0.5) : (int)(v - 0.5); }\n"
                + "static int %1$s_hash(const int seed, const uint x, const uint y, const uint z) {\n"
                + "    uint hash = ((uint)seed) ^ x ^ y ^ z; hash *= 668265261u; return (int)hash;\n"
                + "}\n"
                + "static double %1$s(const int seed, const float frequency, const float jitter_mod,\n"
                + "        const int distance_func, const int return_type, const double raw_x,\n"
                + "        const double raw_y, const double raw_z) {\n"
                + "    const double x = raw_x * (double)frequency;\n"
                + "    const double y = raw_y * (double)frequency;\n"
                + "    const double z = raw_z * (double)frequency;\n"
                + "    const int xr = %1$s_round(x), yr = %1$s_round(y), zr = %1$s_round(z);\n"
                + "    const float jitter = 0x1.95a6a6p-2f * jitter_mod;\n"
                + "    float closest = 0x1.fffffep127f, second = 0x1.fffffep127f;\n"
                + "    int closest_hash = 0; uint x_primed = ((uint)(xr - 1)) * 501125321u;\n"
                + "    for (int xi = xr - 1; xi <= xr + 1; xi++) {\n"
                + "        uint y_primed = ((uint)(yr - 1)) * 1136930381u;\n"
                + "        for (int yi = yr - 1; yi <= yr + 1; yi++) {\n"
                + "            uint z_primed = ((uint)(zr - 1)) * 1720413743u;\n"
                + "            for (int zi = zr - 1; zi <= zr + 1; zi++) {\n"
                + "                const int h = %1$s_hash(seed, x_primed, y_primed, z_primed);\n"
                + "                const uint i = ((uint)h) & 1020u;\n"
                + "                const float dx = (float)((double)xi - x) + %1$s_rand_vecs3d[i] * jitter;\n"
                + "                const float dy = (float)((double)yi - y) + %1$s_rand_vecs3d[i | 1u] * jitter;\n"
                + "                const float dz = (float)((double)zi - z) + %1$s_rand_vecs3d[i | 2u] * jitter;\n"
                + "                const float sq = dx * dx + dy * dy + dz * dz;\n"
                + "                float distance = sq;\n"
                + "                if (distance_func == 2) distance = fabs(dx) + fabs(dy) + fabs(dz);\n"
                + "                else if (distance_func == 3) distance = fabs(dx) + fabs(dy) + fabs(dz) + sq;\n"
                + "                second = fmax(fmin(second, distance), closest);\n"
                + "                if (distance < closest) { closest = distance; closest_hash = h; }\n"
                + "                z_primed += 1720413743u;\n"
                + "            }\n"
                + "            y_primed += 1136930381u;\n"
                + "        }\n"
                + "        x_primed += 501125321u;\n"
                + "    }\n"
                + "    if (return_type == 0) return (double)((float)closest_hash * 0x1.0p-31f);\n"
                + "    const float d1 = distance_func == 1 ? closest : sqrt(closest);\n"
                + "    if (return_type == 1) return (double)(d1 - 1.0f);\n"
                + "    const float d2 = distance_func == 1 ? second : sqrt(second);\n"
                + "    if (return_type == 2) return (double)(d2 - 1.0f);\n"
                + "    if (return_type == 3) return (double)((d2 + d1) * 0.5f - 1.0f);\n"
                + "    if (return_type == 4) return (double)(d2 - d1 - 1.0f);\n"
                + "    if (return_type == 5) return (double)(d2 * d1 * 0.5f - 1.0f);\n"
                + "    if (return_type == 6) return (double)(d1 / d2 - 1.0f);\n"
                + "    return 0.0;\n"
                + "}\n").formatted(function, vectors);
    }
}
