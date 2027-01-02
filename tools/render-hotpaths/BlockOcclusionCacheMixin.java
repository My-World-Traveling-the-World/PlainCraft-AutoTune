package com.sumirelabs.sodiumleafculling.mixins;

import com.sumirelabs.sodiumleafculling.LeafCulling;
import com.sumirelabs.sodiumleafculling.LeafCullingQuality;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockOcclusionCache;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2397;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = BlockOcclusionCache.class, priority = 100, remap = false)
public class BlockOcclusionCacheMixin {
    @Shadow @Final private class_2338.class_2339 cachedPositionObject;

    // Sodium 0.8.13 已将邻居位置写进 cachedPositionObject。此调用返回 true 时直接跳到 return false。
    @Redirect(method = "shouldDrawSide(Lnet/minecraft/class_2680;Lnet/minecraft/class_1922;"
            + "Lnet/minecraft/class_2338;Lnet/minecraft/class_2350;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/class_2680;"
                    + "method_26187(Lnet/minecraft/class_2680;Lnet/minecraft/class_2350;)Z"),
            require = 1, allow = 1)
    private boolean seleafculling$skipFace(class_2680 receiver, class_2680 otherState, class_2350 direction,
            class_2680 selfState, class_1922 view, class_2338 selfPos, class_2350 facing) {
        return seleafculling$shouldCull(selfState, view, selfPos, facing, cachedPositionObject, otherState)
                || receiver.method_26187(otherState, direction);
    }

    @Unique
    private static boolean seleafculling$shouldCull(class_2680 selfState, class_1922 view,
            class_2338 selfPos, class_2350 facing, class_2338.class_2339 otherPos, class_2680 otherState) {
        if (!(selfState.method_26204() instanceof class_2397)) {
            return otherState.method_26204() instanceof class_2397 && LeafCulling.canCullAdjacentBlocks()
                    && LeafCulling.shouldCullAdjacentBlockFace(view, selfPos, selfState,
                            otherPos.method_10263(), otherPos.method_10264(), otherPos.method_10260());
        }
        if (LeafCulling.isDistant(selfPos)) {
            return LeafCulling.shouldCullDistantSide(view, selfPos, otherPos, otherState);
        }
        LeafCullingQuality quality = LeafCulling.getQuality();
        if (quality == LeafCullingQuality.HOLLOW && LeafCulling.shouldCullSide(view, selfPos, facing, 2)) {
            return true;
        }
        return otherState.method_26204() instanceof class_2397 && quality.isSolid()
                && LeafCulling.surroundedByLeaves(view, otherPos, quality);
    }
}
