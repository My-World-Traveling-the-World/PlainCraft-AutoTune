package local.plaincraftautotune.mixin;

import java.util.Properties;
import local.plaincraftautotune.IrisBlockMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.shaderpack.IdMap", remap = false)
abstract class IrisBlockMapMixin {
    @ModifyVariable(method = "parseBlockMap", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static Properties plaincraft$matchBlockStates(Properties mappings) {
        IrisBlockMap.adapt(mappings, (name, property) -> BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.parse(name))
                .map(block -> block.getStateDefinition().getProperty(property) == null)
                .orElse(false));
        return mappings;
    }
}
