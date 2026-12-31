package com.example.opticore.mixin.sodium;

import com.example.opticore.chunk.SmartLeafCuller;
import net.caffeinemc.mods.sodium.client.render.frapi.render.AbstractBlockRenderContext;
import net.minecraft.class_1087;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sodium 0.8.13 的 prepare() 已将当前区块视图存入 level，renderModel 的首参是模型。 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", remap = false)
abstract class MixinSodiumBlockRenderer extends AbstractBlockRenderContext {
    @Inject(method = "renderModel(Lnet/minecraft/class_1087;Lnet/minecraft/class_2680;Lnet/minecraft/class_2338;Lnet/minecraft/class_2338;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void opticore$cullInnerLeaves(class_1087 model, class_2680 state, class_2338 pos,
            class_2338 origin, CallbackInfo callback) {
        if (level != null && state.method_26204().method_9539().contains("leaves")
                && !SmartLeafCuller.shouldRenderLeaf(state, level, pos)) {
            callback.cancel();
        }
    }
}
