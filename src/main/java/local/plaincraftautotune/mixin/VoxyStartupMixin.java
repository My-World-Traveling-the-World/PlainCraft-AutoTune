package local.plaincraftautotune.mixin;

import local.plaincraftautotune.HardwareCompatibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.cortex.voxy.client.VoxyClient", remap = false)
abstract class VoxyStartupMixin {
    @Inject(method = "initVoxyClient()V", at = @At("HEAD"), cancellable = true)
    private static void plaincraft$skipUnsupportedRenderer(CallbackInfo ci) {
        // 不注册实例工厂，Voxy 自身的 isAvailable() 和配置读取即走不可用路径。
        if (HardwareCompatibility.skipVoxy()) ci.cancel();
    }
}
