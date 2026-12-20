package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;

import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverter_getZoneId_6_STest {

    @Test
    public void testGetZoneId() {
        // Scenario 1: No explicit time‑zone option – getZoneId() should return null
        DateTokenConverter converterNoTz = new DateTokenConverter();
        List<String> optsNoTz = Collections.singletonList("yyyy-MM-dd");
        converterNoTz.setOptionList(optsNoTz);
        converterNoTz.start();                     // initialise internal state
        assertNull("ZoneId should be null when no time‑zone option is supplied",
                converterNoTz.getZoneId());

        // Scenario 2: Explicit time‑zone option – getZoneId() should return the supplied ZoneId
        DateTokenConverter converterWithTz = new DateTokenConverter();
        List<String> optsWithTz = Arrays.asList("yyyy-MM-dd", "UTC");
        converterWithTz.setOptionList(optsWithTz);
        converterWithTz.start();                    // initialise internal state
        ZoneId expected = ZoneId.of("UTC");
        assertEquals("ZoneId should match the supplied time‑zone option",
                expected, converterWithTz.getZoneId());
    }
}
