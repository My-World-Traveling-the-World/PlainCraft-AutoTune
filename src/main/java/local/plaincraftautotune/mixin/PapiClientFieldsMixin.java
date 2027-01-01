package local.plaincraftautotune.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 直接读取当前玩家和世界。重生、维度切换和卸载事件仍由 PAPI 比较身份后派发。 */
@Pseudo
@Mixin(targets = "com.dipilodopilasaurus.putapluginit.modfix.ModFixReflection", remap = false)
abstract class PapiClientFieldsMixin {
    @Inject(method = "minecraft()Ljava/lang/Object;", at = @At("HEAD"), cancellable = true)
    private static void plaincraft$client(CallbackInfoReturnable<Object> result) {
        result.setReturnValue(Minecraft.getInstance());
    }

    @Inject(method = "firstFieldOfType", at = @At("HEAD"), cancellable = true)
    private static void plaincraft$clientField(Object owner, String typeName, CallbackInfoReturnable<Object> result) {
        if (owner instanceof Minecraft client) {
            switch (typeName) {
                case "net.minecraft.client.player.LocalPlayer" -> result.setReturnValue(client.player);
                case "net.minecraft.client.multiplayer.ClientLevel" -> result.setReturnValue(client.level);
            }
        }
    }
}
