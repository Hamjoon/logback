package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;
import java.util.TimeZone;

/**
 * Tests for {@link CachingDateFormatter#format(long)}.
 * The test verifies that:
 * <ul>
 *   <li>Two timestamps that fall into the same second produce the same cached string
 *       (both equal and identical by reference).</li>
 *   <li>A timestamp in a different second yields a different formatted string.</li>
 *   <li>The formatted output matches the expected pattern.</li>
 * </ul>
 */
public class CachingDateFormatter_format_1_STest {

    @Test
    public void testFormat() throws Exception {
        // Use a deterministic pattern and UTC time zone to avoid locale / DST issues.
        String pattern = "yyyy-MM-dd HH:mm:ss";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));

        // Reference formatter to compute the expected string.
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));

        // Base timestamp: 2021‑01‑01 00:00:00.123 UTC
        long base = 1609459200123L;

        // First call – should compute and cache the string.
        String first = formatter.format(base);
        String expectedFirst = sdf.format(base);
        assertEquals("Formatted string does not match expected pattern", expectedFirst, first);

        // Second call within the same second – should return the cached instance.
        long sameSecond = base + 500; // 0.5 s later, still the same second.
        String second = formatter.format(sameSecond);
        assertEquals("Strings for timestamps in the same second must be equal", first, second);
        assertTrue("Strings for timestamps in the same second must be the same cached instance",
                first == second);

        // Third call in the next second – cache must be refreshed.
        long nextSecond = base + 1000; // exactly one second later.
        String third = formatter.format(nextSecond);
        String expectedThird = sdf.format(nextSecond);
        assertEquals("Formatted string for the next second does not match expected pattern",
                expectedThird, third);
        assertNotEquals("String for a different second should not be equal to the cached one",
                first, third);
        assertFalse("String for a different second should not be the same instance as the cached one",
                first == third);
    }
}
