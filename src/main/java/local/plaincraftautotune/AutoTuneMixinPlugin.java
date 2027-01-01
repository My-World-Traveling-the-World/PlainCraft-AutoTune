package local.plaincraftautotune;

import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class AutoTuneMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.endsWith(".FlywheelBackendMixin")) {
            return hasVersion("flywheel", "1.0.4+1.21.1");
        }
        if (mixinClassName.endsWith(".IrisBlockMapMixin")) {
            return hasVersion("minecraft", "1.21.1") && hasVersion("iris", "1.8.14-beta.1+mc1.21.1");
        }
        if (mixinClassName.endsWith(".PapiClientWorldMixin") || mixinClassName.endsWith(".PapiClientFieldsMixin")) {
            return hasVersion("minecraft", "1.21.1") && hasVersion("papi", "1.3.0");
        }
        if (mixinClassName.endsWith(".SwingingLanternRendererMixin")) {
            return hasVersion("swinginglanterns", "1.21.1-1.5.0") && hasVersion("flywheel", "1.0.4+1.21.1");
        }
        if (mixinClassName.endsWith(".SmallShipsTextureMixin")) {
            return hasVersion("minecraft", "1.21.1") && hasVersion("smallships", "2.0.0-b2.1")
                    && FabricLoader.getInstance().isModLoaded("natures_spirit");
        }
        if (!mixinClassName.startsWith("local.plaincraftautotune.mixin.civil.")) return true;
        return hasVersion("civil", "2.0.0-release") && hasVersion("minecraft", "1.21.1");
    }

    private static boolean hasVersion(String modId, String version) {
        return FabricLoader.getInstance().getModContainer(modId)
                .map(mod -> version.equals(mod.getMetadata().getVersion().getFriendlyString()))
                .orElse(false);
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> ownTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode type, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode type, String mixin, IMixinInfo info) {}
}
