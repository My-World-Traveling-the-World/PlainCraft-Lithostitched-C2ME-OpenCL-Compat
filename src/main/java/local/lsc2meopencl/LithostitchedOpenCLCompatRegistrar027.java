package local.lsc2meopencl;

import com.ishland.c2me.opts.accel.opencl.common.compiler.OpenCLCGenRegistry;
import com.ishland.c2me.opts.dfc.common.ast.integration.lithostitched.misc.GenericFastNoiseNode;
import com.ishland.c2me.opts.dfc.common.gen.CodeGenRegistry;
import com.ishland.c2me.opts.dfc.common.gen.opencl.OpenCLCEmitter;
import com.ishland.c2me.opts.dfc.common.gen.opencl.OpenCLCGenData;

import java.lang.reflect.Field;
import java.util.Map;

public final class LithostitchedOpenCLCompatRegistrar027 {
    private static boolean registered;

    private LithostitchedOpenCLCompatRegistrar027() {
    }

    public static synchronized void register() throws ReflectiveOperationException {
        if (registered) return;
        Class.forName(OpenCLCGenRegistry.class.getName(), true,
                LithostitchedOpenCLCompatRegistrar027.class.getClassLoader());
        CodeGenRegistry<OpenCLCEmitter<? extends com.ishland.c2me.opts.dfc.common.ast.AstNode>> registry =
                OpenCLCGenData.REGISTRY;
        try {
            registry.registerExactMatch(GenericFastNoiseNode.class,
                    GenericFastNoiseNodeOpenCLCEmitter.INSTANCE);
        } catch (IllegalStateException | IllegalArgumentException frozenOrDuplicate) {
            Field field = CodeGenRegistry.class.getDeclaredField("exactMatches");
            field.setAccessible(true);
            @SuppressWarnings("rawtypes") Map map = (Map) field.get(registry);
            if (!map.containsKey(GenericFastNoiseNode.class)) {
                map.put(GenericFastNoiseNode.class, GenericFastNoiseNodeOpenCLCEmitter.INSTANCE);
            }
        }
        registered = true;
        System.out.println("[Lithostitched C2ME OpenCL Compat] Registered C2ME 0.27 GenericFastNoiseNode emitter.");
    }
}
