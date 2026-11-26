package local.lsc2meopencl;

import com.ishland.c2me.opts.accel.opencl.common.compiler.OpenCLCGenRegistry;
import com.ishland.c2me.opts.dfc.common.ast.misc.DelegateNode;
import com.ishland.c2me.opts.dfc.common.gen.CodeGenRegistry;
import com.ishland.c2me.opts.dfc.common.gen.opencl.OpenCLCEmitter;
import com.ishland.c2me.opts.dfc.common.gen.opencl.OpenCLCGenData;
import java.lang.reflect.Field;
import java.util.Map;

// 从本项目已部署的 0.1.1 产物恢复旧 DelegateNode 路径，保留其生成规则。
public final class LithostitchedOpenCLCompatRegistrar {
    private static boolean registered;

    private LithostitchedOpenCLCompatRegistrar() {
    }

    public static synchronized void register() throws ReflectiveOperationException {
        if (registered) {
            return;
        }
        Class.forName(OpenCLCGenRegistry.class.getName(), true, LithostitchedOpenCLCompatRegistrar.class.getClassLoader());
        CodeGenRegistry codeGenRegistry = OpenCLCGenData.REGISTRY;
        Field field = CodeGenRegistry.class.getDeclaredField("exactMatches");
        field.setAccessible(true);
        Map map = (Map)field.get(codeGenRegistry);
        OpenCLCEmitter openCLCEmitter = (OpenCLCEmitter)map.get(DelegateNode.class);
        OpenCLCEmitter openCLCEmitter2 = (astNode, openCLCGenFunctionContext, string) -> {
            DelegateNode delegateNode = (DelegateNode)astNode;
            String string2 = LithostitchedFastNoiseEmitter.tryEmit(delegateNode, openCLCGenFunctionContext);
            if (string2 != null) {
                return string2;
            }
            if (openCLCEmitter != null) {
                return openCLCEmitter.doCLGen(astNode, openCLCGenFunctionContext, string);
            }
            throw new UnsupportedOperationException("Unsupported density function type: " + String.valueOf(delegateNode.getDelegate().getClass()));
        };
        map.put(DelegateNode.class, openCLCEmitter2);
        registered = true;
        System.out.println("[Lithostitched C2ME OpenCL Compat] Registered DelegateNode OpenCL emitter override.");
    }
}
