package local.lsc2meopencl;

import net.fabricmc.api.ModInitializer;

public final class LithostitchedOpenCLCompat implements ModInitializer {
    public void onInitialize() {
        try {
            LithostitchedOpenCLCompatRegistrar027.register();
            // Keep the pre-0.27 DelegateNode compatibility path for Tectonic wrappers.
            LithostitchedOpenCLCompatRegistrar.register();
        } catch (Throwable throwable) {
            System.out.println("[Lithostitched C2ME OpenCL Compat] C2ME 0.27 GenericFastNoiseNode registration failed.");
            throwable.printStackTrace(System.out);
        }
    }
}
