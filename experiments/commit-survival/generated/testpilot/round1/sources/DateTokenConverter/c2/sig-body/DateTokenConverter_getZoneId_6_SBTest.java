package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class DateTokenConverter_getZoneId_6_SBTest {

    @Test
    public void testGetZoneId() {
        // ----- Scenario 1: explicit time‑zone option -----
        DateTokenConverter explicitConverter = new DateTokenConverter();
        List<String> explicitOptions = new ArrayList<>();
        explicitOptions.add("yyyy-MM-dd");               // pattern (ignored for this test)
        explicitOptions.add("America/New_York");        // explicit zone id
        explicitConverter.setOptionList(explicitOptions);
        explicitConverter.start();

        ZoneId expectedExplicit = ZoneId.of("America/New_York");
        assertEquals("ZoneId should match the explicitly supplied value",
                expectedExplicit, explicitConverter.getZoneId());

        // ----- Scenario 2: no time‑zone option (fallback to system default) -----
        DateTokenConverter defaultConverter = new DateTokenConverter();
        defaultConverter.setOptionList(Collections.singletonList("yyyy-MM-dd"));
        defaultConverter.start();

        ZoneId expectedDefault = ZoneId.systemDefault();
        assertEquals("ZoneId should fall back to the system default when no zone is supplied",
                expectedDefault, defaultConverter.getZoneId());
    }
}
