package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class DateTokenConverter_getZoneId_6_SBTest {

    @Test
    public void testGetZoneId() {
        // 1. Verify the default zone when no time‑zone option is supplied.
        DateTokenConverter defaultConverter = new DateTokenConverter();
        // The default option list contains only the date pattern.
        defaultConverter.setOptionList(Collections.singletonList("yyyy-MM-dd"));
        ZoneId defaultZone = defaultConverter.getZoneId();
        // Logback uses GMT as the default time‑zone.
        assertEquals(ZoneId.of(CoreConstants.DEFAULT_TIME_ZONE), defaultZone);

        // 2. Verify that a supplied time‑zone string is honoured.
        DateTokenConverter tzConverter = new DateTokenConverter();
        // Provide a pattern and a specific time‑zone identifier.
        tzConverter.setOptionList(Arrays.asList("yyyy-MM-dd", "America/Los_Angeles"));
        ZoneId tz = tzConverter.getZoneId();
        assertEquals(ZoneId.of("America/Los_Angeles"), tz);
    }
}
