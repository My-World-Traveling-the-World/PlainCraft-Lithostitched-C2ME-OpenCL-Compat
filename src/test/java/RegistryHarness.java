import com.ishland.c2me.opts.dfc.common.ast.integration.lithostitched.misc.GenericFastNoiseNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.DelegateNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.CoordinateNode;
import com.ishland.c2me.base.common.integration.lithostitched.FNLBindings;
import com.ishland.c2me.opts.dfc.common.gen.meta.ValuesMethodDefF64;
import com.ishland.c2me.opts.dfc.common.gen.opencl.OpenCLCGenContext;
import com.ishland.c2me.opts.dfc.common.gen.opencl.OpenCLCGenFunctionContext;
import com.ishland.c2me.opts.dfc.common.gen.opencl.OpenCLCGenData;
import local.lsc2meopencl.LithostitchedOpenCLCompatRegistrar027;

import java.lang.reflect.Field;
import java.util.Map;
import java.lang.reflect.Proxy;

public final class RegistryHarness {
    public static void main(String[] args) throws Exception {
        new local.lsc2meopencl.LithostitchedOpenCLCompat().onInitialize();
        Field field = OpenCLCGenData.REGISTRY.getClass().getDeclaredField("exactMatches");
        field.setAccessible(true);
        Map<?, ?> map = (Map<?, ?>) field.get(OpenCLCGenData.REGISTRY);
        Object emitter = map.get(GenericFastNoiseNode.class);
        if (emitter == null || !emitter.getClass().getName().contains("GenericFastNoiseNodeOpenCLCEmitter")) {
            throw new AssertionError("GenericFastNoiseNode emitter is not registered");
        }
        System.out.println("registered=" + emitter.getClass().getName());
        local.lsc2meopencl.LithostitchedOpenCLCompatRegistrar.register();
        if (!map.containsKey(DelegateNode.class)) {
            throw new AssertionError("DelegateNode emitter was not retained");
        }
        System.out.println("delegateRegistered=true");

        OpenCLCGenContext global = (OpenCLCGenContext) Proxy.newProxyInstance(
                RegistryHarness.class.getClassLoader(), new Class[]{OpenCLCGenContext.class},
                (proxy, method, args1) -> {
                    if (method.getName().equals("nextMethodName")) return "plaincraft_test_fastnoise";
                    return defaultValue(method.getReturnType());
                });
        OpenCLCGenFunctionContext context = (OpenCLCGenFunctionContext) Proxy.newProxyInstance(
                RegistryHarness.class.getClassLoader(), new Class[]{OpenCLCGenFunctionContext.class},
                (proxy, method, args1) -> {
                    if (method.getName().equals("newVarF64")) return new ValuesMethodDefF64("input");
                    if (method.getName().equals("getDelegateVar")) return "input";
                    if (method.getName().equals("getGlobalContext")) return global;
                    return defaultValue(method.getReturnType());
                });
        FNLBindings.FNLState state = new FNLBindings.FNLState(
                42, 0.01f, 2, 0, 0, 1, 2.0f, 0.5f, 0.0f, 2.0f, 0, 1, 1.0f, 0, 1.0f);
        GenericFastNoiseNode node = new GenericFastNoiseNode(
                CoordinateNode.AXIS_X, CoordinateNode.AXIS_Y, CoordinateNode.AXIS_Z, state, new Object());
        @SuppressWarnings("rawtypes")
        com.ishland.c2me.opts.dfc.common.gen.opencl.OpenCLCEmitter rawEmitter =
                (com.ishland.c2me.opts.dfc.common.gen.opencl.OpenCLCEmitter) emitter;
        String generated = (String) rawEmitter
                .doCLGen(node, context, "test");
        if (!generated.contains("plaincraft_test_fastnoise") || !generated.contains("return")) {
            throw new AssertionError("GenericFastNoiseNode emitter produced invalid source");
        }
        System.out.println("generatedLength=" + generated.length());
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) return null;
        if (type == boolean.class) return false;
        if (type == byte.class) return (byte) 0;
        if (type == short.class) return (short) 0;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0.0f;
        if (type == double.class) return 0.0d;
        if (type == char.class) return '\0';
        return null;
    }
}
