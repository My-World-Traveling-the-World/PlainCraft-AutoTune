package local.plaincraftautotune;

import java.util.Properties;
import java.util.function.BiPredicate;

/** 仅处理旧规则与实际方块定义不一致的三项，保留其余条目及优先顺序。 */
public final class IrisBlockMap {
    private IrisBlockMap() {}

    public static void adapt(Properties properties, BiPredicate<String, String> missingProperty) {
        replace(properties, "block.10003", "farmersdelight:rice:half=lower", "farmersdelight:rice", missingProperty);
        replace(properties, "block.10004", "farmersdelight:rice_panicles:half=upper",
                "farmersdelight:rice_panicles", missingProperty);
        String lights = properties.getProperty("block.10035", "");
        if (lights.contains("creaking_heart:creaking_heart_state=awake")) {
            replace(properties, "block.10035", "creaking_heart:active=true", "", missingProperty);
        }
    }

    private static void replace(Properties properties, String key, String token, String replacement,
            BiPredicate<String, String> missingProperty) {
        String mapping = properties.getProperty(key);
        if (mapping == null || !mapping.contains(token)) return;
        int colon = token.lastIndexOf(':');
        if (!missingProperty.test(token.substring(0, colon), token.substring(colon + 1, token.indexOf('=')))) return;
        String adjusted = mapping.replaceAll("(?<!\\S)" + token + "(?!\\S)", replacement);
        if (!adjusted.equals(mapping)) properties.setProperty(key, adjusted);
    }
}
