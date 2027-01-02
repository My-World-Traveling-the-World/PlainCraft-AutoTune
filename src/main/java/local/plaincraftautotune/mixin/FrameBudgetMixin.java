package local.plaincraftautotune.mixin;

import local.plaincraftautotune.FrameBudget;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class FrameBudgetMixin {
    @Inject(method = "runTick", at = @At("HEAD"))
    private void plaincraft$measureFrame(boolean renderLevel, CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        var camera = client.getCameraEntity();
        boolean localServer = client.getSingleplayerServer() != null;
        boolean idle = client.isPaused() || !client.isWindowActive();
        int fpsLimit = client.options.framerateLimit().get();
        if (client.level == null || camera == null) {
            FrameBudget.frame(client.level != null, localServer, idle, fpsLimit);
            return;
        }
        FrameBudget.frame(true, localServer, idle, fpsLimit, client.level.dimension(),
                camera.getX(), camera.getY(), camera.getZ());
    }
}
