package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.CachingDateFormatter.CacheTuple;
import org.junit.Test;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CachingDateFormatterTest {

    /**
     * Helper that builds the expected formatted string using the same
     * DateTimeFormatter configuration as CachingDateFormatter.
     */
    private String formatWithJdk(String pattern, ZoneId zone, Locale locale, long epochMilli) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(zone)
                .withLocale(locale);
        return dtf.format(Instant.ofEpochMilli(epochMilli));
    }

    @Test
    public void testFormatCachesSameTimestamp() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        long ts = 1_600_000_000_123L; // arbitrary fixed timestamp

        // First call populates the cache
        String first = formatter.format(ts);
        CacheTuple cacheAfterFirst = formatter.atomicReference.get();
        assertEquals("Cache timestamp should be set after first format", ts, cacheAfterFirst.lastTimestamp);
        assertEquals("Cached string should match first formatted value", first, cacheAfterFirst.cachedStr);

        // Second call with the same timestamp must return the same cached string instance
        String second = formatter.format(ts);
        CacheTuple cacheAfterSecond = formatter.atomicReference.get();
        assertSame("Cache tuple instance should not change for same timestamp", cacheAfterFirst, cacheAfterSecond);
        assertSame("Returned string should be the cached instance", first, second);
    }

    @Test
    public void testFormatUpdatesWhenTimestampChanges() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        long ts1 = 1_600_000_000_123L;
        long ts2 = ts1 + 1; // next millisecond

        String formatted1 = formatter.format(ts1);
        CacheTuple cache1 = formatter.atomicReference.get();
        assertEquals(ts1, cache1.lastTimestamp);
        assertEquals(formatted1, cache1.cachedStr);

        String formatted2 = formatter.format(ts2);
        CacheTuple cache2 = formatter.atomicReference.get();
        assertEquals(ts2, cache2.lastTimestamp);
        assertEquals(formatted2, cache2.cachedStr);
        assertNotEquals("Formatted strings for different timestamps should differ", formatted1, formatted2);
    }

    @Test
    public void testConstructorWithZoneAndLocale() {
        String pattern = "dd MMM yyyy HH:mm:ss Z";
        ZoneId utc = ZoneId.of("UTC");
        Locale french = Locale.FRENCH;

        CachingDateFormatter formatter = new CachingDateFormatter(pattern, utc, french);
        long ts = 1_600_000_000_000L; // 2020-09-13T12:26:40Z

        String expected = formatWithJdk(pattern, utc, french, ts);
        String actual = formatter.format(ts);
        assertEquals("Formatter should respect supplied zone and locale", expected, actual);
    }

    @Test
    public void testCacheBehaviorUnderConcurrentAccess() throws Exception {
        final String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        final CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        final long ts = 1_600_000_000_123L;

        // Barrier to start all threads at the same time
        final int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CyclicBarrier barrier = new CyclicBarrier(threadCount);
        final CountDownLatch done = new CountDownLatch(threadCount);
        final ConcurrentLinkedQueue<String> results = new ConcurrentLinkedQueue<>();

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    barrier.await(); // wait for all threads
                    String result = formatter.format(ts);
                    results.add(result);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    done.countDown();
                }
            });
        }

        // Wait for all threads to finish
        assertTrue("All threads should finish within timeout",
                done.await(5, TimeUnit.SECONDS));

        // All results must be equal and equal to the cached value
        String first = results.peek();
        for (String s : results) {
            assertEquals("All concurrent calls must return identical string", first, s);
        }

        // Verify that the cache tuple reflects the timestamp used
        CacheTuple cache = formatter.atomicReference.get();
        assertEquals("Cache timestamp after concurrent calls", ts, cache.lastTimestamp);
        assertEquals("Cache string after concurrent calls", first, cache.cachedStr);

        executor.shutdownNow();
    }

    @Test
    public void testPatternWithMonthNameAndDifferentLocale() {
        String pattern = "dd MMM yyyy";
        Locale german = Locale.GERMAN;
        Locale us = Locale.US;
        ZoneId zone = ZoneId.of("Europe/Paris");
        long ts = 1_600_000_000_000L; // 2020-09-13T12:26:40+02:00 (Paris)

        CachingDateFormatter formatterDe = new CachingDateFormatter(pattern, zone, german);
        CachingDateFormatter formatterUs = new CachingDateFormatter(pattern, zone, us);

        String expectedDe = formatWithJdk(pattern, zone, german, ts);
        String expectedUs = formatWithJdk(pattern, zone, us, ts);

        assertEquals("German locale should produce German month name", expectedDe, formatterDe.format(ts));
        assertEquals("US locale should produce English month name", expectedUs, formatterUs.format(ts));
        assertNotEquals("Different locales must yield different strings for month name", expectedDe, expectedUs);
    }

    @Test
    public void testDefaultZoneAndLocaleWhenNullsProvided() {
        // System default zone and locale are used when null is supplied.
        // Capture them at test start.
        ZoneId defaultZone = ZoneId.systemDefault();
        Locale defaultLocale = Locale.getDefault();

        String pattern = "yyyy-MM-dd HH:mm:ss Z";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern, null, null);
        long ts = 1_600_000_000_000L;

        String expected = formatWithJdk(pattern, defaultZone, defaultLocale, ts);
        String actual = formatter.format(ts);
        assertEquals("Formatter should fall back to system defaults when nulls are passed", expected, actual);
    }
}
