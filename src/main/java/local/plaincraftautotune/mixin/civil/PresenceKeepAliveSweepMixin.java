package local.plaincraftautotune.mixin.civil;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import local.plaincraftautotune.CivilKeepAliveBox;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "civil.civilization.cache.PresenceKeepAliveSweep", remap = false)
public abstract class PresenceKeepAliveSweepMixin {
    @ModifyReturnValue(method = "fullWorldAabb", at = @At("RETURN"), remap = false)
    private static AABB plaincraft$markKeepAliveQuery(AABB box) {
        return new CivilKeepAliveBox(box);
    }
}
