package local.plaincraftautotune.mixin;

import com.google.common.collect.Table;
import java.util.Map;
import local.plaincraftautotune.DeferredStateTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** WorldEdit 7.3.8 已枚举全部合法状态。首次切换属性时再建当前状态的跳转表。 */
@Pseudo
@Mixin(targets = "com.sk89q.worldedit.world.block.BlockState", remap = false)
public abstract class WorldEditStateTableMixin {
    @Shadow private Table<Object, Object, Object> states;
    @Shadow private void populate(Map<?, ?> lookup) { throw new AssertionError(); }

    @Inject(method = "populate(Ljava/util/Map;)V", at = @At("HEAD"), cancellable = true)
    private void plaincraft$deferStateTable(Map<?, ?> lookup, CallbackInfo callback) {
        // 单、双状态方块至多有一个跳转，Guava 已有空表和单元素表的专用实现。
        if (states != null || lookup.size() <= 2) return;
        // 再次进入时占位表已安装，原方法会用完整的不可变表替换它。
        states = new DeferredStateTable(() -> {
            populate(lookup);
            return states;
        });
        callback.cancel();
    }
}
