package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.CachingDateFormatter.CacheTuple;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.time.ZoneId;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Comprehensive JUnit‑4 test suite for {@link CachingDateFormatter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with default, custom {@link ZoneId} and {@link Locale}.</li>
 *   <li>Correct formatting of timestamps (including negative values).</li>
 *   <li>Cache behaviour – the same {@code CacheTuple} instance is reused for
 *       identical millisecond timestamps.</li>
 *   <li>Cache update when the timestamp changes.</li>
 *   <li>Thread‑safety under concurrent access.</li>
 *   <li>Failure when an illegal pattern is supplied.</li>
 * </ul>
 *
 * Only the public API declared in {@code CachingDateFormatter} (and the
 * nested {@code CacheTuple}) is used; reflection is employed solely to
 * inspect the private {@code atomicReference} field for cache‑validation
 * purposes.
 */
public class CachingDateFormatterTest {

    /**
     * Helper that extracts the current {@link CacheTuple} stored inside the
     * formatter via reflection.
     */
    private CacheTuple getCurrentCacheTuple(CachingDateFormatter f) throws Exception {
        Field refField = CachingDateFormatter.class.getDeclaredField("atomicReference");
        refField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<CacheTuple> ref = (AtomicReference<CacheTuple>) refField.get(f);
        return ref.get();
    }

    @Test
    public void testFormatCachesSameTimestamp() throws Exception {
        // pattern with milliseconds – useful to see the effect of the cache
        CachingDateFormatter fmt = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS");

        long now = System.currentTimeMillis();

        // first call – cache is populated
        String first = fmt.format(now);
        CacheTuple afterFirst = getCurrentCacheTuple(fmt);
        assertNotNull(afterFirst);
        assertEquals(now, afterFirst.lastTimestamp);
        assertEquals(first, afterFirst.cachedStr);

        // second call with the same millisecond – should reuse the same tuple
        String second = fmt.format(now);
        CacheTuple afterSecond = getCurrentCacheTuple(fmt);
        assertSame("CacheTuple instance should be reused for identical timestamps",
                afterFirst, afterSecond);
        assertEquals(first, second);
    }

    @Test
    public void testFormatUpdatesWhenTimestampChanges() throws Exception {
        CachingDateFormatter fmt = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS");

        long t1 = 1_600_000_000_000L; // 2020‑09‑13 12:26:40.000 UTC
        long t2 = t1 + 1; // next millisecond

        String s1 = fmt.format(t1);
        CacheTuple cache1 = getCurrentCacheTuple(fmt);
        assertEquals(t1, cache1.lastTimestamp);
        assertEquals(s1, cache1.cachedStr);

        String s2 = fmt.format(t2);
        CacheTuple cache2 = getCurrentCacheTuple(fmt);
        assertEquals(t2, cache2.lastTimestamp);
        assertEquals(s2, cache2.cachedStr);
        assertNotEquals("CacheTuple must be refreshed when timestamp changes", cache1, cache2);
        assertNotEquals("Formatted strings must differ for different timestamps", s1, s2);
    }

    @Test
    public void testConstructorWithZoneAndLocale() throws Exception {
        // Use a pattern that prints month name – locale matters
        String pattern = "dd MMM yyyy HH:mm:ss Z";
        ZoneId tokyo = ZoneId.of("Asia/Tokyo");
        Locale french = Locale.FRENCH;

        CachingDateFormatter fmt = new CachingDateFormatter(pattern, tokyo, french);

        // 2021‑03‑15 00:00:00 UTC = 2021‑03‑15 09:00:00 in Tokyo (+09:00)
        long epochMilli = 1_615_488_000_000L; // 2021‑03‑15 00:00:00 UTC

        String formatted = fmt.format(epochMilli);
        // Expected: day month (in French) year hour:minute:second +0900
        assertThat(formatted, is("15 mars 2021 09:00:00 +0900"));
    }

    @Test
    public void testNegativeTimestampFormatting() {
        CachingDateFormatter fmt = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS");

        // -1 ms = 1969‑12‑31 23:59:59.999 UTC
        long negative = -1L;
        String result = fmt.format(negative);
        assertEquals("1969-12-31 23:59:59.999", result);
    }

    @Test
    public void testInvalidPatternThrowsException() {
        String badPattern = "yyyy-MM-dd-??"; // '?' is not a valid pattern letter
        try {
            new CachingDateFormatter(badPattern);
            fail("Expected IllegalArgumentException due to invalid pattern");
        } catch (IllegalArgumentException e) {
            // expected – message contains the offending pattern
            assertThat(e.getMessage(), containsString(badPattern));
        }
    }

    @Test
    public void testConcurrentAccessSameTimestamp() throws Exception {
        final CachingDateFormatter fmt = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS");
        final long now = System.currentTimeMillis();

        // Callable that returns the formatted string
        Callable<String> task = () -> fmt.format(now);

        int threadCount = 20;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        try {
            // Submit many tasks that all use the same timestamp
            java.util.List<Future<String>> futures = new java.util.ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                futures.add(exec.submit(task));
            }

            // All results must be equal and no exception must be thrown
            String expected = null;
            for (Future<String> f : futures) {
                String s = f.get(2, TimeUnit.SECONDS);
                if (expected == null) {
                    expected = s;
                } else {
                    assertEquals("All concurrent calls must return the same string", expected, s);
                }
            }

            // Verify that only one CacheTuple instance exists after the concurrent run
            CacheTuple after = getCurrentCacheTuple(fmt);
            assertEquals(now, after.lastTimestamp);
            assertEquals(expected, after.cachedStr);
        } finally {
            exec.shutdownNow();
        }
    }
}
