package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class DateTokenConverter_getZoneId_6_STest {

    @Test
    public void testGetZoneId() {
        // ----- scenario 1: no timezone option supplied -----
        DateTokenConverter converterWithoutTz = new DateTokenConverter();
        // only a date pattern (the default pattern would also work, we just set one explicitly)
        converterWithoutTz.setOptionList(Collections.singletonList("yyyy-MM-dd"));
        converterWithoutTz.start();

        // when no timezone option is present the internal zoneId should stay null
        assertNull("ZoneId should be null when no timezone option is given", converterWithoutTz.getZoneId());

        // ----- scenario 2: a valid timezone option is supplied -----
        DateTokenConverter converterWithTz = new DateTokenConverter();
        // first option = pattern, second option = timezone identifier
        converterWithTz.setOptionList(Arrays.asList("yyyy-MM-dd", "UTC"));
        converterWithTz.start();

        // the converter should have parsed the timezone and stored the corresponding ZoneId
        ZoneId expected = ZoneId.of("UTC");
        ZoneId actual = converterWithTz.getZoneId();

        assertNotNull("ZoneId should not be null when a timezone option is given", actual);
        assertEquals("ZoneId should match the supplied timezone identifier", expected, actual);
    }
}
