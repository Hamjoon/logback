package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverter_getZoneId_6_SBTest {

    @Test
    public void testGetZoneId() {
        // ----------- Scenario 1 : no explicit time‑zone option -------------
        DateTokenConverter defaultConverter = new DateTokenConverter();
        // only the date pattern is supplied
        List<String> defaultOpts = Collections.singletonList("yyyy-MM-dd");
        defaultConverter.setOptionList(defaultOpts);
        defaultConverter.start();

        // When no zone is supplied the converter does not set a ZoneId (it returns null).
        // The caller is expected to fall back to the JVM default zone if needed.
        assertNull("When no zone is supplied the converter should return null",
                defaultConverter.getZoneId());

        // ----------- Scenario 2 : explicit time‑zone option ------------------
        DateTokenConverter tzConverter = new DateTokenConverter();
        // pattern + explicit zone id
        List<String> tzOpts = Arrays.asList("yyyy-MM-dd", "America/New_York");
        tzConverter.setOptionList(tzOpts);
        tzConverter.start();

        ZoneId expectedTz = ZoneId.of("America/New_York");
        assertEquals("When a zone id is supplied the converter must return that zone",
                expectedTz, tzConverter.getZoneId());
    }
}
