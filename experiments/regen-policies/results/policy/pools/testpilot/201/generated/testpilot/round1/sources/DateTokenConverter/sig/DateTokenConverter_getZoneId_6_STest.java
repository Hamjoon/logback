package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import java.time.ZoneId;
import java.util.Arrays;
import static org.junit.Assert.*;

public class DateTokenConverter_getZoneId_6_STest {

    @Test
    public void testGetZoneId() {
        // ----- Scenario 1: explicit zone ID supplied via options -----
        DateTokenConverter converterWithZone = new DateTokenConverter();
        // set the option list to contain a valid ZoneId string ("UTC")
        converterWithZone.setOptionList(Arrays.asList("UTC"));
        // initialise the converter (parses the option list)
        converterWithZone.start();

        ZoneId zoneId = converterWithZone.getZoneId();
        assertNotNull("ZoneId should not be null when a valid zone option is provided", zoneId);
        assertEquals("ZoneId should match the supplied value", ZoneId.of("UTC"), zoneId);

        // ----- Scenario 2: no zone option supplied -----
        DateTokenConverter converterWithoutZone = new DateTokenConverter();
        // no options are set
        converterWithoutZone.start();

        ZoneId defaultZoneId = converterWithoutZone.getZoneId();
        // According to Logback's implementation, getZoneId() returns null when no zone is configured
        assertNull("ZoneId should be null when no zone option is supplied", defaultZoneId);
    }
}
