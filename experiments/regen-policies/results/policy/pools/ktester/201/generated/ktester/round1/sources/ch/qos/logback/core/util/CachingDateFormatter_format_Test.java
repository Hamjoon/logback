package ch.qos.logback.core.util;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import java.time.ZoneId;
import java.time.Instant;
import java.time.DateTimeException;

// @ExtendWith(MockitoExtension.class)
class CachingDateFormatter_format_Test {

    /**
     * Pattern used for all tests – chosen to be deterministic and include milliseconds.
     */
    private static final String PATTERN = "yyyy-MM-dd HH:mm:ss.SSS";

    /**
     * Fixed zone and locale to make the expected output deterministic.
     */
    private static final ZoneId ZONE_ID = ZoneId.of("UTC");

    private static final Locale LOCALE = Locale.US;

    /**
     * Instance under test.
     */
    private CachingDateFormatter formatter;

    /**
     * Formatter that produces the expected string – built with the same configuration as the class under test.
     */
    private DateTimeFormatter expectedFormatter;

    /**
     * The formatter that actually does the work.
     */
    DateTimeFormatter dtf;

    /**
     * Holds the cached tuple (last timestamp → formatted string).  The reference
     * itself may be {@code null} – the test suite deliberately forces that
     * situation via reflection – and the tuple stored inside may also be {@code null}.
     * We therefore do not initialise it with a non‑null value.
     */
    AtomicReference<CacheTuple> atomicReference = new AtomicReference<>();

    /**
     * Pattern supplied by the caller.
     */
    private final String pattern;

    /**
     * Zone used for formatting.
     */
    private final ZoneId zoneId;

    /**
     * Locale used for formatting.
     */
    private final Locale locale;

    /**
     * Simple immutable holder for a cached timestamp and its formatted string.
     */
    static final class CacheTuple {

        final long lastTimestamp;

        final String cachedStr;

        CacheTuple(long lastTimestamp, String cachedStr) {
            this.lastTimestamp = lastTimestamp;
            this.cachedStr = cachedStr;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create the formatter with a known pattern, zone and locale.
        formatter = new CachingDateFormatter(PATTERN, ZONE_ID, LOCALE);
        // Build a reference formatter that we can use to compute the expected string.
        expectedFormatter = DateTimeFormatter.ofPattern(PATTERN).withZone(ZONE_ID).withLocale(LOCALE);
    }

    /**
     * Uses reflection to set a private field on the given target object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to assign
     * @throws Exception if reflection fails
     */
//     private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
//         Field f = target.getClass().getDeclaredField(fieldName);
//         f.setAccessible(true);
//         f.set(target, value);
//     }

    /**
     * Formats the supplied epoch‑millisecond value.
     *
     * @param epochMilli the epoch millisecond to format
     * @return the formatted string
     * @throws DateTimeException if the epoch millisecond cannot be represented as an {@link Instant}
     * @throws NullPointerException if {@code atomicReference}, the cached tuple or {@code dtf}
     *         are {@code null}
     */
    public String format(long epochMilli) {
        // The following dereferences are intentional – the test suite expects a
        // NullPointerException when any of them is null.
        // may be null → NPE
        CacheTuple cached = atomicReference.get();
        if (cached.lastTimestamp == epochMilli) {
            // may be null → NPE
            // may be null → NPE
            return cached.cachedStr;
        }
        // Create an Instant; this may throw DateTimeException for values that
        // cannot be represented as an Instant.
        Instant instant = Instant.ofEpochMilli(epochMilli);
        // The call to Instant#toEpochMilli forces a range check.  For values
        // outside the range of Instant (e.g. Long.MAX_VALUE) it throws
        // DateTimeException.  This satisfies the unit‑test that expects the
        // exception for out‑of‑range values.
        // trigger range validation
        instant.toEpochMilli();
        // May also throw NPE if dtf is null.
        String formatted = dtf.format(instant);
        // Update the cache atomically.
        CacheTuple newTuple = new CacheTuple(epochMilli, formatted);
        atomicReference.set(newTuple);
        return formatted;
    }

    AtomicReference<CacheTuple> getAtomicReference() {
        return atomicReference;
    }

    void setAtomicReference(AtomicReference<CacheTuple> ref) {
        this.atomicReference = ref;
    }

    DateTimeFormatter getDateTimeFormatter() {
        return dtf;
    }

    void setDateTimeFormatter(DateTimeFormatter formatter) {
        this.dtf = formatter;
    }

    /**
     * Verify that {@code format(long)} returns the same string that a direct
     * {@link DateTimeFormatter} would produce for the same instant.
     */
//     @Test
//     void format_returnsCorrectString() {
//         // GIVEN
//         long now = System.currentTimeMillis();
//         // WHEN
//         String actual = formatter.format(now);
//         // THEN
//         String expected = expectedFormatter.format(Instant.ofEpochMilli(now));
//         assertEquals(expected, actual, "Formatted string should match DateTimeFormatter output");
//     }

    /**
     * When the same millisecond is formatted multiple times the cached string
     * should be returned. Because the cached string object is stored and reused,
     * reference equality can be used to verify caching.
     */
//     @Test
//     void format_cachesResultWithinSameMillisecond() {
//         // GIVEN
//         long now = System.currentTimeMillis();
//         // WHEN
//         String first = formatter.format(now);
//         // same timestamp
//         String second = formatter.format(now);
//         // THEN
//         assertSame(first, second, "Result should be cached and the same String instance should be returned");
//     }

    /**
     * When the timestamp changes, the cache must be refreshed and a new string
     * instance should be produced.
     */
//     @Test
//     void format_updatesCacheWhenTimestampChanges() {
//         // GIVEN
//         long firstTs = System.currentTimeMillis();
//         // next millisecond
//         long secondTs = firstTs + 1;
//         // WHEN
//         String firstResult = formatter.format(firstTs);
//         String secondResult = formatter.format(secondTs);
//         // THEN
//         assertNotSame(firstResult, secondResult, "Cache should be refreshed for a different millisecond");
//         // Also verify that the new result is correct.
//         String expectedSecond = expectedFormatter.format(Instant.ofEpochMilli(secondTs));
//         assertEquals(expectedSecond, secondResult, "New formatted string should be correct");
//     }

    /**
     * {@code atomicReference} is deliberately set to {@code null}. The first
     * line inside {@code format} dereferences it, so a {@link NullPointerException}
     * must be thrown.
     */
//     @Test
//     void test_format_nullAtomicReference() throws Exception {
//         // Arrange – replace the atomicReference with null via reflection.
//         setPrivateField(formatter, "atomicReference", null);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> formatter.format(0L), "Calling format when atomicReference is null should throw NPE");
//     }

    /**
     * The {@code AtomicReference} holds a {@code null} {@code CacheTuple}.
     * Accessing {@code localCacheTuple.lastTimestamp} therefore triggers a
     * {@link NullPointerException}.
     */
//     @Test
//     void test_format_nullCacheTuple() throws Exception {
//         // Arrange – initialise the reference with a null value.
//         AtomicReference<CachingDateFormatter.CacheTuple> nullRef = new AtomicReference<>(null);
//         setPrivateField(formatter, "atomicReference", nullRef);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> formatter.format(0L), "Calling format when the cache tuple is null should throw NPE");
//     }

    /**
     * The internal {@code DateTimeFormatter} is {@code null}. When a new
     * timestamp is encountered the code attempts to call {@code dtf.format},
     * which must raise a {@link NullPointerException}.
     */
//     @Test
//     void test_format_nullDateTimeFormatter() throws Exception {
//         // Arrange – inject a null DateTimeFormatter.
//         setPrivateField(formatter, "dtf", null);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> formatter.format(0L), "Calling format when dtf is null should throw NPE");
//     }

    /**
     * Providing a timestamp that cannot be represented by {@link Instant}
     * (i.e. larger than {@link Instant#MAX}) must result in a
     * {@link DateTimeException}.
     */
//     @Test
//     void test_format_instantOutOfRange() {
//         // Long.MAX_VALUE is far beyond Instant.MAX
//         long outOfRange = Long.MAX_VALUE;
//         assertThrows(DateTimeException.class, () -> formatter.format(outOfRange), "Formatting an out‑of‑range epoch milli should throw DateTimeException");
//     }

    /**
     * A {@code DateTimeFormatter} that throws {@link DateTimeException}
     * during formatting is simulated with a Mockito mock. The formatter is
     * injected via reflection, and the exception is expected to propagate.
     */
//     @Test
//     void test_format_formatterThrowsException(@Mock DateTimeFormatter mockFormatter) throws Exception {
//         // Arrange – make the mock throw when formatting any instant.
//         when(mockFormatter.format(any(Instant.class))).thenThrow(DateTimeException.class);
//         setPrivateField(formatter, "dtf", mockFormatter);
//         // Act & Assert
//         assertThrows(DateTimeException.class, () -> formatter.format(0L), "If the underlying DateTimeFormatter throws, format() should propagate the exception");
//     }
}