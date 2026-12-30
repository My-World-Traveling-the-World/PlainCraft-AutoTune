package local.plaincraftautotune;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.common.collect.ImmutableTable;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import local.plaincraftautotune.mixin.WorldEditStateTableMixin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

class WorldEditStateTableTest {
    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 80, 324, 1023, 1024, 14448})
    void onlyFirstPopulationOfMultiCellTablesIsDeferred(int count) throws ReflectiveOperationException {
        var mixin = new WorldEditStateTableMixin() {};
        var inject = WorldEditStateTableMixin.class.getDeclaredMethod(
                "plaincraft$deferStateTable", Map.class, CallbackInfo.class);
        var states = WorldEditStateTableMixin.class.getDeclaredField("states");
        inject.setAccessible(true);
        states.setAccessible(true);
        var rows = new HashMap<Integer, Integer>();
        for (int i = 0; i < count; i++) rows.put(i, i);
        var first = new CallbackInfo("populate", true);
        inject.invoke(mixin, rows, first);
        if (count <= 2) {
            assertFalse(first.isCancelled());
            assertNull(states.get(mixin));
            return;
        }

        assertTrue(first.isCancelled());
        var pending = assertInstanceOf(DeferredStateTable.class, states.get(mixin));
        var reentry = new CallbackInfo("populate", true);
        inject.invoke(mixin, rows, reentry);
        assertFalse(reentry.isCancelled());
        assertSame(pending, states.get(mixin));
    }

    @Test
    void concurrentFirstUseSharesTheCompleteNativeTable() {
        var calls = new AtomicInteger();
        var nativeTable = ImmutableTable.builder()
                .put("facing", "north", new Object())
                .put("facing", "east", new Object())
                .put("waterlogged", true, new Object())
                .build();
        var deferred = new DeferredStateTable(() -> {
            calls.incrementAndGet();
            return nativeTable;
        });
        assertEquals(0, calls.get());
        IntStream.range(0, 512).parallel().forEach(i -> {
            assertSame(nativeTable.get("facing", "east"), deferred.get("facing", "east"));
            assertNull(deferred.get("facing", "invalid"));
        });
        assertEquals(nativeTable.cellSet(), deferred.cellSet());
        assertEquals(nativeTable.rowMap(), deferred.rowMap());
        assertEquals(nativeTable.columnMap(), deferred.columnMap());
        assertEquals(1, calls.get());
    }
}
