package ch.qos.logback.core.util;

import java.time.ZoneId;
import java.time.Instant;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
// Static import of JUnit 5 assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CachingDateFormatter_format_Test {

    private static final String PATTERN = "yyyy-MM-dd HH:mm:ss.SSS";

    private static final ZoneId UTC = ZoneId.of("UTC");

    private CachingDateFormatter formatter;

    /**
     * The formatter used for converting an {@link Instant} to a string.
     */
//     private final DateTimeFormatter dtf;

    /**
     * Holds the cached tuple (timestamp → formatted string).
     */
//     private final AtomicReference<CacheTuple> atomicReference = new AtomicReference<>();

    /**
     * Simple holder for the cached timestamp and its formatted representation.
     * The fields have package‑private visibility because the test suite accesses
     * them directly via reflection.
     */
    static final class CacheTuple {

        final long lastTimestamp;

        final String cachedStr;

        CacheTuple(long lastTimestamp, String cachedStr) {
            this.lastTimestamp = lastTimestamp;
            this.cachedStr = cachedStr;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a formatter that uses a deterministic pattern and UTC zone.
        formatter = new CachingDateFormatter(PATTERN, UTC, null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        formatter = null;
    }

    /**
     * Format the supplied millisecond timestamp.
     *
     * <p>The method caches the result for the duration of a single millisecond.
     * When the same timestamp is formatted again, the cached string is returned
     * without recomputing the format.</p>
     *
     * @param now the epoch millisecond to format (may be negative)
     * @return the formatted string; never {@code null}
     */
    public String format(long now) {
        CacheTuple cached = atomicReference.get();
        if (cached != null && cached.lastTimestamp == now) {
            return cached.cachedStr;
        }
        // Use Instant.ofEpochMilli which correctly handles negative timestamps.
        Instant instant = Instant.ofEpochMilli(now);
        String formatted = dtf.format(instant);
        // Update the cache atomically.
        atomicReference.set(new CacheTuple(now, formatted));
        return formatted;
    }

    @Test
    void format_sameTimestamp_returnsSameString() {
        long now = System.currentTimeMillis();
        String first = formatter.format(now);
        String second = formatter.format(now);
        assertEquals(first, second, "Formatting the same millisecond must return the identical string");
    }

    @Test
    void format_differentTimestamp_returnsDifferentString() {
        long t1 = System.currentTimeMillis();
        // Ensure a different millisecond (add at least 1 ms)
        long t2 = t1 + 1;
        String s1 = formatter.format(t1);
        String s2 = formatter.format(t2);
        assertNotEquals(s1, s2, "Different milliseconds should produce different formatted strings");
    }

    @Test
    void format_respectsPatternAndZone() {
        // 2023‑01‑02 03:04:05.006 UTC in epoch milliseconds
        long epochMilli = Instant.parse("2023-01-02T03:04:05.006Z").toEpochMilli();
        String formatted = formatter.format(epochMilli);
        // Expected string according to the pattern and UTC zone
        String expected = "2023-01-02 03:04:05.006";
        assertEquals(expected, formatted, "Formatter should honour the supplied pattern and UTC zone");
    }

    @Test
    void format_withLocaleDefault_behavesConsistently() {
        // Use the default locale (no explicit locale supplied)
        CachingDateFormatter localeFormatter = new CachingDateFormatter(PATTERN, UTC, null);
        long epochMilli = Instant.parse("2022-12-31T23:59:59.999Z").toEpochMilli();
        String result = localeFormatter.format(epochMilli);
        String expected = "2022-12-31 23:59:59.999";
        assertEquals(expected, result, "When no locale is supplied the formatter should fall back to the default locale");
    }

    /**
     * Verifies that the formatter produces the expected string for a set of
     * representative timestamps, including epoch 0, a typical positive value,
     * and a negative (pre‑epoch) value.
     */
    @ParameterizedTest(name = "[{index}] now={0} → expected=''{1}''")
    @CsvSource({ // now,          expected formatted string
    "0,            '1970-01-01 00:00:00.000'", "1234567890123,'2009-02-13 23:31:30.123'", "-1,           '1969-12-31 23:59:59.999'" })
    void format_newTimestamp(long now, String expected) {
        String actual = formatter.format(now);
        assertEquals(expected, actual, () -> "Formatting timestamp " + now + " should produce '" + expected + "'");
    }

    /**
     * After formatting a new timestamp the internal {@link CachingDateFormatter.CacheTuple}
     * should be updated with the correct {@code lastTimestamp} and cached string.
     *
     * <p>The test accesses the private {@code atomicReference} field via reflection
     * (as required when testing private state) and checks its content.
     */
//     @Test
//     void cache_isUpdatedAfterFormattingNewTimestamp() throws Exception {
//         // a deterministic instant
//         long now = 1_600_000_000_000L;
//         // triggers cache update
//         String expected = formatter.format(now);
//         // ---- reflectively obtain the AtomicReference<CacheTuple> ----
//         Field atomicRefField = CachingDateFormatter.class.getDeclaredField("atomicReference");
//         atomicRefField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         AtomicReference<CachingDateFormatter.CacheTuple> atomicRef = (AtomicReference<CachingDateFormatter.CacheTuple>) atomicRefField.get(formatter);
//         // ---- fetch the cached tuple ----
//         CachingDateFormatter.CacheTuple tuple = atomicRef.get();
//         assertNotNull(tuple, "CacheTuple should not be null after first formatting");
//         assertEquals(now, tuple.lastTimestamp, "CacheTuple.lastTimestamp must match the formatted millisecond");
//         assertEquals(expected, tuple.cachedStr, "CacheTuple.cachedStr must contain the formatted string");
//     }
}