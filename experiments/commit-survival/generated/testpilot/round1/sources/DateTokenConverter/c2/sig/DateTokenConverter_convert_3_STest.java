package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import java.time.Instant;
import java.util.Collections;
import java.util.TimeZone;
import static org.junit.Assert.*;

public class DateTokenConverter_convert_3_STest {

    @Test
    public void testConvert() {
        // Preserve the original default time‑zone and force UTC for deterministic output
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Prepare a DateTokenConverter with a custom pattern
            DateTokenConverter converter = new DateTokenConverter();
            // The option list is how the pattern is supplied to the converter
            converter.setOptionList(Collections.singletonList("yyyy-MM-dd_HH-mm-ss"));
            // Initialise the converter (creates the CachingDateFormatter)
            converter.start();

            // An instant that is easy to verify: 2021‑01‑01 00:00:00 UTC
            Instant instant = Instant.ofEpochSecond(1609459200L); // 2021-01-01T00:00:00Z

            // Perform the conversion
            String result = converter.convert(instant);

            // Expected string according to the pattern and the forced UTC zone
            assertEquals("2021-01-01_00-00-00", result);
        } finally {
            // Restore the original time‑zone to avoid side effects on other tests
            TimeZone.setDefault(originalTZ);
        }
    }
}
