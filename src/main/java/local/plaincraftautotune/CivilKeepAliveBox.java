package local.plaincraftautotune;

import it.unimi.dsi.fastutil.longs.LongSortedSet;
import net.minecraft.core.SectionPos;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.phys.AABB;

/** 只标记 Civil 的全世界查询，实际实体相交测试仍使用原来的六个边界。 */
public final class CivilKeepAliveBox extends AABB {
    public CivilKeepAliveBox(AABB box) {
        super(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
    }

    public <T extends EntityAccess> void visitSections(
            EntitySectionStorage<T> storage, LongSortedSet sectionIds,
            AbortableIterationConsumer<EntitySection<T>> consumer) {
        // 1.21.1 EntitySectionStorage.forEachAccessibleNonEmptySection 的候选范围。
        int firstX = SectionPos.posToSectionCoord(minX - 2);
        int lastX = SectionPos.posToSectionCoord(maxX + 2);
        int firstY = SectionPos.posToSectionCoord(minY - 4);
        int lastY = SectionPos.posToSectionCoord(maxY);
        int firstZ = SectionPos.posToSectionCoord(minZ - 2);
        int lastZ = SectionPos.posToSectionCoord(maxZ + 2);

        // X 占 section 键的有符号高 22 位，每列的尾端恰为下一列的起点。
        // Civil 的 ±3000 万格在编码范围内，合并相邻区间可保持原版访问顺序。
        long start = SectionPos.asLong(firstX, 0, 0);
        long end = SectionPos.asLong(lastX, -1, -1) + 1;
        var ids = sectionIds.subSet(start, end).iterator();
        while (ids.hasNext()) {
            long id = ids.nextLong();
            int y = SectionPos.y(id);
            int z = SectionPos.z(id);
            if (y < firstY || y > lastY || z < firstZ || z > lastZ) continue;
            EntitySection<T> section = storage.getSection(id);
            if (section == null || section.isEmpty() || !section.getStatus().isAccessible()) continue;
            if (consumer.accept(section).shouldAbort()) return;
        }
    }
}
