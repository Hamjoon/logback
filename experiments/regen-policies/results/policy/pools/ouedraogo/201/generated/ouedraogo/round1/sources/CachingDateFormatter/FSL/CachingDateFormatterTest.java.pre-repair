package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.CachingDateFormatter.CacheTuple;
import org.junit.Test;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import static org.junit.Assert.*;

public class CachingDateFormatterTest {

    /**
     * Verify that the formatter produces the same result as a directly created
     * {@link DateTimeFormatter} with the same pattern, zone and locale.
     */
    @Test
    public void testFormatBasicPattern() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        ZoneId zone = ZoneId.of("UTC");
        Locale locale = Locale.US;

        CachingDateFormatter formatter = new CachingDateFormatter(pattern, zone, locale);
        long epochMilli = 1_600_000_123_456L; // an arbitrary instant

        // Expected result using a plain DateTimeFormatter
        DateTimeFormatter plain = DateTimeFormatter.ofPattern(pattern)
                .withZone(zone)
                .withLocale(locale);
        String expected = plain.format(Instant.ofEpochMilli(epochMilli));

        String actual = formatter.format(epochMilli);
        assertEquals("Formatted string should match plain formatter", expected, actual);
    }

    /**
     * When the same timestamp is formatted repeatedly, the cached string instance
     * must be reused (object identity must be the same) and the internal cache
     * reference must not change.
     */
    @Test
    public void testCacheReuseSameTimestamp() {
        CachingDateFormatter formatter = new CachingDateFormatter("HH:mm:ss.SSS");
        long now = System.currentTimeMillis();

        // First call – creates the cache
        String first = formatter.format(now);
        CacheTuple cacheAfterFirst = formatter.atomicReference.get();

        // Second call with the same timestamp – should hit the cache
        String second = formatter.format(now);
        CacheTuple cacheAfterSecond = formatter.atomicReference.get();

        // The returned strings must be the same object (cached)
        assertTrue("String instances should be identical for same timestamp", first == second);
        // The cache tuple reference must not have been replaced
        assertTrue("CacheTuple reference should stay the same for identical timestamp",
                cacheAfterFirst == cacheAfterSecond);
    }

    /**
     * When a different timestamp is supplied, the cache must be refreshed.
     * The returned string instance should be different and the internal
     * {@link CacheTuple} should be replaced.
     */
    @Test
    public void testCacheUpdateDifferentTimestamp() {
        CachingDateFormatter formatter = new CachingDateFormatter("HH:mm:ss.SSS");
        long t1 = 1_600_000_123_456L;
        long t2 = t1 + 1; // next millisecond

        String first = formatter.format(t1);
        CacheTuple cacheAfterFirst = formatter.atomicReference.get();

        String second = formatter.format(t2);
        CacheTuple cacheAfterSecond = formatter.atomicReference.get();

        // Different timestamps must yield different string objects
        assertFalse("String instances should differ for different timestamps", first == second);
        // The cache tuple must have been updated
        assertFalse("CacheTuple reference should change after new timestamp",
                cacheAfterFirst == cacheAfterSecond);
        // Verify that the new cache actually stores the second timestamp
        assertEquals("CacheTuple should contain the latest timestamp", t2, cacheAfterSecond.lastTimestamp);
    }

    /**
     * Ensure that a custom {@link ZoneId} influences the formatted output.
     */
    @Test
    public void testCustomZoneId() {
        String pattern = "yyyy-MM-dd HH:mm:ss";
        long epochMilli = 1_600_000_000_000L; // 2020-09-13 12:26:40 UTC

        CachingDateFormatter utcFormatter = new CachingDateFormatter(pattern, ZoneId.of("UTC"));
        CachingDateFormatter nyFormatter = new CachingDateFormatter(pattern, ZoneId.of("America/New_York"));

        String utcResult = utcFormatter.format(epochMilli);
        String nyResult = nyFormatter.format(epochMilli);

        // In New York (UTC-4 in September) the hour should be 08
        assertEquals("2020-09-13 12:26:40", utcResult);
        assertEquals("2020-09-13 08:26:40", nyResult);
    }

    /**
     * Verify that the supplied {@link Locale} is taken into account.
     */
    @Test
    public void testLocaleEffect() {
        // Pattern that outputs the day-of-week name
        String pattern = "EEEE";
        long epochMilli = 1_600_000_000_000L; // 2020-09-13 is a Sunday

        CachingDateFormatter frenchFormatter = new CachingDateFormatter(pattern, ZoneId.of("UTC"), Locale.FRENCH);
        CachingDateFormatter usFormatter = new CachingDateFormatter(pattern, ZoneId.of("UTC"), Locale.US);

        String frenchDay = frenchFormatter.format(epochMilli);
        String usDay = usFormatter.format(epochMilli);

        assertEquals("dimanche", frenchDay); // French name for Sunday
        assertEquals("Sunday", usDay);
    }

    /**
     * When the zone argument is {@code null} the formatter should fall back to
     * {@link ZoneId#systemDefault()}. The test creates two formatters – one with
     * an explicit system default zone and one with {@code null} – and asserts
     * that they produce identical results.
     */
    @Test
    public void testConstructorDefaultsUseSystemZone() {
        String pattern = "yyyy-MM-dd HH:mm:ss";
        ZoneId systemZone = ZoneId.systemDefault();

        CachingDateFormatter explicit = new CachingDateFormatter(pattern, systemZone);
        CachingDateFormatter implicit = new CachingDateFormatter(pattern, null);

        long now = System.currentTimeMillis();

        assertEquals(explicit.format(now), implicit.format(now));
    }

    /**
     * The formatter must handle the epoch value 0 (1970‑01‑01T00:00:00Z) correctly.
     */
    @Test
    public void testFormatEpochZero() {
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS", ZoneId.of("UTC"));
        String result = formatter.format(0L);
        assertEquals("1970-01-01 00:00:00.000", result);
    }

    /**
     * Verify that calling {@code format} concurrently from multiple threads does
     * not corrupt the cache. The test spawns several threads that repeatedly
     * format the same timestamp and then checks that all returned strings are
     * identical (both value and reference).
     */
    @Test
    public void testThreadSafetyOfCache() throws Exception {
        final CachingDateFormatter formatter = new CachingDateFormatter("HH:mm:ss.SSS");
        final long now = System.currentTimeMillis();

        final String[] results = new String[10];
        Thread[] threads = new Thread[results.length];
        for (int i = 0; i < results.length; i++) {
            final int idx = i;
            threads[i] = new Thread(() -> results[idx] = formatter.format(now));
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }

        // All results must be equal in value
        for (int i = 1; i < results.length; i++) {
            assertEquals(results[0], results[i]);
        }
        // All results must be the same object (cached instance)
        for (int i = 1; i < results.length; i++) {
            assertTrue("All returned strings should be the same instance", results[0] == results[i]);
        }
    }
}
