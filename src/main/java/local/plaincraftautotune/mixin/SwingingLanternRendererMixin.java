package local.plaincraftautotune.mixin;

import dev.engine_room.flywheel.lib.util.ShadersModHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 彩色光照需要缩至 0.0001 倍的静止灯笼。关闭光影时只提交后续的可见灯笼与吊链。 */
@Pseudo
@Mixin(targets = "dev.rilith.swinginglanterns.client.render.SwingingLanternRenderer", remap = false)
abstract class SwingingLanternRendererMixin {
    @Inject(method = "renderStaticLanternMicroscopically", at = @At("HEAD"), cancellable = true)
    private void plaincraft$skipUnlitProxy(CallbackInfo callback) {
        if (!ShadersModHelper.isShaderPackInUse()) callback.cancel();
    }
}
