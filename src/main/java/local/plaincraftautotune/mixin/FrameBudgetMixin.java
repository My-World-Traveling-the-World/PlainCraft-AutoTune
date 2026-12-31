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
        FrameBudget.frame(client.level != null, client.isPaused() || !client.isWindowActive(),
                client.options.framerateLimit().get());
    }
}
