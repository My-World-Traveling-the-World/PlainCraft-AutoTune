package local.plaincraftautotune.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** 构建船型贴图表时只补缺图。实体逐帧渲染仍直接查询 Small Ships 自己的表。 */
@Pseudo
@Mixin(targets = "com.talhanation.smallships.client.renderer.entity.ShipRenderer", remap = false)
abstract class SmallShipsTextureMixin {
    @ModifyReturnValue(method = "getTextureLocation(Lnet/minecraft/class_1690$class_1692;)Lnet/minecraft/class_2960;",
            at = @At("RETURN"), remap = false)
    private ResourceLocation plaincraft$shipTexture(ResourceLocation original) {
        String prefix = "textures/entity/ship/natures_spirit_";
        String path = original.getPath();
        if (!original.getNamespace().equals("smallships") || !path.startsWith(prefix) || !path.endsWith(".png")) {
            return original;
        }
        // 与整合包的船只物品别名共用同一组近色木材。专属资源优先，包括玩家的覆盖包。
        String fallback = switch (path.substring(prefix.length(), path.length() - 4)) {
            case "aspen" -> "bamboo";
            case "cedar" -> "mangrove";
            case "coconut", "wisteria" -> "birch";
            case "cypress" -> "jungle";
            case "fir", "joshua", "larch", "mahogany", "olive", "redwood", "sugi", "willow" -> "dark_oak";
            case "ghaf", "saxaul" -> "spruce";
            case "maple" -> "oak";
            case "palo_verde" -> "acacia";
            default -> null;
        };
        if (fallback == null || Minecraft.getInstance().getResourceManager().getResource(original).isPresent()) {
            return original;
        }
        return original.withPath("textures/entity/ship/" + fallback + ".png");
    }
}
