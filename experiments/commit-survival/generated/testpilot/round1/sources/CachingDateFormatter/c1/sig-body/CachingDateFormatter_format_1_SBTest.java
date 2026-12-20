package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

/**
 * Tests for {@link CachingDateFormatter#format(long)}.
 */
public class CachingDateFormatter_format_1_SBTest {

    @Test
    public void testFormat() {
        // Use a deterministic time‑zone to avoid platform differences.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS", utc);

        // A fixed instant (2021‑01‑01T00:00:00.123Z)
        long ts = 1609459200123L;
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")
                .withZone(ZoneId.of("UTC"));
        String expected = dtf.format(Instant.ofEpochMilli(ts));

        // First call – should compute and cache the value.
        String first = formatter.format(ts);
        assertEquals("Formatted string does not match expected value", expected, first);

        // Second call with the same timestamp – should return the cached instance.
        String second = formatter.format(ts);
        assertSame("Cached instance should be returned for identical timestamp", first, second);

        // Call with a different timestamp – should compute a new value.
        long ts2 = ts + 1; // 1 ms later
        String expected2 = dtf.format(Instant.ofEpochMilli(ts2));
        String third = formatter.format(ts2);
        assertEquals("Formatted string for new timestamp is incorrect", expected2, third);
        assertNotSame("New timestamp should not reuse the previous cached instance", first, third);
    }
}
