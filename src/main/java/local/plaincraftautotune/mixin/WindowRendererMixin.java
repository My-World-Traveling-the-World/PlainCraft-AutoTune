package local.plaincraftautotune.mixin;

import com.mojang.blaze3d.platform.Window;
import local.plaincraftautotune.HardwareCompatibility;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLCapabilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
abstract class WindowRendererMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void plaincraft$checkRenderer(CallbackInfo ci) {
        if (!HardwareCompatibility.enabled()) return;
        // Window 构造完成时上下文已就绪，早于 Iris 和 Voxy 在 RenderSystem 的初始化。
        try {
            GLCapabilities caps = GL.getCapabilities();
            boolean voxy = caps.glDispatchComputeIndirect != 0 && caps.glMultiDrawElementsIndirectCountARB != 0;
            // 整合包的 Photon 包含 GLSL 4.30 程序。
            HardwareCompatibility.rendererReady(GL11.glGetString(GL11.GL_RENDERER), caps.OpenGL43, voxy);
        } catch (IllegalStateException | LinkageError failure) {
            System.err.println("[PlainCraft AutoTune] OpenGL probe unavailable: " + failure.getMessage());
            HardwareCompatibility.rendererReady(null, false, false);
        }
    }
}
