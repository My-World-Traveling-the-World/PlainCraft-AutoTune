package local.plaincraftautotune;

import java.util.Properties;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class IrisBlockMapTest {
    @Test void splitRiceBlocksAndCurrentHeartStatesKeepTheirOwnIds() {
        var mappings = new Properties();
        mappings.setProperty("block.10003", "farmersdelight:wild_rice:half=lower farmersdelight:rice:half=lower");
        mappings.setProperty("block.10004", "farmersdelight:rice_panicles:half=upper kelp");
        mappings.setProperty("block.10035", "creaking_heart:active=true creaking_heart:creaking_heart_state=awake");
        IrisBlockMap.adapt(mappings, (name, property) -> true);
        assertEquals("farmersdelight:wild_rice:half=lower farmersdelight:rice", mappings.getProperty("block.10003"));
        assertEquals("farmersdelight:rice_panicles kelp", mappings.getProperty("block.10004"));
        assertEquals("creaking_heart:creaking_heart_state=awake", mappings.getProperty("block.10035").trim());
        var adapted = mappings.clone();
        IrisBlockMap.adapt(mappings, (name, property) -> true);
        assertEquals(adapted, mappings);
    }

    @Test void validPredicatesAndDifferentPacksArePreserved() {
        var mappings = new Properties();
        mappings.setProperty("block.10003", "farmersdelight:rice:half=lower");
        mappings.setProperty("block.10004", "farmersdelight:rice_panicles:half=upper:age=4");
        mappings.setProperty("block.10035", "creaking_heart:active=true");
        var original = mappings.clone();
        IrisBlockMap.adapt(mappings, (name, property) -> !name.equals("farmersdelight:rice"));
        assertEquals(original, mappings);
    }
}
