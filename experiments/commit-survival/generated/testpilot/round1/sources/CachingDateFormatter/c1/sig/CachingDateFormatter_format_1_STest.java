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
        // Arrange: a deterministic timestamp and a known pattern
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);

        // Use UTC to make the expected value independent of the local timezone
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));

        long now = 1609459200123L; // 2021‑01‑01 00:00:00.123 UTC
        String expectedNow = sdf.format(new Date(now));

        // Act & Assert: first call returns the correctly formatted string
        String actualNowFirst = formatter.format(now);
        assertEquals("First formatting should match SimpleDateFormat output", expectedNow, actualNowFirst);

        // Act & Assert: second call with the same timestamp should still match (caching does not break output)
        String actualNowSecond = formatter.format(now);
        assertEquals("Second formatting (cached) should still match SimpleDateFormat output", expectedNow, actualNowSecond);

        // Act & Assert: a different timestamp yields a different, correctly formatted string
        long later = now + 1_000L; // +1 second
        String expectedLater = sdf.format(new Date(later));
        String actualLater = formatter.format(later);
        assertEquals("Formatting a later timestamp should match SimpleDateFormat output", expectedLater, actualLater);
    }
}
