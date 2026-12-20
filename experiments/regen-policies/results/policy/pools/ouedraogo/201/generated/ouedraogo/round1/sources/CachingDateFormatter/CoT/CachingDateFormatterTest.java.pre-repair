package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.time.ZoneId;
import java.util.Locale;

/**
 * Tests for {@link CachingDateFormatter}.
 *
 * Public API extracted from the class:
 * <ul>
 *   <li>public CachingDateFormatter(String pattern)</li>
 *   <li>public CachingDateFormatter(String pattern, ZoneId aZoneId)</li>
 *   <li>public CachingDateFormatter(String pattern, ZoneId aZoneId, Locale aLocale)</li>
 *   <li>public final String format(long now)</li>
 * </ul>
 *
 * The test suite covers normal behaviour, caching semantics,
 * and a number of edge‑case / exception scenarios.
 */
public class CachingDateFormatterTest {

    /** Basic formatting with default zone/locale. */
    @Test
    public void testFormatBasic() {
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS");
        long now = System.currentTimeMillis();
        String result = formatter.format(now);
        assertNotNull(result);
        // The result should contain the year part (at least 4 digits)
        assertThat(result, matchesPattern("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}"));
    }

    /** Verify that the same timestamp returns the cached string instance. */
    @Test
    public void testCachingSameTimestamp() {
        CachingDateFormatter formatter = new CachingDateFormatter("HH:mm:ss.SSS");
        long ts = 1_600_000_000_000L; // a fixed millisecond value

        String first = formatter.format(ts);
        String second = formatter.format(ts);

        // Cached value should be reused – reference equality is expected
        assertSame("Cached string should be the same instance for identical timestamps", first, second);
    }

    /** Verify that a different timestamp produces a different formatted string. */
    @Test
    public void testCacheInvalidationOnNewTimestamp() {
        CachingDateFormatter formatter = new CachingDateFormatter("HH:mm:ss.SSS");
        long ts1 = 1_600_000_000_000L;
        long ts2 = ts1 + 1; // next millisecond

        String first = formatter.format(ts1);
        String second = formatter.format(ts2);

        assertNotEquals("Different timestamps should yield different formatted strings", first, second);
    }

    /** Constructor with explicit ZoneId should respect the supplied zone. */
    @Test
    public void testConstructorWithZoneId() {
        ZoneId utc = ZoneId.of("UTC");
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss", utc);
        long epoch = 0L; // 1970‑01‑01T00:00:00Z

        String formatted = formatter.format(epoch);
        assertEquals("1970-01-01 00:00:00", formatted);
    }

    /** Constructor with explicit Locale should affect month/day names. */
    @Test
    public void testConstructorWithLocale() {
        Locale french = Locale.FRENCH;
        CachingDateFormatter formatter = new CachingDateFormatter("EEE, MMM d yyyy", null, french);
        long ts = 1_600_000_000_000L; // a known date

        String formatted = formatter.format(ts);
        // In French, Monday = "lun.", January = "janv."
        assertThat(formatted, anyOf(
                startsWith("lun., janv."), // expected French abbreviations
                containsString("janv.")   // tolerate different day abbreviation
        ));
    }

    /** Passing a null pattern should throw IllegalArgumentException from DateTimeFormatter. */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNullPattern() {
        new CachingDateFormatter(null);
    }

    /** Invalid pattern string should cause DateTimeFormatter to throw IllegalArgumentException. */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidPattern() {
        new CachingDateFormatter("invalid_pattern_@@@");
    }

    /** Very large timestamp that exceeds Instant range should throw DateTimeException. */
    @Test(expected = java.time.DateTimeException.class)
    public void testFormatTimestampOutOfRange() {
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd");
        // Long.MAX_VALUE milliseconds is far beyond the supported range of Instant
        formatter.format(Long.MAX_VALUE);
    }

    /** Negative timestamp (date before epoch) should be formatted correctly. */
    @Test
    public void testFormatNegativeTimestamp() {
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd");
        long beforeEpoch = -86_400_000L; // exactly one day before 1970‑01‑01
        String formatted = formatter.format(beforeEpoch);
        assertEquals("1969-12-31", formatted);
    }

    /** Simulate concurrent calls with the same timestamp to ensure no exceptions and correct caching. */
    @Test
    public void testConcurrentAccessSameTimestamp() throws Exception {
        final CachingDateFormatter formatter = new CachingDateFormatter("HH:mm:ss.SSS");
        final long ts = 1_600_000_000_000L;

        // Run several threads calling format() simultaneously
        Thread[] threads = new Thread[10];
        final String[] results = new String[threads.length];

        for (int i = 0; i < threads.length; i++) {
            final int idx = i;
            threads[i] = new Thread(() -> results[idx] = formatter.format(ts));
        }
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        // All results must be equal and reference‑identical (cached)
        for (int i = 0; i < results.length; i++) {
            assertNotNull(results[i]);
            assertSame("All threads should receive the same cached string instance", results[0], results[i]);
        }
    }
}
