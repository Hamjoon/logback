package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Collections;
import java.util.TimeZone;

/**
 * Tests for {@link DateTokenConverter#convert(java.time.Instant)}.
 */
public class DateTokenConverter_convert_3_STest {

    @Test
    public void testConvert() {
        // Preserve the original default time‑zone so we can restore it after the test.
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            // Force UTC to make the expected output deterministic.
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // Create a DateTokenConverter with a known pattern.
            DateTokenConverter converter = new DateTokenConverter();
            // The pattern is supplied as the first option.
            converter.setOptionList(Collections.singletonList("yyyy-MM-dd HH:mm:ss.SSS"));
            // Initialise the converter (creates the internal CachingDateFormatter).
            converter.start();

            // The epoch instant (1970‑01‑01T00:00:00Z) should be formatted exactly as the pattern.
            Instant epoch = Instant.ofEpochMilli(0L);
            String formatted = converter.convert(epoch);

            // Verify the formatted string matches the expected UTC representation.
            assertEquals("1970-01-01 00:00:00.000", formatted);
        } finally {
            // Restore the original default time‑zone to avoid side effects on other tests.
            TimeZone.setDefault(originalTZ);
        }
    }
}
