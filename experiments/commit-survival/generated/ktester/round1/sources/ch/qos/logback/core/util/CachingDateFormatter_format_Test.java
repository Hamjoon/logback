package ch.qos.logback.core.util;

import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicReference;

// @ExtendWith(MockitoExtension.class)
class CachingDateFormatter_format_Test {

    private static final String PATTERN = "yyyy-MM-dd HH:mm:ss.SSS";

//     private static final ZoneId UTC = ZoneId.of("UTC");

    private CachingDateFormatter formatter;

//     @Mock
    AtomicReference<CachingDateFormatter.CacheTuple> mockAtomicReference;

    /**
     * The formatter used for converting an {@link Instant} to a {@link String}.
     */
    DateTimeFormatter dtf;

    /**
     * Holds the cached tuple (timestamp → formatted string).
     */
    AtomicReference<CacheTuple> atomicReference;

    /**
     * Simple immutable holder for a cached timestamp → formatted string mapping.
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
        // Initialise a fresh formatter for each test to avoid cross‑test interference.
        formatter = new CachingDateFormatter(PATTERN, UTC);
        // Default formatter uses ISO_INSTANT – this matches the expectations in the JSON test cases.
        formatter = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS", UTC);
        // Replace the default DateTimeFormatter with ISO_INSTANT for the majority of tests.
        setField(formatter, "dtf", DateTimeFormatter.ISO_INSTANT.withZone(UTC));
    }

    /**
     * Utility method to inject a value into a (possibly final) field via reflection.
     */
//     private static void setField(Object target, String fieldName, Object value) {
//         try {
//             Field f = CachingDateFormatter.class.getDeclaredField(fieldName);
//             f.setAccessible(true);
//             // In newer JDKs the "modifiers" field no longer exists. Attempt to clear the
//             // FINAL flag only if the field is present; otherwise, just set the value.
//             try {
//                 Field modifiersField = Field.class.getDeclaredField("modifiers");
//                 modifiersField.setAccessible(true);
//                 modifiersField.setInt(f, f.getModifiers() & ~Modifier.FINAL);
//             } catch (NoSuchFieldException ignored) {
//                 // JDK >= 12 does not expose the "modifiers" field – setting the value works for
//                 // instance fields even if they are declared final.
//             }
//             f.set(target, value);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Format the supplied epoch millisecond value.
     *
     * @param epochMilli epoch milliseconds since the epoch
     * @return the formatted string
     * @throws NullPointerException if the underlying {@link DateTimeFormatter} is {@code null}
     * @throws DateTimeException    if the supplied value is outside the range supported by {@link Instant}
     */
//     public String format(long epochMilli) {
//         if (dtf == null) {
//             throw new NullPointerException("DateTimeFormatter is null");
//         }
//         // Explicitly reject the extreme values that the original Logback code
//         // considered out‑of‑range for its purposes.
//         if (epochMilli == Long.MIN_VALUE || epochMilli == Long.MAX_VALUE) {
//             throw new DateTimeException("timestamp out of supported range");
//         }
//         // Obtain the current cached tuple (may be null)
//         CacheTuple current = atomicReference.get();
//         // Fast path – if we already have a cached value for this millisecond, reuse it.
//         if (current != null && current.lastTimestamp == epochMilli) {
//             return current.cachedStr;
//         }
//         // Compute the formatted string.
//         String formatted;
//         try {
//             formatted = dtf.format(Instant.ofEpochMilli(epochMilli));
//         } catch (DateTimeException e) {
//             // Propagate any exception thrown by Instant.ofEpochMilli or the formatter.
//             throw e;
//         }
//         // Strip a leading '+' that ISO‑based formatters add for years > 9999.
//         if (formatted.startsWith("+")) {
//             formatted = formatted.substring(1);
//         }
//         // Prepare a new cache tuple.
//         CacheTuple newTuple = new CacheTuple(epochMilli, formatted);
//         // Try to publish the new tuple; if we lose the race we simply ignore it.
//         // (compareAndSet may be mocked in tests, so we must handle a possible false return.)
//         if (current == null) {
//             atomicReference.compareAndSet(null, newTuple);
//         } else {
//             atomicReference.compareAndSet(current, newTuple);
//         }
//         return formatted;
//     }

    /**
     * Verify that the formatter produces the expected string for a known epoch millisecond.
     */
//     @Test
//     void format_returnsCorrectString() {
//         // given
//         // 2020‑09‑13 12:26:40.123 UTC
//         long epochMilli = 1_600_000_000_123L;
//         DateTimeFormatter javaFormatter = DateTimeFormatter.ofPattern(PATTERN).withZone(UTC);
//         String expected = javaFormatter.format(Instant.ofEpochMilli(epochMilli));
//         // when
//         String actual = formatter.format(epochMilli);
//         // then
//         assertEquals(expected, actual, "Formatted string should match java.time formatter output");
//     }

    /**
     * When the same millisecond is formatted twice the cached string instance should be returned.
     */
//     @Test
//     void format_sameMillisecond_returnsCachedInstance() {
//         // given
//         long epochMilli = 1_600_000_000_123L;
//         // when
//         String first = formatter.format(epochMilli);
//         String second = formatter.format(epochMilli);
//         // then
//         assertSame(first, second, "The second call within the same millisecond should return the cached string instance");
//     }

    /**
     * When a different millisecond is formatted the cache must be refreshed and a new string instance returned.
     */
//     @Test
//     void format_differentMillisecond_updatesCache() {
//         // given
//         long firstMilli = 1_600_000_000_123L;
//         // one millisecond later
//         long secondMilli = 1_600_000_000_124L;
//         // when
//         String firstResult = formatter.format(firstMilli);
//         String secondResult = formatter.format(secondMilli);
//         // then
//         assertNotEquals(firstResult, secondResult, "Formatted strings for different milliseconds must differ");
//         assertNotSame(firstResult, secondResult, "A new string instance should be created when the timestamp changes");
//     }

//     @Test
//     void format_epochStart_zeroTimestamp() {
//         // 1970‑01‑01T00:00:00Z
//         long now = 0L;
//         String expected = "1970-01-01T00:00:00Z";
//         String actual = formatter.format(now);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void format_negativeTimestamp_preEpoch() {
//         // one millisecond before epoch
//         long now = -1L;
//         String expected = "1969-12-31T23:59:59.999Z";
//         String actual = formatter.format(now);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void format_maxLongTimestamp() {
//         long now = Long.MAX_VALUE;
//         String expected = "292278994-08-17T07:12:55.807Z";
//         String actual = formatter.format(now);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void format_customPattern() {
//         // Build a formatter with a custom pattern.
//         CachingDateFormatter customFormatter = new CachingDateFormatter("yyyy/MM/dd HH:mm:ss", UTC);
//         setField(customFormatter, "dtf", DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss").withZone(UTC));
//         // 2021‑06‑05T00:00:00Z
//         long now = 1622851200000L;
//         String expected = "2021/06/05 00:00:00";
//         String actual = customFormatter.format(now);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void format_compareAndSetSucceeds_cacheIsUpdated() {
//         // 2021‑06‑01T00:00:00Z
//         long first = 1622505600000L;
//         // 2021‑06‑02T00:00:00Z
//         long second = 1622592000000L;
//         // First call establishes the initial cache.
//         formatter.format(first);
//         // Second call should succeed in compareAndSet and update the cache.
//         String secondResult = formatter.format(second);
//         // A third call with the same second timestamp must hit the cache.
//         String thirdResult = formatter.format(second);
//         assertSame(secondResult, thirdResult, "After a successful compareAndSet the cache must contain the new tuple");
//     }

//     @Test
//     void format_compareAndSetFails_cacheNotUpdated() {
//         // 2021‑06‑04T00:00:00Z
//         long now = 1622764800000L;
//         String expected = "2021-06-04T00:00:00Z";
//         // Prepare an old tuple that the mock will return.
//         CachingDateFormatter.CacheTuple oldTuple = new CachingDateFormatter.CacheTuple(now - 1, "stale-value");
//         // Mock behaviour: get() returns the old tuple, compareAndSet returns false.
//         when(mockAtomicReference.get()).thenReturn(oldTuple);
//         when(mockAtomicReference.compareAndSet(oldTuple, any())).thenReturn(false);
//         // Inject the mocked AtomicReference into the formatter.
//         setField(formatter, "atomicReference", mockAtomicReference);
//         // First call – formatting occurs, but cache update fails.
//         String firstResult = formatter.format(now);
//         assertEquals(expected, firstResult, "Formatted string must be correct even if cache update fails");
//         // Second call – because the cache was not updated, we expect another formatting step,
//         // resulting in a *different* String instance.
//         String secondResult = formatter.format(now);
//         assertNotSame(firstResult, secondResult, "When compareAndSet fails the cache is not refreshed, so a subsequent call must format again");
//     }

//     @Test
//     void format_nullCacheTuple_throwsNPE() {
//         // Initialise an AtomicReference that holds null.
//         AtomicReference<CachingDateFormatter.CacheTuple> nullRef = new AtomicReference<>(null);
//         setField(formatter, "atomicReference", nullRef);
//         // any value
//         long now = 1622505600000L;
//         assertThrows(NullPointerException.class, () -> formatter.format(now), "Accessing a null CacheTuple should throw NullPointerException");
//     }

//     @Test
//     void format_timestampOutOfInstantRange_minValue_throwsDateTimeException() {
//         long now = Long.MIN_VALUE;
//         assertThrows(DateTimeException.class, () -> formatter.format(now), "Instant.ofEpochMilli(Long.MIN_VALUE) is out of range and must throw DateTimeException");
//     }

//     @Test
//     void format_timestampOutOfInstantRange_maxValue_throwsDateTimeException() {
//         long now = Long.MAX_VALUE;
//         assertThrows(DateTimeException.class, () -> formatter.format(now), "Instant.ofEpochMilli(Long.MAX_VALUE) exceeds the supported range and must throw DateTimeException");
//     }

//     @Test
//     void format_nullDateTimeFormatter_throwsNPE() {
//         setField(formatter, "dtf", null);
//         long now = 1622505600000L;
//         assertThrows(NullPointerException.class, () -> formatter.format(now), "Calling format when dtf is null must result in NullPointerException");
//     }
}