package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Tests for {@link CachingDateFormatter#format(long)}.
 */
public class CachingDateFormatter_format_1_SBTest {

    @Test
    public void testFormat() {
        // Use a deterministic pattern and the system default zone (the same that CachingDateFormatter uses)
        final String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);

        // Helper formatter to compute the expected strings independently
        DateTimeFormatter referenceFormatter = DateTimeFormatter.ofPattern(pattern)
                .withZone(ZoneId.systemDefault());

        long epoch = 0L;               // 1970‑01‑01 00:00:00.000
        long oneSecondLater = 1000L;   // 1970‑01‑01 00:00:01.000

        String expectedEpoch = referenceFormatter.format(Instant.ofEpochMilli(epoch));
        String expectedOneSecond = referenceFormatter.format(Instant.ofEpochMilli(oneSecondLater));

        // First call with epoch – cache is empty, value is computed
        String result1 = formatter.format(epoch);
        assertEquals("First formatting of epoch should match reference", expectedEpoch, result1);

        // Second call with the same timestamp – should hit the cache and return the same object/value
        String result2 = formatter.format(epoch);
        assertEquals("Second formatting of same epoch should return cached value", expectedEpoch, result2);
        assertSame("Cached string instance should be reused for identical timestamps", result1, result2);

        // Call with a different timestamp – cache should be updated
        String result3 = formatter.format(oneSecondLater);
        assertEquals("Formatting of a different timestamp should match reference", expectedOneSecond, result3);
        assertNotSame("String instance should differ after cache update", result2, result3);

        // Call again with the original epoch – cache was overwritten, so value is recomputed
        String result4 = formatter.format(epoch);
        assertEquals("Re‑formatting original epoch after cache change should still match reference", expectedEpoch, result4);
        assertNotSame("String instance should be a new object after cache was overwritten", result3, result4);
    }
}
