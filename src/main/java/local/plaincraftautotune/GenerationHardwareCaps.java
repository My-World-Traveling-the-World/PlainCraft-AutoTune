/*
 * Decompiled with CFR 0.152.
 */
package local.plaincraftautotune;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class GenerationHardwareCaps {
    private static final int LEGACY_VRAM_LIMIT_MIB = 3072;
    private static final int UNRESTRICTED_VRAM_LIMIT_MIB = 12288;
    private static final int TIER_LEGACY = 0;
    private static final int TIER_LIMITED = 1;
    private static final int TIER_UNRESTRICTED = 2;

    private GenerationHardwareCaps() {
    }

    public static int capChunky(int n, Object object) {
        return Math.min(n, GenerationHardwareCaps.chunkyHardLimit(object));
    }

    public static int capC2me(int n, Object object) {
        if (GenerationHardwareCaps.readIntegratedGpu(object) || GenerationHardwareCaps.readGpuVram(object) <= 0) {
            return Math.min(n, 4);
        }
        return switch (GenerationHardwareCaps.generationTier(object)) {
            case 0, 1 -> Math.min(n, 6);
            default -> n;
        };
    }

    public static int capOpenCl(int n, Object object) {
        if (GenerationHardwareCaps.readIntegratedGpu(object) || GenerationHardwareCaps.readGpuVram(object) <= 0) {
            return Math.max(1, Math.min(n, 4));
        }
        return switch (GenerationHardwareCaps.generationTier(object)) {
            case 0 -> 6;
            case 1 -> Math.max(1, Math.min(n, 6));
            default -> n;
        };
    }

    public static int capAutoGen(int n, Object object, boolean bl) {
        if (GenerationHardwareCaps.readIntegratedGpu(object) || GenerationHardwareCaps.readGpuVram(object) <= 0) {
            return Math.min(n, 4);
        }
        return switch (GenerationHardwareCaps.generationTier(object)) {
            case 0 -> Math.min(n, 6);
            case 1 -> n;
            default -> n;
        };
    }

    public static Object capPerformancePlan(Object object, Object object2) {
        int n = GenerationHardwareCaps.generationTier(object2);
        if (n == 2) {
            return object;
        }
        try {
            // 2026-11-05：n2 原来是「只在三元的一个分支里赋值」（bl ? 4 : (n2 = ...)），
            // 而第 76 行无条件用它做 Math.min(startupWorkingCount, n2) ⇒ 确定赋值错误（javac
            // 报「变量 n2 可能尚未初始化」）。这里把赋值提到三元外面，取值与原来完全一致。
            int n2 = n == 0 ? 6 : Integer.MAX_VALUE;
            int n3;
            Class<?> clazz = object.getClass();
            Constructor<?> constructor = GenerationHardwareCaps.findPlanConstructor(clazz);
            constructor.setAccessible(true);
            boolean bl = GenerationHardwareCaps.readIntegratedGpu(object2) || GenerationHardwareCaps.readGpuVram(object2) <= 0;
            int n4 = bl ? 4 : 6;
            int n5 = n3 = bl || n == 0 ? GenerationHardwareCaps.chunkyHardLimit(object2) : Integer.MAX_VALUE;
            int n6 = bl ? 4 : n2;
            int n7 = bl ? 4 : (n == 0 ? 6 : Integer.MAX_VALUE);
            int n8 = GenerationHardwareCaps.intField(clazz, object, "openClMaximum");
            int n9 = bl ? Math.max(1, Math.min(n8, 4)) : (n == 0 ? 6 : Math.max(1, Math.min(n8, 6)));
            int n10 = Math.min(Math.min(GenerationHardwareCaps.intField(clazz, object, "c2meParallelism"), n4), n9);
            int n11 = bl || n == 0 ? Math.min(GenerationHardwareCaps.intField(clazz, object, "openClInitial"), n9) : Math.min(2, n9);
            return constructor.newInstance(GenerationHardwareCaps.stringField(clazz, object, "effectivePregenerationMode"), GenerationHardwareCaps.stringField(clazz, object, "autoGenerationMode"), n10, n11, n9, Math.min(GenerationHardwareCaps.intField(clazz, object, "chunkyMinimum"), n3), Math.min(GenerationHardwareCaps.intField(clazz, object, "chunkyMaximum"), n3), Math.min(GenerationHardwareCaps.intField(clazz, object, "startupWorkingCount"), n2), Math.min(GenerationHardwareCaps.intField(clazz, object, "steadyWorkingCount"), n7), Math.min(GenerationHardwareCaps.intField(clazz, object, "teleportWorkingCount"), n3), GenerationHardwareCaps.intField(clazz, object, "voxyThreads"), GenerationHardwareCaps.intField(clazz, object, "voxyIngestParallelism"), GenerationHardwareCaps.intField(clazz, object, "voxyIngestServiceWeight"), GenerationHardwareCaps.intField(clazz, object, "voxySaveServiceWeight"), GenerationHardwareCaps.intField(clazz, object, "voxyBackpressureHigh"), GenerationHardwareCaps.intField(clazz, object, "voxyBackpressureResume"), GenerationHardwareCaps.intField(clazz, object, "voxyCacheSections"), GenerationHardwareCaps.intField(clazz, object, "voxyWorldGenQueue"), GenerationHardwareCaps.intField(clazz, object, "voxyWorldGenTasks"), GenerationHardwareCaps.intField(clazz, object, "targetFps"), GenerationHardwareCaps.intField(clazz, object, "preserveFpsPercent"), GenerationHardwareCaps.intField(clazz, object, "targetTickMillis"), GenerationHardwareCaps.intField(clazz, object, "criticalTickMillis"));
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            throw new IllegalStateException("Unable to apply the generation hardware performance cap", reflectiveOperationException);
        }
    }

    private static int generationTier(Object object) {
        int n = GenerationHardwareCaps.readGpuVram(object);
        int n2 = GenerationHardwareCaps.readGpuTier(object);
        if (GenerationHardwareCaps.readIntegratedGpu(object) || n <= 0 || n <= 3072 || n2 >= 0 && n2 <= 1) {
            return 0;
        }
        if (n < 12288 || n2 <= 2) {
            return 1;
        }
        return 2;
    }

    private static int chunkyHardLimit(Object object) {
        if (GenerationHardwareCaps.readIntegratedGpu(object) || GenerationHardwareCaps.readGpuVram(object) <= 0) {
            return 4;
        }
        return switch (GenerationHardwareCaps.generationTier(object)) {
            case 0 -> 6;
            case 1 -> Integer.MAX_VALUE;
            default -> Integer.MAX_VALUE;
        };
    }

    private static Constructor<?> findPlanConstructor(Class<?> clazz) {
        for (Constructor<?> constructor : clazz.getDeclaredConstructors()) {
            if (constructor.getParameterCount() != 23) continue;
            return constructor;
        }
        throw new IllegalStateException("PerformancePlan constructor shape changed");
    }

    private static int readGpuVram(Object object) {
        int n;
        Integer n2 = GenerationHardwareCaps.optionalIntField(object, "usableVramMb");
        if (n2 != null) {
            return n2;
        }
        Object object2 = GenerationHardwareCaps.optionalMethod(object, "bestGpuVramMb");
        if (object2 instanceof Number) {
            Number number = (Number)object2;
            n = number.intValue();
        } else {
            n = -1;
        }
        return n;
    }

    private static int readGpuTier(Object object) {
        int n;
        Integer n2 = GenerationHardwareCaps.optionalIntField(object, "gpuTier");
        if (n2 != null) {
            return n2;
        }
        Object object2 = GenerationHardwareCaps.optionalMethod(object, "bestGpuTier");
        if (object2 instanceof Number) {
            Number number = (Number)object2;
            n = number.intValue();
        } else {
            n = -1;
        }
        return n;
    }

    private static boolean readIntegratedGpu(Object object) {
        Boolean bl;
        Boolean bl2 = GenerationHardwareCaps.optionalBooleanField(object, "integratedGpu");
        if (bl2 != null) {
            return bl2;
        }
        Object object2 = GenerationHardwareCaps.optionalMethod(object, "bestGpuIntegrated");
        return object2 instanceof Boolean && (bl = (Boolean)object2) != false;
    }

    private static Object optionalMethod(Object object, String string) {
        try {
            Method method = object.getClass().getDeclaredMethod(string, new Class[0]);
            method.setAccessible(true);
            return method.invoke(object, new Object[0]);
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            return null;
        }
    }

    private static Boolean optionalBooleanField(Object object, String string) {
        try {
            Field field = object.getClass().getDeclaredField(string);
            field.setAccessible(true);
            return field.getBoolean(object);
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            return null;
        }
    }

    private static Integer optionalIntField(Object object, String string) {
        try {
            Field field = object.getClass().getDeclaredField(string);
            field.setAccessible(true);
            return field.getInt(object);
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            return null;
        }
    }

    private static String stringField(Class<?> clazz, Object object, String string) throws ReflectiveOperationException {
        Field field = clazz.getDeclaredField(string);
        field.setAccessible(true);
        return (String)field.get(object);
    }

    private static int intField(Class<?> clazz, Object object, String string) throws ReflectiveOperationException {
        Field field = clazz.getDeclaredField(string);
        field.setAccessible(true);
        return field.getInt(object);
    }
}

