package local.plaincraftautotune.mixin.civil;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import local.plaincraftautotune.CivilKeepAliveBox;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntitySectionStorage.class)
public abstract class EntitySectionStorageMixin<T extends EntityAccess> {
    @Shadow @Final private LongSortedSet sectionIds;

    @WrapWithCondition(
            method = "getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;"
                    + "Lnet/minecraft/world/phys/AABB;Lnet/minecraft/util/AbortableIterationConsumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/entity/EntitySectionStorage;"
                    + "forEachAccessibleNonEmptySection(Lnet/minecraft/world/phys/AABB;"
                    + "Lnet/minecraft/util/AbortableIterationConsumer;)V"))
    private boolean plaincraft$visitKeepAliveSections(
            EntitySectionStorage<T> storage, AABB box, AbortableIterationConsumer<EntitySection<T>> consumer) {
        if (!(box instanceof CivilKeepAliveBox keepAlive)) return true;
        keepAlive.visitSections(storage, sectionIds, consumer);
        return false;
    }
}
