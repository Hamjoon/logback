package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;

import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class DateTokenConverter_getZoneId_6_STest {

    @Test
    public void testGetZoneId() {
        // -------------------------------------------------
        // 1. When a time‑zone is supplied as a second option,
        //    getZoneId() must return the corresponding ZoneId.
        // -------------------------------------------------
        DateTokenConverter withZone = new DateTokenConverter();
        // The first option is the date pattern, the second option is the zone id.
        withZone.setOptionList(Arrays.asList("yyyy-MM-dd", "America/New_York"));
        withZone.start();                       // initialise internal state
        ZoneId zoneId = withZone.getZoneId();    // the method under test
        assertEquals(ZoneId.of("America/New_York"), zoneId);

        // -------------------------------------------------
        // 2. When no zone is supplied, the converter should
        //    leave its zoneId unset (null). This matches the
        //    behaviour of the actual Logback implementation.
        // -------------------------------------------------
        DateTokenConverter withoutZone = new DateTokenConverter();
        withoutZone.setOptionList(Collections.singletonList("yyyy-MM-dd"));
        withoutZone.start();
        assertNull(withoutZone.getZoneId());
    }
}
