package local.plaincraftautotune.mixin;

import local.plaincraftautotune.FrameBudget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "local.plaincraft.hyperspeed.CruiseVoxySubdivisionController", remap = false)
abstract class HyperSpeedCruiseMixin {
    @Inject(method = "engage()V", at = @At("HEAD"))
    private static void plaincraft$beginCruise(CallbackInfo ci) {
        FrameBudget.beginCruise();
    }
}
