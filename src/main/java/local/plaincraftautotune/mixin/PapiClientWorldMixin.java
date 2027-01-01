package local.plaincraftautotune.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** PAPI 1.3.0 在每次 tick 查询开发环境的类名，Fabric 正式包会反复查找所有 JAR。 */
@Pseudo
@Mixin(targets = "com.dipilodopilasaurus.putapluginit.leaks.MinecraftClientMitigations", remap = false)
abstract class PapiClientWorldMixin {
    @Inject(method = "tryHasClientWorld()Z", at = @At("HEAD"), cancellable = true)
    private static void plaincraft$hasClientWorld(CallbackInfoReturnable<Boolean> result) {
        Minecraft client = Minecraft.getInstance();
        result.setReturnValue(client != null && client.level != null);
    }
}
