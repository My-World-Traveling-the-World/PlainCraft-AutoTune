package local.plaincraftautotune.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import local.plaincraftautotune.PlainCraftAutoTune;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "me.cortex.voxy.client.config.VoxyConfigMenu", remap = false)
abstract class VoxySliderMixin {
    // Voxy 0.2.15's logarithmic notch 43 gives 72.514, shown as 73.
    // The formatter and setter use the same conversion, so 72 round-trips.
    @ModifyReturnValue(method = "ln2subDiv(I)F", at = @At("RETURN"))
    private static float plaincraft$packDefault(float size) {
        float baseline = PlainCraftAutoTune.DEFAULT_VOXY_SUBDIVISION;
        return Math.abs(size - baseline) < 1.0f ? baseline : size;
    }
}
