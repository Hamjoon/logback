package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.CachingDateFormatter.CacheTuple;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CachingDateFormatterTest {

    private Locale defaultLocale;
    private ZoneId defaultZone;

    @Before
    public void setUp() {
        // Preserve the original defaults so that we can restore them after the tests.
        defaultLocale = Locale.getDefault();
        defaultZone = ZoneId.systemDefault();

        // Use a known locale for deterministic results.
        Locale.setDefault(Locale.US);
    }

    @After
    public void tearDown() {
        Locale.setDefault(defaultLocale);
        // No reliable way to reset the system default zone, but we never depend on it
        // after the test suite finishes.
    }

    /**
     * Helper that formats an {@link Instant} using the same pattern, zone and locale
     * that {@link CachingDateFormatter} would use.
     */
    private String formatWithReference(String pattern, ZoneId zone, Locale locale, long epochMilli) {
        return java.time.format.DateTimeFormatter.ofPattern(pattern)
                .withZone(zone)
                .withLocale(locale)
                .format(Instant.ofEpochMilli(epochMilli));
    }

    @Test
    public void testDefaultConstructorUsesSystemZoneAndDefaultLocale() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS Z";
        long now = System.currentTimeMillis();

        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        String formatted = formatter.format(now);

        String expected = formatWithReference(pattern, ZoneId.systemDefault(), Locale.getDefault(), now);
        assertEquals("Default constructor should use system zone and default locale", expected, formatted);
    }

    @Test
    public void testConstructorWithExplicitZone() {
        String pattern = "yyyy-MM-dd HH:mm:ss Z";
        long epochMilli = 0L; // 1970-01-01T00:00:00Z

        ZoneId utc = ZoneId.of("UTC");
        ZoneId losAngeles = ZoneId.of("America/Los_Angeles");

        CachingDateFormatter utcFormatter = new CachingDateFormatter(pattern, utc);
        CachingDateFormatter laFormatter = new CachingDateFormatter(pattern, losAngeles);

        String utcResult = utcFormatter.format(epochMilli);
        String laResult = laFormatter.format(epochMilli);

        String expectedUtc = formatWithReference(pattern, utc, Locale.getDefault(), epochMilli);
        String expectedLa = formatWithReference(pattern, losAngeles, Locale.getDefault(), epochMilli);

        assertEquals(expectedUtc, utcResult);
        assertEquals(expectedLa, laResult);
        assertNotEquals("UTC and Los Angeles offsets must differ", utcResult, laResult);
    }

    @Test
    public void testConstructorWithExplicitZoneAndLocale() {
        String pattern = "dd MMM yyyy";
        long epochMilli = Instant.parse("2022-03-15T12:00:00Z").toEpochMilli();

        ZoneId utc = ZoneId.of("UTC");
        Locale french = Locale.FRENCH;
        Locale us = Locale.US;

        CachingDateFormatter frFormatter = new CachingDateFormatter(pattern, utc, french);
        CachingDateFormatter usFormatter = new CachingDateFormatter(pattern, utc, us);

        String frResult = frFormatter.format(epochMilli);
        String usResult = usFormatter.format(epochMilli);

        String expectedFr = formatWithReference(pattern, utc, french, epochMilli);
        String expectedUs = formatWithReference(pattern, utc, us, epochMilli);

        assertEquals(expectedFr, frResult);
        assertEquals(expectedUs, usResult);
        assertNotEquals("Month name must be locale‑dependent", frResult, usResult);
    }

    @Test
    public void testCachingSameTimestamp() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        long now = System.currentTimeMillis();

        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        String first = formatter.format(now);
        String second = formatter.format(now);

        // The strings must be equal and the cached timestamp must match the input.
        assertEquals(first, second);
        CacheTuple tuple = formatter.atomicReference.get();
        assertEquals("Cache timestamp must equal the supplied instant", now, tuple.lastTimestamp);
        assertEquals("Cached string must match the formatted result", first, tuple.cachedStr);
    }

    @Test
    public void testCacheUpdatesWhenTimestampChanges() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        long t1 = 1_600_000_000_000L; // some fixed instant
        long t2 = t1 + 1; // next millisecond

        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        String result1 = formatter.format(t1);
        CacheTuple tuple1 = formatter.atomicReference.get();

        String result2 = formatter.format(t2);
        CacheTuple tuple2 = formatter.atomicReference.get();

        assertNotEquals("Result must change when the timestamp changes", result1, result2);
        assertEquals("Cache timestamp should be updated to the new instant", t2, tuple2.lastTimestamp);
        assertEquals("Cached string must reflect the new timestamp", result2, tuple2.cachedStr);
        assertNotSame("CacheTuple instance should be replaced on timestamp change", tuple1, tuple2);
    }

    @Test
    public void testThreadSafetyWithConcurrentSameTimestamp() throws Exception {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS Z";
        ZoneId utc = ZoneId.of("UTC");
        CachingDateFormatter formatter = new CachingDateFormatter(pattern, utc);
        final long fixedInstant = 1_500_000_000_000L; // a stable instant

        final String[] results = new String[2];
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);

        Runnable task = () -> {
            try {
                startLatch.await(); // wait for the signal to start
                results[Integer.parseInt(Thread.currentThread().getName())] = formatter.format(fixedInstant);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };

        Thread t0 = new Thread(task, "0");
        Thread t1 = new Thread(task, "1");
        t0.start();
        t1.start();

        // Release both threads at the same time
        startLatch.countDown();
        // Wait for both to finish
        doneLatch.await();

        // Both threads must have received the same formatted string
        assertEquals("Both threads should see the same formatted value", results[0], results[1]);

        // The cache must reflect the fixed instant
        CacheTuple finalTuple = formatter.atomicReference.get();
        assertEquals(fixedInstant, finalTuple.lastTimestamp);
        assertEquals(results[0], finalTuple.cachedStr);
    }

    @Test
    public void testCacheTupleIsImmutable() {
        CacheTuple tuple = new CacheTuple(12345L, "cached");
        assertEquals(12345L, tuple.lastTimestamp);
        assertEquals("cached", tuple.cachedStr);
    }
}
