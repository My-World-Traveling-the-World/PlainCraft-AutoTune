package local.plaincraftautotune.mixin;

import local.plaincraftautotune.HardwareCompatibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.config.IrisConfig", remap = false)
abstract class IrisShadersMixin {
    @Inject(method = "areShadersEnabled()Z", at = @At("HEAD"), cancellable = true)
    private void plaincraft$skipUnsupportedShaders(CallbackInfoReturnable<Boolean> cir) {
        // Iris 序列化时读取原字段，保留玩家选择的开关与光影包。
        if (HardwareCompatibility.skipShaders()) cir.setReturnValue(false);
    }
}
