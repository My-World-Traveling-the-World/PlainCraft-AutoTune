package local.plaincraftautotune.mixin;

import dev.engine_room.flywheel.api.backend.Backend;
import dev.engine_room.flywheel.lib.util.ShadersModHelper;
import java.util.ArrayList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** DEFAULT 每次重载按优先级选可用后端。玩家指定的后端由 Flywheel 自行验证。 */
@Pseudo
@Mixin(targets = "dev.engine_room.flywheel.impl.BackendManagerImpl", remap = false)
abstract class FlywheelBackendMixin {
    @ModifyVariable(method = "defaultBackend", at = @At("STORE"), ordinal = 0)
    private static ArrayList<Backend> plaincraft$shaderBackends(ArrayList<Backend> candidates) {
        // backendsByPriority 每次返回独立列表，关闭光影后仍可使用 indirect。
        if (ShadersModHelper.isShaderPackInUse()) {
            candidates.removeIf(backend -> !backend.isSupported());
        }
        return candidates;
    }
}
