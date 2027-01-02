package local.plaincraftautotune.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import local.plaincraftautotune.FrameBudget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

// Both reads supply the same linear size before Voxy squares it.
@Pseudo
@Mixin(targets = "me.cortex.voxy.client.core.rendering.hierachical.HierarchicalOcclusionTraverser",
        priority = 1100, remap = false)
abstract class VoxySubdivisionMixin {
    @ModifyExpressionValue(method = "uploadUniform", at = @At(value = "FIELD",
            target = "Lme/cortex/voxy/client/config/VoxyConfig;subDivisionSize:F"), remap = false)
    private float plaincraft$adaptiveSubdivision(float configured) {
        return FrameBudget.voxySubdivision(configured);
    }
}
