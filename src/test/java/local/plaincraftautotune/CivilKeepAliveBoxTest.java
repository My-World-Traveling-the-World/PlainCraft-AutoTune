package local.plaincraftautotune;

import static net.minecraft.util.AbortableIterationConsumer.Continuation.ABORT;
import static net.minecraft.util.AbortableIterationConsumer.forConsumer;
import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.level.entity.Visibility;
import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.Test;

class CivilKeepAliveBoxTest {
    private final EntitySectionStorage<EntityAccess> storage =
            new EntitySectionStorage<>(EntityAccess.class, chunk -> Visibility.TRACKED);
    private final LongAVLTreeSet ids = new LongAVLTreeSet();
    private final EntityAccess entity = (EntityAccess) Proxy.newProxyInstance(
            EntityAccess.class.getClassLoader(), new Class<?>[]{EntityAccess.class},
            (proxy, method, args) -> { throw new AssertionError(method.getName()); });

    private EntitySection<EntityAccess> add(int x, int y, int z) {
        long id = SectionPos.asLong(x, y, z);
        ids.add(id);
        var section = storage.getOrCreateSection(id);
        section.add(entity);
        return section;
    }

    @Test
    void matchesVanillaAtWorldEdgesAndAcrossSignedCoordinates() {
        var world = new AABB(-30_000_000, -64, -30_000_000, 30_000_000, 319, 30_000_000);
        add(-1_875_002, 0, 0);
        add(-1_875_001, -5, -1_875_001);
        add(-1, 0, 0).updateChunkStatus(Visibility.HIDDEN);
        add(-1, -4, 0);
        ids.add(SectionPos.asLong(0, 0, 0));
        storage.getOrCreateSection(SectionPos.asLong(0, 0, 0));
        add(0, -1, -1);
        add(0, 1, -1);
        add(0, -6, 0);
        add(0, 20, 0);
        add(0, 0, -1_875_002);
        add(0, 0, 1_875_001);
        add(1_875_000, 19, 1_875_000).updateChunkStatus(Visibility.TICKING);
        add(1_875_001, 0, 0);

        var expected = new ArrayList<EntitySection<EntityAccess>>();
        storage.forEachAccessibleNonEmptySection(world, forConsumer(expected::add));
        var actual = new ArrayList<EntitySection<EntityAccess>>();
        var box = new CivilKeepAliveBox(world);
        assertEquals(world, box);
        box.visitSections(storage, ids, forConsumer(actual::add));
        assertEquals(5, expected.size());
        assertEquals(expected, actual);
    }

    @Test
    void usesOneRangeAndHonorsAbort() {
        var box = new CivilKeepAliveBox(new AABB(-30_000_000, -128, -30_000_000, 30_000_000, 2047, 30_000_000));
        var first = add(-7, 0, 0);
        add(5, 0, 0);
        var counted = new LongAVLTreeSet(ids) {
            int ranges;

            @Override
            public LongSortedSet subSet(long start, long end) {
                ranges++;
                return super.subSet(start, end);
            }
        };
        var actual = new ArrayList<EntitySection<EntityAccess>>();
        box.visitSections(storage, counted, section -> {
            actual.add(section);
            return ABORT;
        });
        assertEquals(List.of(first), actual);
        assertEquals(1, counted.ranges);
    }
}
