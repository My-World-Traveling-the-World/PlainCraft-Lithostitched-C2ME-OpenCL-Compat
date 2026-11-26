package local.lsc2meopencl;

import com.ishland.c2me.opts.dfc.common.ast.AstNode;
import com.ishland.c2me.opts.dfc.common.ast.McToAst;
import com.ishland.c2me.opts.dfc.common.ast.binary.AddNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MulNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.ConstantNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.CoordinateNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.DelegateNode;
import com.ishland.c2me.opts.dfc.common.ast.noise.GenericShiftedNoiseNode;
import com.ishland.c2me.opts.dfc.common.gen.meta.ValuesMethodDefF64;
import com.ishland.c2me.opts.dfc.common.gen.opencl.OpenCLCGenFunctionContext;
import dev.worldgen.lithostitched.api.worldgen.densityfunction.fastnoise.FNL;
import dev.worldgen.lithostitched.api.worldgen.densityfunction.fastnoise.FastNoiseConfig;
import dev.worldgen.lithostitched.impl.worldgen.densityfunction.AxisDensityFunction;
import dev.worldgen.lithostitched.impl.worldgen.densityfunction.CeilDensityFunction;
import dev.worldgen.lithostitched.impl.worldgen.densityfunction.CosDensityFunction;
import dev.worldgen.lithostitched.impl.worldgen.densityfunction.FastNoiseDensityFunction;
import dev.worldgen.lithostitched.impl.worldgen.densityfunction.FloorDensityFunction;
import dev.worldgen.lithostitched.impl.worldgen.densityfunction.MixDensityFunction;
import dev.worldgen.lithostitched.impl.worldgen.densityfunction.SelectDensityFunction;
import dev.worldgen.lithostitched.impl.worldgen.densityfunction.ShiftDensityFunction;
import dev.worldgen.lithostitched.impl.worldgen.densityfunction.SinDensityFunction;
import dev.worldgen.lithostitched.impl.worldgen.densityfunction.SqrtDensityFunction;
import dev.worldgen.lithostitched.impl.worldgen.densityfunction.TransformerDensityFunction;
import dev.worldgen.lithostitched.impl.worldgen.densityfunction.marker.MergedDensityFunction;
import dev.worldgen.lithostitched.impl.worldgen.fastnoise.CellularNoiseType;
import dev.worldgen.tectonic.worldgen.densityfunction.ConfigClamp;
import dev.worldgen.tectonic.worldgen.densityfunction.ConfigConstant;
import dev.worldgen.tectonic.worldgen.densityfunction.ConfigNoise;
import dev.worldgen.tectonic.worldgen.densityfunction.Invert;
import java.lang.reflect.Field;
import net.minecraft.class_2350;
import net.minecraft.class_6497;
import net.minecraft.class_6910;

// 从本项目已部署的 0.1.1 产物恢复旧 DelegateNode 路径，保留其生成规则。
public final class LithostitchedFastNoiseEmitter {
    private static final Field CELLULAR_RETURN_TYPE = LithostitchedFastNoiseEmitter.tryFindField(CellularNoiseType.class, "returnType");
    private static final Field CELLULAR_JITTER = LithostitchedFastNoiseEmitter.tryFindField(CellularNoiseType.class, "jitter");
    private static final Field FAST_NOISE_FNL = LithostitchedFastNoiseEmitter.tryFindField(FastNoiseConfig.class, "fnl");
    private static final Field FNL_SEED = LithostitchedFastNoiseEmitter.tryFindField(FNL.class, "mSeed");
    private static final Field FNL_RAND_VECS_3D = LithostitchedFastNoiseEmitter.tryFindField(FNL.class, "RandVecs3D");

    private LithostitchedFastNoiseEmitter() {
    }

    public static String tryEmit(DelegateNode delegateNode, OpenCLCGenFunctionContext openCLCGenFunctionContext) {
        try {
            class_6910 class_69102 = delegateNode.getDelegate();
            if (class_69102 instanceof FastNoiseDensityFunction) {
                FastNoiseDensityFunction fastNoiseDensityFunction = (FastNoiseDensityFunction)class_69102;
                return LithostitchedFastNoiseEmitter.emitLithostitchedFastNoise(fastNoiseDensityFunction, openCLCGenFunctionContext);
            }
            if (class_69102 instanceof AxisDensityFunction) {
                AxisDensityFunction axisDensityFunction = (AxisDensityFunction)class_69102;
                return LithostitchedFastNoiseEmitter.emitLithostitchedAxis(axisDensityFunction, openCLCGenFunctionContext);
            }
            if (class_69102 instanceof MixDensityFunction) {
                MixDensityFunction mixDensityFunction = (MixDensityFunction)class_69102;
                return LithostitchedFastNoiseEmitter.emitLithostitchedMix(mixDensityFunction, openCLCGenFunctionContext);
            }
            if (class_69102 instanceof SelectDensityFunction) {
                SelectDensityFunction selectDensityFunction = (SelectDensityFunction)class_69102;
                return LithostitchedFastNoiseEmitter.emitLithostitchedSelect(selectDensityFunction, openCLCGenFunctionContext);
            }
            if (class_69102 instanceof ShiftDensityFunction) {
                ShiftDensityFunction shiftDensityFunction = (ShiftDensityFunction)class_69102;
                return LithostitchedFastNoiseEmitter.emitLithostitchedShift(shiftDensityFunction, openCLCGenFunctionContext);
            }
            if (class_69102 instanceof MergedDensityFunction) {
                MergedDensityFunction mergedDensityFunction = (MergedDensityFunction)class_69102;
                return LithostitchedFastNoiseEmitter.emitLithostitchedMerged(mergedDensityFunction, openCLCGenFunctionContext);
            }
            if (class_69102 instanceof TransformerDensityFunction) {
                TransformerDensityFunction transformerDensityFunction = (TransformerDensityFunction)class_69102;
                return LithostitchedFastNoiseEmitter.emitLithostitchedTransformer(transformerDensityFunction, openCLCGenFunctionContext);
            }
            if (class_69102 instanceof ConfigNoise) {
                ConfigNoise configNoise = (ConfigNoise)class_69102;
                return LithostitchedFastNoiseEmitter.emitTectonicConfigNoise(configNoise, openCLCGenFunctionContext);
            }
            if (class_69102 instanceof ConfigConstant) {
                ConfigConstant configConstant = (ConfigConstant)class_69102;
                return LithostitchedFastNoiseEmitter.emitTectonicConfigConstant(configConstant);
            }
            if (class_69102 instanceof ConfigClamp) {
                ConfigClamp configClamp = (ConfigClamp)class_69102;
                return LithostitchedFastNoiseEmitter.emitTectonicConfigClamp(configClamp, openCLCGenFunctionContext);
            }
            if (class_69102 instanceof Invert) {
                Invert invert = (Invert)class_69102;
                return LithostitchedFastNoiseEmitter.emitTectonicInvert(invert, openCLCGenFunctionContext);
            }
            return null;
        }
        catch (ReflectiveOperationException | RuntimeException exception) {
            return null;
        }
    }

    private static String emitLithostitchedTransformer(TransformerDensityFunction transformerDensityFunction, OpenCLCGenFunctionContext openCLCGenFunctionContext) {
        String string;
        if (transformerDensityFunction instanceof SinDensityFunction) {
            string = "sin";
        } else if (transformerDensityFunction instanceof CosDensityFunction) {
            string = "cos";
        } else if (transformerDensityFunction instanceof FloorDensityFunction) {
            string = "floor";
        } else if (transformerDensityFunction instanceof CeilDensityFunction) {
            string = "ceil";
        } else if (transformerDensityFunction instanceof SqrtDensityFunction) {
            string = "sqrt_signed";
        } else {
            return null;
        }
        ValuesMethodDefF64 valuesMethodDefF64 = openCLCGenFunctionContext.newVarF64(McToAst.toAst((class_6910)transformerDensityFunction.argument()));
        String string2 = openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF64);
        if ("sqrt_signed".equals(string)) {
            return "const double v = %s;\nreturn v == 0.0 ? 0.0 : (v > 0.0 ? sqrt(v) : -sqrt(-v));\n".formatted(string2);
        }
        return "return %s(%s);\n".formatted(string, string2);
    }

    private static String emitLithostitchedMix(MixDensityFunction mixDensityFunction, OpenCLCGenFunctionContext openCLCGenFunctionContext) {
        ValuesMethodDefF64 valuesMethodDefF64 = openCLCGenFunctionContext.newVarF64(McToAst.toAst((class_6910)mixDensityFunction.input()));
        ValuesMethodDefF64 valuesMethodDefF642 = openCLCGenFunctionContext.newVarF64(McToAst.toAst((class_6910)mixDensityFunction.argument1()));
        ValuesMethodDefF64 valuesMethodDefF643 = openCLCGenFunctionContext.newVarF64(McToAst.toAst((class_6910)mixDensityFunction.argument2()));
        return "const double t = %s;\nif (t <= 0.0) {\n    return %s;\n}\nif (t >= 1.0) {\n    return %s;\n}\nconst double a = %s;\nconst double b = %s;\nreturn a * (1.0 - t) + b * t;\n".formatted(openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF64), openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF642), openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF643), openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF642), openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF643));
    }

    private static String emitLithostitchedSelect(SelectDensityFunction selectDensityFunction, OpenCLCGenFunctionContext openCLCGenFunctionContext) {
        ValuesMethodDefF64 valuesMethodDefF64 = openCLCGenFunctionContext.newVarF64(McToAst.toAst((class_6910)selectDensityFunction.input()));
        StringBuilder stringBuilder = new StringBuilder(192 + selectDensityFunction.selections().size() * 96);
        stringBuilder.append("const double selector = ").append(openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF64)).append(";\n");
        for (SelectDensityFunction.Selection selection : selectDensityFunction.selections()) {
            class_6497 class_64972 = selection.range();
            ValuesMethodDefF64 valuesMethodDefF642 = openCLCGenFunctionContext.newVarF64(McToAst.toAst((class_6910)selection.function()));
            stringBuilder.append("if (selector >= ").append(LithostitchedFastNoiseEmitter.doubleLiteral((Double)class_64972.comp_1())).append(" && selector <= ").append(LithostitchedFastNoiseEmitter.doubleLiteral((Double)class_64972.comp_2())).append(") {\n    return ").append(openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF642)).append(";\n}\n");
        }
        ValuesMethodDefF64 valuesMethodDefF643 = openCLCGenFunctionContext.newVarF64(McToAst.toAst((class_6910)selectDensityFunction.fallback()));
        stringBuilder.append("return ").append(openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF643)).append(";\n");
        return stringBuilder.toString();
    }

    private static String emitLithostitchedShift(ShiftDensityFunction shiftDensityFunction, OpenCLCGenFunctionContext openCLCGenFunctionContext) {
        if (LithostitchedFastNoiseEmitter.isAlwaysZero(shiftDensityFunction.shiftX()) && LithostitchedFastNoiseEmitter.isAlwaysZero(shiftDensityFunction.shiftY()) && LithostitchedFastNoiseEmitter.isAlwaysZero(shiftDensityFunction.shiftZ())) {
            ValuesMethodDefF64 valuesMethodDefF64 = openCLCGenFunctionContext.newVarF64(McToAst.toAst((class_6910)shiftDensityFunction.input()));
            return "return %s;\n".formatted(openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF64));
        }
        return null;
    }

    private static String emitLithostitchedMerged(MergedDensityFunction mergedDensityFunction, OpenCLCGenFunctionContext openCLCGenFunctionContext) {
        ValuesMethodDefF64 valuesMethodDefF64 = openCLCGenFunctionContext.newVarF64(McToAst.toAst((class_6910)mergedDensityFunction.full()));
        return "return %s;\n".formatted(openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF64));
    }

    private static String emitLithostitchedAxis(AxisDensityFunction axisDensityFunction, OpenCLCGenFunctionContext openCLCGenFunctionContext) {
        CoordinateNode coordinateNode;
        class_2350.class_2351 class_23512 = axisDensityFunction.axis();
        if (class_23512 == class_2350.class_2351.field_11048) {
            coordinateNode = CoordinateNode.AXIS_X;
        } else if (class_23512 == class_2350.class_2351.field_11052) {
            coordinateNode = CoordinateNode.AXIS_Y;
        } else if (class_23512 == class_2350.class_2351.field_11051) {
            coordinateNode = CoordinateNode.AXIS_Z;
        } else {
            return null;
        }
        ValuesMethodDefF64 valuesMethodDefF64 = openCLCGenFunctionContext.newVarF64((AstNode)coordinateNode);
        return "return %s;\n".formatted(openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF64));
    }

    private static String emitLithostitchedFastNoise(FastNoiseDensityFunction fastNoiseDensityFunction, OpenCLCGenFunctionContext openCLCGenFunctionContext) throws ReflectiveOperationException {
        FastNoiseConfig fastNoiseConfig = (FastNoiseConfig)fastNoiseDensityFunction.config().comp_349();
        if (!(fastNoiseConfig instanceof CellularNoiseType)) {
            return null;
        }
        CellularNoiseType cellularNoiseType = (CellularNoiseType)fastNoiseConfig;
        CellularNoiseType.ReturnType returnType = LithostitchedFastNoiseEmitter.getField(CELLULAR_RETURN_TYPE, cellularNoiseType, CellularNoiseType.ReturnType.class);
        if (cellularNoiseType.distanceFunction() != CellularNoiseType.DistanceFunction.EUCLIDEAN) {
            return null;
        }
        float f = fastNoiseConfig.frequency();
        float f2 = LithostitchedFastNoiseEmitter.getFloat(CELLULAR_JITTER, cellularNoiseType);
        int n = LithostitchedFastNoiseEmitter.boundSeed(fastNoiseConfig);
        ValuesMethodDefF64 valuesMethodDefF64 = openCLCGenFunctionContext.newVarF64(LithostitchedFastNoiseEmitter.addScaledCoordinate(CoordinateNode.AXIS_X, fastNoiseDensityFunction.xzScale(), fastNoiseDensityFunction.shiftX()));
        ValuesMethodDefF64 valuesMethodDefF642 = openCLCGenFunctionContext.newVarF64(LithostitchedFastNoiseEmitter.addScaledCoordinate(CoordinateNode.AXIS_Y, fastNoiseDensityFunction.yScale(), fastNoiseDensityFunction.shiftY()));
        ValuesMethodDefF64 valuesMethodDefF643 = openCLCGenFunctionContext.newVarF64(LithostitchedFastNoiseEmitter.addScaledCoordinate(CoordinateNode.AXIS_Z, fastNoiseDensityFunction.xzScale(), fastNoiseDensityFunction.shiftZ()));
        String string = openCLCGenFunctionContext.getGlobalContext().nextMethodName("lsc2me_lithostitched_fast_noise");
        int n2 = LithostitchedFastNoiseEmitter.returnTypeCode(returnType);
        openCLCGenFunctionContext.getGlobalContext().appendRaw(LithostitchedFastNoiseEmitter.helperSource(string));
        return "return %s(%d, %s, %s, %d, %s, %s, %s);\n".formatted(string, n, LithostitchedFastNoiseEmitter.floatLiteral(f), LithostitchedFastNoiseEmitter.floatLiteral(f2), n2, openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF64), openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF642), openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF643));
    }

    private static String emitTectonicConfigNoise(ConfigNoise configNoise, OpenCLCGenFunctionContext openCLCGenFunctionContext) {
        AstNode mulNode = configNoise.smootherScaling() ? new MulNode((AstNode)new AddNode((AstNode)CoordinateNode.AXIS_X, McToAst.toAst((class_6910)configNoise.shiftX())), (AstNode)new ConstantNode(configNoise.scale())) : LithostitchedFastNoiseEmitter.addScaledCoordinate(CoordinateNode.AXIS_X, configNoise.scale(), configNoise.shiftX());
        ConstantNode constantNode = new ConstantNode(0.0);
        AstNode mulNode2 = configNoise.smootherScaling() ? new MulNode((AstNode)new AddNode((AstNode)CoordinateNode.AXIS_Z, McToAst.toAst((class_6910)configNoise.shiftZ())), (AstNode)new ConstantNode(configNoise.scale())) : LithostitchedFastNoiseEmitter.addScaledCoordinate(CoordinateNode.AXIS_Z, configNoise.scale(), configNoise.shiftZ());
        ValuesMethodDefF64 valuesMethodDefF64 = openCLCGenFunctionContext.newVarF64((AstNode)new GenericShiftedNoiseNode((AstNode)mulNode, (AstNode)constantNode, (AstNode)mulNode2, configNoise.noise()));
        String string = openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF64);
        if (configNoise.multiplier() == 1.0 && configNoise.offset() == 0.0) {
            return "return %s;\n".formatted(string);
        }
        return "return %s * %s + %s;\n".formatted(string, LithostitchedFastNoiseEmitter.doubleLiteral(configNoise.multiplier()), LithostitchedFastNoiseEmitter.doubleLiteral(configNoise.offset()));
    }

    private static String emitTectonicConfigConstant(ConfigConstant configConstant) {
        return "return %s;\n".formatted(LithostitchedFastNoiseEmitter.doubleLiteral(configConstant.value()));
    }

    private static String emitTectonicConfigClamp(ConfigClamp configClamp, OpenCLCGenFunctionContext openCLCGenFunctionContext) {
        ValuesMethodDefF64 valuesMethodDefF64 = openCLCGenFunctionContext.newVarF64(McToAst.toAst((class_6910)configClamp.input()));
        ValuesMethodDefF64 valuesMethodDefF642 = openCLCGenFunctionContext.newVarF64(McToAst.toAst((class_6910)configClamp.min()));
        ValuesMethodDefF64 valuesMethodDefF643 = openCLCGenFunctionContext.newVarF64(McToAst.toAst((class_6910)configClamp.max()));
        return "const double v = %s;\nconst double lo = %s;\nconst double hi = %s;\nreturn fmin(fmax(v, lo), hi);\n".formatted(openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF64), openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF642), openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF643));
    }

    private static String emitTectonicInvert(Invert invert, OpenCLCGenFunctionContext openCLCGenFunctionContext) {
        ValuesMethodDefF64 valuesMethodDefF64 = openCLCGenFunctionContext.newVarF64(McToAst.toAst((class_6910)invert.input()));
        return "return 1.0 / (%s);\n".formatted(openCLCGenFunctionContext.getDelegateVar(valuesMethodDefF64));
    }

    private static AstNode addScaledCoordinate(CoordinateNode coordinateNode, double d, class_6910 class_69102) {
        return new AddNode((AstNode)new MulNode((AstNode)coordinateNode, (AstNode)new ConstantNode(d)), McToAst.toAst((class_6910)class_69102));
    }

    private static boolean isAlwaysZero(class_6910 class_69102) {
        return Double.compare(class_69102.comp_377(), 0.0) == 0 && Double.compare(class_69102.comp_378(), 0.0) == 0;
    }

    private static int boundSeed(FastNoiseConfig fastNoiseConfig) throws ReflectiveOperationException {
        FNL fNL = LithostitchedFastNoiseEmitter.getField(FAST_NOISE_FNL, fastNoiseConfig, FNL.class);
        return LithostitchedFastNoiseEmitter.getInt(FNL_SEED, fNL);
    }

    private static int returnTypeCode(CellularNoiseType.ReturnType returnType) {
        return switch (returnType) {
            default -> throw new MatchException(null, null);
            case CellularNoiseType.ReturnType.CELL_VALUE -> 0;
            case CellularNoiseType.ReturnType.DISTANCE -> 1;
            case CellularNoiseType.ReturnType.DISTANCE_2 -> 2;
            case CellularNoiseType.ReturnType.DISTANCE_2_ADD -> 3;
            case CellularNoiseType.ReturnType.DISTANCE_2_SUB -> 4;
            case CellularNoiseType.ReturnType.DISTANCE_2_MUL -> 5;
            case CellularNoiseType.ReturnType.DISTANCE_2_DIV -> 6;
        };
    }

    private static String floatLiteral(float f) {
        return Float.toHexString(f) + "f";
    }

    private static String doubleLiteral(double d) {
        return Double.toHexString(d);
    }

    private static String helperSource(String string) throws ReflectiveOperationException {
        float[] fArray = LithostitchedFastNoiseEmitter.getField(FNL_RAND_VECS_3D, null, float[].class);
        String string2 = LithostitchedFastNoiseEmitter.floatArrayLiteral(fArray);
        return "static constant const float %1$s_rand_vecs3d[1024] = %2$s;\n\nstatic __attribute__((const)) int32_t %1$s_fast_round(const double v) {\n    return v >= 0.0 ? (int32_t)(v + 0.5) : (int32_t)(v - 0.5);\n}\n\nstatic __attribute__((const)) int32_t %1$s_hash(const int32_t seed, const uint32_t x, const uint32_t y, const uint32_t z) {\n    uint32_t hash = ((uint32_t) seed) ^ x ^ y ^ z;\n    hash *= 668265261u;\n    return (int32_t) hash;\n}\n\nstatic __attribute__((pure)) double %1$s(const int32_t seed, const float frequency, const float cellular_jitter, const int32_t return_type, const double raw_x, const double raw_y, const double raw_z) {\n    const double x = raw_x * (double) frequency;\n    const double y = raw_y * (double) frequency;\n    const double z = raw_z * (double) frequency;\n\n    const int32_t xr = %1$s_fast_round(x);\n    const int32_t yr = %1$s_fast_round(y);\n    const int32_t zr = %1$s_fast_round(z);\n    const float jitter = 0x1.95a6a6p-2f * cellular_jitter;\n\n    float closest_distance = 0x1.fffffep127f;\n    float second_closest_distance = 0x1.fffffep127f;\n    int32_t closest_hash = 0;\n    uint32_t x_primed = ((uint32_t) (xr - 1)) * 501125321u;\n\n    for (int32_t xi = xr - 1; xi <= xr + 1; xi++) {\n        uint32_t y_primed = ((uint32_t) (yr - 1)) * 1136930381u;\n        for (int32_t yi = yr - 1; yi <= yr + 1; yi++) {\n            uint32_t z_primed = ((uint32_t) (zr - 1)) * 1720413743u;\n            for (int32_t zi = zr - 1; zi <= zr + 1; zi++) {\n                const int32_t hash = %1$s_hash(seed, x_primed, y_primed, z_primed);\n                const uint32_t idx = ((uint32_t) hash) & 1020u;\n\n                const float xd = (float) ((double) xi - x) + %1$s_rand_vecs3d[idx] * jitter;\n                const float yd = (float) ((double) yi - y) + %1$s_rand_vecs3d[idx | 1u] * jitter;\n                const float zd = (float) ((double) zi - z) + %1$s_rand_vecs3d[idx | 2u] * jitter;\n                const float distance = xd * xd + yd * yd + zd * zd;\n\n                second_closest_distance = fmax(fmin(second_closest_distance, distance), closest_distance);\n                if (distance < closest_distance) {\n                    closest_distance = distance;\n                    closest_hash = hash;\n                }\n\n                z_primed += 1720413743u;\n            }\n            y_primed += 1136930381u;\n        }\n        x_primed += 501125321u;\n    }\n\n    if (return_type == 0) {\n        return (double) ((float) closest_hash * 0x1.0p-31f);\n    }\n\n    const float distance = sqrt(closest_distance);\n    if (return_type == 1) {\n        return (double) (distance - 1.0f);\n    }\n\n    const float distance_2 = sqrt(second_closest_distance);\n    if (return_type == 2) {\n        return (double) (distance_2 - 1.0f);\n    }\n    if (return_type == 3) {\n        return (double) ((distance_2 + distance) * 0.5f - 1.0f);\n    }\n    if (return_type == 4) {\n        return (double) (distance_2 - distance - 1.0f);\n    }\n    if (return_type == 5) {\n        return (double) (distance_2 * distance * 0.5f - 1.0f);\n    }\n    if (return_type == 6) {\n        return (double) (distance / distance_2 - 1.0f);\n    }\n    return 0.0;\n}\n\n".formatted(string, string2);
    }

    private static String floatArrayLiteral(float[] fArray) {
        StringBuilder stringBuilder = new StringBuilder(fArray.length * 14);
        stringBuilder.append('{');
        for (float f : fArray) {
            stringBuilder.append(Float.toHexString(f)).append("f,");
        }
        stringBuilder.append('}');
        return stringBuilder.toString();
    }

    private static Field tryFindField(Class<?> clazz, String string) {
        try {
            Field field = clazz.getDeclaredField(string);
            field.setAccessible(true);
            return field;
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            return null;
        }
    }

    private static <T> T getField(Field field, Object object, Class<T> clazz) throws ReflectiveOperationException {
        if (field == null) {
            throw new NoSuchFieldException();
        }
        return clazz.cast(field.get(object));
    }

    private static int getInt(Field field, Object object) throws ReflectiveOperationException {
        if (field == null) {
            throw new NoSuchFieldException();
        }
        return field.getInt(object);
    }

    private static float getFloat(Field field, Object object) throws ReflectiveOperationException {
        if (field == null) {
            throw new NoSuchFieldException();
        }
        return field.getFloat(object);
    }
}
