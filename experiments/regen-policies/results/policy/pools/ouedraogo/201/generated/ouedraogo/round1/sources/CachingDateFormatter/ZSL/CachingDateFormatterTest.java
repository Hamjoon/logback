package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.CachingDateFormatter.CacheTuple;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class CachingDateFormatterTest {

    private static final String PATTERN = "yyyy-MM-dd HH:mm:ss.SSS";

    /**
     * Verify that the constructor that receives only a pattern uses the system default
     * zone and the default locale, and that the internal cache is initially empty.
     */
    @Test
    public void testConstructorDefaults() {
        CachingDateFormatter formatter = new CachingDateFormatter(PATTERN);

        // zoneId must be the system default
        assertEquals(ZoneId.systemDefault(), formatter.zoneId);

        // locale must be the default locale
        Locale defaultLocale = Locale.getDefault();
        DateTimeFormatter expectedDtf = DateTimeFormatter.ofPattern(PATTERN)
                .withZone(ZoneId.systemDefault())
                .withLocale(defaultLocale);
        // the formatter's internal DateTimeFormatter is not accessible, but we can
        // indirectly verify that format works with the default locale/zone.
        long now = System.currentTimeMillis();
        String expected = expectedDtf.format(Instant.ofEpochMilli(now));
        String actual = formatter.format(now);
        assertEquals(expected, actual);

        // internal cache must be empty (lastTimestamp == -1, cachedStr == null)
        CacheTuple tuple = formatter.atomicReference.get();
        assertNotNull(tuple);
        assertEquals(-1L, tuple.lastTimestamp);
        assertNull(tuple.cachedStr);
    }

    /**
     * Verify that the constructor that receives a pattern, a ZoneId and a Locale
     * correctly stores those values.
     */
    @Test
    public void testConstructorWithZoneAndLocale() {
        ZoneId utc = ZoneId.of("UTC");
        Locale us = Locale.US;

        CachingDateFormatter formatter = new CachingDateFormatter(PATTERN, utc, us);

        assertEquals(utc, formatter.zoneId);

        // Verify formatting uses the supplied zone and locale
        long timestamp = 1609459200123L; // 2021-01-01T00:00:00.123Z
        DateTimeFormatter expectedDtf = DateTimeFormatter.ofPattern(PATTERN)
                .withZone(utc)
                .withLocale(us);
        String expected = expectedDtf.format(Instant.ofEpochMilli(timestamp));
        String actual = formatter.format(timestamp);
        assertEquals(expected, actual);
    }

    /**
     * The format method should return the cached string when invoked repeatedly
     * with the same millisecond value.
     */
    @Test
    public void testFormatCachingSameTimestamp() {
        ZoneId utc = ZoneId.of("UTC");
        CachingDateFormatter formatter = new CachingDateFormatter(PATTERN, utc, Locale.US);

        long ts = 1625097600456L; // some fixed instant
        String first = formatter.format(ts);
        String second = formatter.format(ts);

        // Both results must be equal
        assertEquals(first, second);

        // The cache tuple must hold the timestamp and the cached string
        CacheTuple tuple = formatter.atomicReference.get();
        assertEquals(ts, tuple.lastTimestamp);
        assertSame(first, tuple.cachedStr); // same reference as stored in cache
    }

    /**
     * When the timestamp changes, the cache must be refreshed with a new string.
     */
    @Test
    public void testFormatUpdatesOnDifferentTimestamp() {
        ZoneId utc = ZoneId.of("UTC");
        CachingDateFormatter formatter = new CachingDateFormatter(PATTERN, utc, Locale.US);

        long ts1 = 1625097600456L;
        long ts2 = ts1 + 1; // next millisecond

        String result1 = formatter.format(ts1);
        CacheTuple tuple1 = formatter.atomicReference.get();
        assertEquals(ts1, tuple1.lastTimestamp);
        assertEquals(result1, tuple1.cachedStr);

        String result2 = formatter.format(ts2);
        CacheTuple tuple2 = formatter.atomicReference.get();
        assertEquals(ts2, tuple2.lastTimestamp);
        assertEquals(result2, tuple2.cachedStr);

        // The two formatted strings must differ because the instant differs
        assertNotEquals(result1, result2);
    }

    /**
     * Multiple threads formatting the *same* timestamp should all obtain the same
     * cached result and the internal cache must end up containing that timestamp.
     */
    @Test
    public void testConcurrentFormattingSameTimestamp() throws Exception {
        final ZoneId utc = ZoneId.of("UTC");
        final CachingDateFormatter formatter = new CachingDateFormatter(PATTERN, utc, Locale.US);
        final long sharedTimestamp = 1630454400123L; // deterministic instant

        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);

        ConcurrentLinkedQueue<String> results = new ConcurrentLinkedQueue<>();

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                ready.countDown();
                try {
                    start.await(); // wait for the signal to start
                    String r = formatter.format(sharedTimestamp);
                    results.add(r);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        // Wait until all threads are ready
        ready.await();
        // Release them all at once
        start.countDown();
        // Wait for completion
        done.await();
        executor.shutdownNow();

        // All results must be equal
        String first = results.peek();
        for (String r : results) {
            assertEquals(first, r);
        }

        // The cache must contain the shared timestamp and the cached string
        CacheTuple finalTuple = formatter.atomicReference.get();
        assertEquals(sharedTimestamp, finalTuple.lastTimestamp);
        assertEquals(first, finalTuple.cachedStr);
    }

    /**
     * Verify that a timestamp that is older than the cached one does not affect
     * the cache (the cache is refreshed only when the supplied timestamp differs,
     * irrespective of being larger or smaller).
     */
    @Test
    public void testCacheRefreshWhenTimestampDiffersRegardlessOfOrder() {
        ZoneId utc = ZoneId.of("UTC");
        CachingDateFormatter formatter = new CachingDateFormatter(PATTERN, utc, Locale.US);

        long ts1 = 2000L;
        long ts2 = 1000L; // earlier than ts1 but different

        String res1 = formatter.format(ts1);
        CacheTuple tuple1 = formatter.atomicReference.get();
        assertEquals(ts1, tuple1.lastTimestamp);
        assertEquals(res1, tuple1.cachedStr);

        String res2 = formatter.format(ts2);
        CacheTuple tuple2 = formatter.atomicReference.get();
        assertEquals(ts2, tuple2.lastTimestamp);
        assertEquals(res2, tuple2.cachedStr);
        assertNotEquals(res1, res2);
    }
}
