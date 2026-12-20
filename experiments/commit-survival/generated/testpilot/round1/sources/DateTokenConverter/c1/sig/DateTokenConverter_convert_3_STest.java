package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;

import java.time.Instant;
import java.util.Collections;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link DateTokenConverter#convert(java.time.Instant)}.
 */
public class DateTokenConverter_convert_3_STest {

    @Test
    public void testConvert() {
        // Ensure deterministic output by fixing the default time‑zone to UTC.
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // Create the converter with a known pattern.
            DateTokenConverter converter = new DateTokenConverter();
            converter.setOptionList(Collections.singletonList("yyyy-MM-dd HH:mm:ss.SSS"));
            converter.start();

            // Epoch millisecond 0 corresponds to 1970‑01‑01 00:00:00.000 UTC.
            Instant instant = Instant.ofEpochMilli(0L);
            String formatted = converter.convert(instant);

            assertEquals("1970-01-01 00:00:00.000", formatted);
        } finally {
            // Restore the original time‑zone to avoid side effects on other tests.
            TimeZone.setDefault(originalTZ);
        }
    }
}
