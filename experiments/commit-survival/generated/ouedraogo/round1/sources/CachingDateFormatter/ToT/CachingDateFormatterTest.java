package ch.qos.logback.core.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.ZoneId;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Comprehensive JUnit‑4 test suite for {@link CachingDateFormatter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with various combinations of pattern, zone and locale.</li>
 *   <li>Correct formatting of a timestamp.</li>
 *   <li>Cache behaviour – same millisecond returns the cached string, a new millisecond updates it.</li>
 *   <li>Handling of an illegal pattern.</li>
 *   <li>Thread‑safety of the CAS update (basic concurrency test).</li>
 * </ul>
 *
 * No mocking frameworks are used – all objects are created via the public API.
 */
public class CachingDateFormatterTest {

    private static final String PATTERN = "yyyy-MM-dd HH:mm:ss.SSS Z";
    private static final ZoneId UTC = ZoneId.of("UTC");
    private static final Locale US = Locale.US;

    private CachingDateFormatter formatter;

    @Before
    public void setUp() {
        // use a deterministic zone/locale for the majority of tests
        formatter = new CachingDateFormatter(PATTERN, UTC, US);
    }

    @After
    public void tearDown() {
        formatter = null;
    }

    /**
     * Verify that the formatter produces the same string as a direct
     * {@link DateTimeFormatter} with the same pattern, zone and locale.
     */
    @Test
    public void testFormatMatchesDirectDateTimeFormatter() {
        long now = System.currentTimeMillis();

        String expected = DateTimeFormatter.ofPattern(PATTERN)
                                            .withZone(UTC)
                                            .withLocale(US)
                                            .format(Instant.ofEpochMilli(now));

        String actual = formatter.format(now);
        assertEquals("Formatted string should match DateTimeFormatter output", expected, actual);
    }

    /**
     * When the same millisecond is formatted twice, the cached tuple instance must be reused.
     */
    @Test
    public void testSameTimestampUsesCache() {
        long now = System.currentTimeMillis();

        // first call populates the cache
        String first = formatter.format(now);
        CachingDateFormatter.CacheTuple afterFirst = formatter.atomicReference.get();

        // second call with the identical timestamp
        String second = formatter.format(now);
        CachingDateFormatter.CacheTuple afterSecond = formatter.atomicReference.get();

        assertEquals("Both formatted strings must be equal", first, second);
        // the cache tuple reference must be the same (no new object created)
        assertSame("Cache tuple should be reused for identical timestamp", afterFirst, afterSecond);
    }

    /**
     * When a different millisecond is formatted, the cache must be refreshed
     * with a new {@link CacheTuple} containing the new timestamp.
     */
    @Test
    public void testDifferentTimestampUpdatesCache() throws InterruptedException {
        long t1 = System.currentTimeMillis();
        String s1 = formatter.format(t1);
        CachingDateFormatter.CacheTuple tuple1 = formatter.atomicReference.get();

        // ensure the next timestamp is different
        Thread.sleep(1);
        long t2 = System.currentTimeMillis();
        assertNotEquals("Timestamps must differ for this test", t1, t2);

        String s2 = formatter.format(t2);
        CachingDateFormatter.CacheTuple tuple2 = formatter.atomicReference.get();

        assertNotEquals("Formatted strings for different timestamps should differ", s1, s2);
        assertNotSame("Cache tuple must be replaced when timestamp changes", tuple1, tuple2);
        assertEquals("Cache tuple must contain the new timestamp", t2, tuple2.lastTimestamp);
        assertEquals("Cache tuple must contain the new formatted string", s2, tuple2.cachedStr);
    }

    /**
     * The constructor should reject an illegal pattern by propagating the
     * {@link IllegalArgumentException} thrown by {@link DateTimeFormatter#ofPattern(String)}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidPatternThrows() {
        new CachingDateFormatter("invalid_pattern_@@@", UTC, US);
    }

    /**
     * Verify that the default constructor (no zone, no locale) falls back to
     * {@link ZoneId#systemDefault()} and {@link Locale#getDefault()}.
     * The test changes the default locale temporarily to ensure the formatter respects it.
     */
    @Test
    public void testDefaultZoneAndLocale() {
        Locale previousLocale = Locale.getDefault();
        try {
            Locale testLocale = Locale.FRANCE;
            Locale.setDefault(testLocale);
            ZoneId systemZone = ZoneId.systemDefault();

            CachingDateFormatter defaultFormatter = new CachingDateFormatter(PATTERN);
            long now = 1609459200123L; // 2021‑01‑01T00:00:00.123Z

            String expected = DateTimeFormatter.ofPattern(PATTERN)
                                                .withZone(systemZone)
                                                .withLocale(testLocale)
                                                .format(Instant.ofEpochMilli(now));

            String actual = defaultFormatter.format(now);
            assertEquals("Formatter with defaults must honour system zone and default locale", expected, actual);
        } finally {
            // restore original locale to avoid side effects for other tests
            Locale.setDefault(previousLocale);
        }
    }

    /**
     * Basic concurrency test: multiple threads call {@code format} with the same
     * timestamp and with different timestamps. The CAS update must never corrupt
     * the cache – after all threads finish, the cache should contain the result
     * for the *last* timestamp written.
     */
    @Test
    public void testConcurrentAccess() throws InterruptedException {
        final int threadCount = 20;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        final long base = System.currentTimeMillis();

        // Each thread will format base + its index (some will be equal, some not)
        for (int i = 0; i < threadCount; i++) {
            final long ts = base + (i % 3); // only three distinct timestamps
            new Thread(() -> {
                try {
                    startLatch.await(); // synchronize start
                    formatter.format(ts);
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        // release all threads
        startLatch.countDown();
        // wait for completion
        doneLatch.await();

        // The cache must contain the result for the *largest* timestamp that was written
        long expectedTimestamp = base + 2; // because i%3 yields 0,1,2 and the last thread writes 2
        CachingDateFormatter.CacheTuple finalTuple = formatter.atomicReference.get();
        assertEquals("Cache must hold the most recent timestamp after concurrent updates",
                     expectedTimestamp, finalTuple.lastTimestamp);
        // Verify that the cached string matches a direct formatter for that timestamp
        String expectedString = DateTimeFormatter.ofPattern(PATTERN)
                                                 .withZone(UTC)
                                                 .withLocale(US)
                                                 .format(Instant.ofEpochMilli(expectedTimestamp));
        assertEquals("Cached string must correspond to the most recent timestamp", expectedString, finalTuple.cachedStr);
    }
}
