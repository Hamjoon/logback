package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link CachingDateFormatter#format(long)}.
 */
public class CachingDateFormatter_format_1_STest {

    @Test
    public void testFormat() {
        // Use a deterministic time‑zone and pattern.
        String pattern = "yyyy-MM-dd HH:mm:ss,SSS";
        TimeZone utc = TimeZone.getTimeZone("UTC");
        CachingDateFormatter formatter = new CachingDateFormatter(pattern, utc);

        // A known instant: 2021‑01‑01 00:00:00.123 UTC
        long timestamp = 1609459200123L; // epoch millis

        // Expected result using the same pattern and time‑zone.
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        sdf.setTimeZone(utc);
        String expected = sdf.format(new Date(timestamp));

        // Actual result from the class under test.
        String actual = formatter.format(timestamp);

        // Verify that the formatted string matches the expected one.
        assertEquals("Formatted date does not match expected value", expected, actual);
    }
}
