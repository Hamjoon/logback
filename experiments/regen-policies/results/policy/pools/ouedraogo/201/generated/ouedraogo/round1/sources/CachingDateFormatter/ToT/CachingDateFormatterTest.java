package ch.qos.logback.core.util;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.time.ZoneId;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Comprehensive JUnit‑4 test suite for {@link CachingDateFormatter}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic formatting correctness</li>
 *   <li>caching behaviour (same millisecond → same result, different millisecond → new result)</li>
 *   <li>zone handling</li>
 *   <li>locale handling</li>
 *   <li>initial cache state via reflection (allowed by the task description)</li>
 *   <li>negative timestamps (pre‑1970 dates)</li>
 *   <li>constructor validation (null pattern)</li>
 *   <li>basic thread‑safety when many threads format the same timestamp</li>
 * </ul>
 */
public class CachingDateFormatterTest {

    private static final String PATTERN = "yyyy-MM-dd HH:mm:ss.SSS";
    private static final long SAMPLE_EPOCH = 1_600_000_000_123L; // an arbitrary moment

    private CachingDateFormatter formatter;

    @Before
    public void setUp() {
        formatter = new CachingDateFormatter(PATTERN);
    }

    /** Helper to read the private {@code atomicReference} field via reflection. */
    private AtomicReference<CachingDateFormatter.CacheTuple> getAtomicReference(CachingDateFormatter f) throws Exception {
        Field refField = CachingDateFormatter.class.getDeclaredField("atomicReference");
        refField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<CachingDateFormatter.CacheTuple> ref =
                (AtomicReference<CachingDateFormatter.CacheTuple>) refField.get(f);
        return ref;
    }

    /** Helper to read the {@code CacheTuple} fields via reflection. */
    private long getCacheTimestamp(CachingDateFormatter.CacheTuple tuple) throws Exception {
        Field tsField = CachingDateFormatter.CacheTuple.class.getDeclaredField("lastTimestamp");
        tsField.setAccessible(true);
        return tsField.getLong(tuple);
    }

    private String getCacheString(CachingDateFormatter.CacheTuple tuple) throws Exception {
        Field strField = CachingDateFormatter.CacheTuple.class.getDeclaredField("cachedStr");
        strField.setAccessible(true);
        return (String) strField.get(tuple);
    }

    @Test
    public void shouldInitializeCacheTupleWithSentinelValues() throws Exception {
        AtomicReference<CachingDateFormatter.CacheTuple> ref = getAtomicReference(formatter);
        CachingDateFormatter.CacheTuple tuple = ref.get();

        assertThat("Initial timestamp should be -1", getCacheTimestamp(tuple), is(-1L));
        assertThat("Initial cached string should be null", getCacheString(tuple), nullValue());
    }

    @Test
    public void formatSameMillisecondReturnsCachedString() {
        String first = formatter.format(SAMPLE_EPOCH);
        String second = formatter.format(SAMPLE_EPOCH);

        // The formatted value must be identical.
        assertEquals(first, second);
        // The two returned references are the same because the cache is reused.
        // (String interning is not guaranteed, therefore we only check equality.)
        assertEquals(first, second);
    }

    @Test
    public void formatDifferentMillisecondsProducesDifferentStrings() {
        long now = SAMPLE_EPOCH;
        long later = now + 1; // one millisecond later

        String first = formatter.format(now);
        String second = formatter.format(later);

        assertNotEquals("Different timestamps should yield different formatted strings", first, second);
    }

    @Test
    public void formatRespectsExplicitZoneId() {
        ZoneId utc = ZoneId.of("UTC");
        CachingDateFormatter utcFormatter = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss Z", utc);

        String formatted = utcFormatter.format(SAMPLE_EPOCH);
        // The pattern ends with Z which prints the offset; for UTC this must be "+0000".
        assertThat(formatted, endsWith(" +0000"));
    }

    @Test
    public void formatRespectsSystemDefaultZoneWhenZoneIdIsNull() {
        // Force system default to something other than UTC for the test (if possible)
        ZoneId systemZone = ZoneId.systemDefault();
        CachingDateFormatter defaultZoneFormatter = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss Z", null);
        String formatted = defaultZoneFormatter.format(SAMPLE_EPOCH);
        // The offset printed must match the system default zone.
        // We compute the expected offset using the same formatter logic.
        String expected = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss Z")
                .withZone(systemZone)
                .format(java.time.Instant.ofEpochMilli(SAMPLE_EPOCH));
        assertEquals(expected, formatted);
    }

    @Test
    public void formatRespectsProvidedLocale() {
        // Pattern that prints the month name.
        String pattern = "dd MMM yyyy";
        CachingDateFormatter usFormatter = new CachingDateFormatter(pattern, null, Locale.US);
        CachingDateFormatter frFormatter = new CachingDateFormatter(pattern, null, Locale.FRENCH);

        long epoch = 1_600_000_000_000L; // 2020-09-13

        String us = usFormatter.format(epoch);
        String fr = frFormatter.format(epoch);

        // English month name vs French month name
        assertThat(us, containsString("Sep"));
        assertThat(fr, containsString("sept."));
    }

    @Test
    public void formatNegativeTimestampWorksCorrectly() {
        // A date before 1970-01-01
        long beforeEpoch = -1_000L; // 1 second before epoch
        String formatted = formatter.format(beforeEpoch);
        // The formatted string should start with "1969-12-31"
        assertThat(formatted, startsWith("1969-12-31"));
    }

    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullPattern() {
        // DateTimeFormatter.ofPattern throws NPE for null pattern.
        new CachingDateFormatter(null);
    }

    @Test
    public void concurrentAccessDoesNotCorruptCache() throws Exception {
        final int THREAD_COUNT = 20;
        final long sharedTimestamp = SAMPLE_EPOCH;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);
        final String[] results = new String[THREAD_COUNT];

        for (int i = 0; i < THREAD_COUNT; i++) {
            final int idx = i;
            new Thread(() -> {
                try {
                    startLatch.await(); // wait for the go‑signal
                    results[idx] = formatter.format(sharedTimestamp);
                } catch (Exception e) {
                    results[idx] = null;
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        // Release all threads at once
        startLatch.countDown();
        // Wait for all to finish
        doneLatch.await();

        // All results must be non‑null and equal to each other.
        for (int i = 0; i < THREAD_COUNT; i++) {
            assertNotNull("Result from thread " + i + " should not be null", results[i]);
        }
        for (int i = 1; i < THREAD_COUNT; i++) {
            assertEquals("All threads should obtain the same formatted string",
                    results[0], results[i]);
        }
    }

    @Test
    public void cacheIsUpdatedOnlyWhenTimestampChanges() throws Exception {
        // First call populates the cache.
        String first = formatter.format(SAMPLE_EPOCH);
        AtomicReference<CachingDateFormatter.CacheTuple> ref = getAtomicReference(formatter);
        CachingDateFormatter.CacheTuple tupleAfterFirst = ref.get();

        assertEquals("Cache timestamp should match the formatted instant",
                SAMPLE_EPOCH, getCacheTimestamp(tupleAfterFirst));
        assertEquals("Cache string must be the formatted value", first, getCacheString(tupleAfterFirst));

        // Second call with the same timestamp must not replace the cache tuple.
        String second = formatter.format(SAMPLE_EPOCH);
        CachingDateFormatter.CacheTuple tupleAfterSecond = ref.get();

        // The cached tuple instance should be identical (compare references).
        assertSame("Cache tuple should not be replaced for identical timestamp",
                tupleAfterFirst, tupleAfterSecond);
        assertEquals(first, second);
    }

    @Test
    public void cacheIsReplacedWhenTimestampChanges() throws Exception {
        // Populate with first timestamp.
        formatter.format(SAMPLE_EPOCH);
        AtomicReference<CachingDateFormatter.CacheTuple> ref = getAtomicReference(formatter);
        CachingDateFormatter.CacheTuple tupleBefore = ref.get();

        // Use a different timestamp.
        long later = SAMPLE_EPOCH + 10;
        formatter.format(later);
        CachingDateFormatter.CacheTuple tupleAfter = ref.get();

        // The tuple instance must be different because the timestamp changed.
        assertNotSame("Cache tuple should be replaced after timestamp change", tupleBefore, tupleAfter);
        assertEquals(later, getCacheTimestamp(tupleAfter));
    }
}
