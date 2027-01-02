import com.llamalad7.mixinextras.MixinExtrasBootstrap;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.impl.launch.FabricLauncherBase;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.jar.Manifest;

/** Exercise the two real Sodium classes with Fabric's transformer, without loading any game classes. */
public final class VerifyMixins extends FabricLauncherBase {
    public static void main(String[] args) throws Exception {
        VerifyMixins probe = new VerifyMixins();
        setProperties(new HashMap<>());
        MixinBootstrap.init();
        MixinExtrasBootstrap.init();
        Mixins.addConfiguration("swinginglanterns.sodium.mixins.json");
        Mixins.addConfiguration("mixins.sodiumleafculling.json");
        finishMixinBootstrapping();

        String base = "net.caffeinemc.mods.sodium.client.";
        ClassNode slice = probe.transform(base + "world.LevelSlice");
        ClassNode occlusion = probe.transform(base + "render.chunk.compile.pipeline.BlockOcclusionCache");
        checkCalls(slice, "getBlockState", "swinginglanterns$hideChain", 2);
        checkCalls(slice, "method_8320", "getBlockState", 1);
        checkCalls(slice, "method_8320", "swinginglanterns$hideChain", 0);
        checkCalls(occlusion, "shouldDrawSide", "seleafculling$skipFace", 1);
        checkCalls(occlusion, "shouldDrawSide", "shouldSkipRender", 1);
        checkCalls(occlusion, "seleafculling$skipFace", "method_26187", 1);
        checkCalls(occlusion, "seleafculling$skipFace", "seleafculling$shouldCull", 1);
        checkCalls(slice, "swinginglanterns$hideChain", "isVerticalChain", 1);
        checkCalls(slice, "swinginglanterns$hideChain", "shouldHideChain", 1);
        System.out.println("Both mixins applied and all call-site checks passed.");
    }

    private ClassNode transform(String name) throws IOException {
        MixinEnvironment env = MixinEnvironment.getCurrentEnvironment();
        IMixinTransformer transformer = (IMixinTransformer) env.getActiveTransformer();
        byte[] transformed = transformer.transformClass(env, name, getClassByteArray(name, false));
        ClassNode node = new ClassNode();
        new ClassReader(transformed).accept(node, 0);
        for (MethodNode method : node.methods) {
            for (var instruction : method.instructions) {
                if (instruction instanceof TypeInsnNode insn && insn.desc.endsWith("/CallbackInfoReturnable")) {
                    throw new AssertionError("callback in " + node.name + "." + method.name);
                }
            }
        }
        return node;
    }

    private static void checkCalls(ClassNode node, String method, String callee, int expected) {
        MethodNode body = node.methods.stream().filter(m -> m.name.endsWith(method)).findFirst().orElseThrow();
        int count = 0;
        for (var instruction : body.instructions) {
            if (instruction instanceof MethodInsnNode call && call.name.endsWith(callee)) {
                count++;
            }
        }
        if (count != expected) {
            throw new AssertionError(method + " -> " + callee + ": expected " + expected + ", got " + count);
        }
    }

    public EnvType getEnvironmentType() { return EnvType.CLIENT; }
    public boolean isClassLoaded(String name) { return false; }
    public ClassLoader getTargetClassLoader() { return getClass().getClassLoader(); }
    public InputStream getResourceAsStream(String name) { return getTargetClassLoader().getResourceAsStream(name); }
    public byte[] getClassByteArray(String name, boolean transformed) throws IOException {
        try (InputStream in = getResourceAsStream(name.replace('.', '/') + ".class")) {
            return in == null ? null : in.readAllBytes();
        }
    }
    public void addToClassPath(Path path, String... prefixes) { throw new UnsupportedOperationException(); }
    public void setAllowedPrefixes(Path path, String... prefixes) { throw new UnsupportedOperationException(); }
    public void setValidParentClassPath(Collection<Path> paths) { throw new UnsupportedOperationException(); }
    public Class<?> loadIntoTarget(String name) { throw new UnsupportedOperationException(); }
    public Manifest getManifest(Path path) { throw new UnsupportedOperationException(); }
    public String getEntrypoint() { throw new UnsupportedOperationException(); }
    public List<Path> getClassPath() { return List.of(); }
}
