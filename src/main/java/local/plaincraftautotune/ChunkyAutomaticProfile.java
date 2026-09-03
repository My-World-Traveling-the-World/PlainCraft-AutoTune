/*
 * Decompiled with CFR 0.152.
 */
package local.plaincraftautotune;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChunkyAutomaticProfile {
    private static final String[] AUTOMATIC_INTEGER_KEYS = new String[]{"c2meParallelism", "openclTasksPerDevice", "chunkyMaxWorkingCount", "chunkyC2meParallelism", "chunkyOpenclTasksPerDevice", "chunkyAutoGenStartupWorkingCount", "chunkyAutoGenSteadyWorkingCount"};
    private static final Pattern EXPLICITLY_DISABLED = Pattern.compile("\\\"chunkyAutomaticProfileEnabled\\\"\\s*:\\s*false", 2);
    private static final AtomicBoolean LOGGED = new AtomicBoolean();

    private ChunkyAutomaticProfile() {
    }

    public static String filterAdvancedJson(String string) {
        if (string == null || string.isEmpty() || EXPLICITLY_DISABLED.matcher(string).find()) {
            return string;
        }
        String string2 = string;
        int n = 0;
        for (String string3 : AUTOMATIC_INTEGER_KEYS) {
            Replacement replacement = ChunkyAutomaticProfile.replaceIntegerWithAuto(string2, string3);
            string2 = replacement.json;
            n += replacement.count;
        }
        if (n > 0 && LOGGED.compareAndSet(false, true)) {
            System.out.println("[PlainCraft AutoTune] Chunky automatic profile active: C2ME/OpenCL/Chunky capacity uses the hardware plan; Voxy service threads stay fixed at 8; player-fixed rendering settings remain unchanged.");
        }
        return string2;
    }

    private static Replacement replaceIntegerWithAuto(String string, String string2) {
        Pattern pattern = Pattern.compile("(\\\"" + Pattern.quote(string2) + "\\\"\\s*:\\s*)-?\\d+");
        Matcher matcher = pattern.matcher(string);
        StringBuffer stringBuffer = new StringBuffer(string.length() + 16);
        int n = 0;
        while (matcher.find()) {
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(matcher.group(1) + "\"auto\""));
            ++n;
        }
        if (n == 0) {
            return new Replacement(string, 0);
        }
        matcher.appendTail(stringBuffer);
        return new Replacement(stringBuffer.toString(), n);
    }

    private record Replacement(String json, int count) {
    }
}

