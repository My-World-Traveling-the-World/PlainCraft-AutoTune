package local.plaincraftautotune;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.ForwardingTable;
import com.google.common.collect.Table;

/** 多线程第一次切换同一状态时只构建一次。成功后释放捕获的整张状态映射。 */
public final class DeferredStateTable extends ForwardingTable<Object, Object, Object> {
    private final Supplier<Table<Object, Object, Object>> load;

    public DeferredStateTable(Supplier<Table<Object, Object, Object>> load) {
        this.load = Suppliers.memoize(load);
    }

    @Override
    protected Table<Object, Object, Object> delegate() {
        return load.get();
    }
}
