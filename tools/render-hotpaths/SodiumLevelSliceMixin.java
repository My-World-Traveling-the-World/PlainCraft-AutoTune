package dev.rilith.swinginglanterns.mixin.client.sodium;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.rilith.swinginglanterns.client.util.ClientLanternChainHelper;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.LevelSlice", remap = false)
public class SodiumLevelSliceMixin {
    // Sodium 0.8.13 的 method_8320(BlockPos) 直接委托给这个方法。
    @ModifyReturnValue(method = "getBlockState(III)Lnet/minecraft/class_2680;",
            at = @At("RETURN"), require = 2, allow = 2)
    private class_2680 swinginglanterns$hideChain(class_2680 state, int x, int y, int z) {
        if (!LanternChainHelper.isChainSwingEnabled() || !LanternChainHelper.isVerticalChain(state)) {
            return state;
        }
        // 仅竖直锁链需要坐标。原辅助方法处理缓存、挂灯判定和递归保护。
        if (ClientLanternChainHelper.shouldHideChain((class_1922) this, new class_2338(x, y, z), state)) {
            return class_2246.field_10124.method_9564();
        }
        return state;
    }
}
