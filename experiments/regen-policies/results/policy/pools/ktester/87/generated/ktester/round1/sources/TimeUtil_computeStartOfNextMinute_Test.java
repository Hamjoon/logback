package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.TimeZone;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeUtil_computeStartOfNextMinute_Test {

    /**
     * Holds the original default time‑zone so we can restore it after the tests.
     */
    private static TimeZone originalDefaultTimeZone;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original default zone and enforce UTC for deterministic results.
        originalDefaultTimeZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone to avoid side‑effects on other tests.
        TimeZone.setDefault(originalDefaultTimeZone);
    }

    /**
     * Helper mirroring the one used in {@code TimeUtilTest}. It is not required for
     * the minute test but is kept for completeness and potential reuse.
     */
    private long correctBasedOnTimeZone(long gmtLong) {
        int offset = TimeZone.getDefault().getRawOffset();
        return gmtLong - offset;
    }

    /**
     * Supplies the test data for {@link #testComputeStartOfNextMinute_parameterized}.
     * All timestamps are expressed in UTC milliseconds since the epoch.
     */
    private static Stream<Arguments> provideComputeStartOfNextMinuteCases() {
        return Stream.of(// Typical timestamp (2023-03-15 12:34:45.123 UTC)
        Arguments.of(1678881285123L, 1678881300000L, "Typical timestamp (2023-03-15 12:34:45.123 UTC) → next minute start 12:35:00.000 UTC"), // Input exactly on a minute boundary (2023-03-15 12:34:00.000 UTC)
        Arguments.of(1678881240000L, 1678881300000L, "Exact minute boundary (2023-03-15 12:34:00.000 UTC) → next minute start 12:35:00.000 UTC"), // Just before the end of an hour (2023-03-15 12:59:59.999 UTC)
        Arguments.of(1678883999999L, 1678884000000L, "Just before hour roll‑over (2023-03-15 12:59:59.999 UTC) → 13:00:00.000 UTC"), // Just before midnight (2023-03-15 23:59:59.999 UTC)
        Arguments.of(1678924799999L, 1678924800000L, "Just before day roll‑over (2023-03-15 23:59:59.999 UTC) → 2023-03-16 00:00:00.000 UTC"), // Spring‑forward DST transition (America/New_York) expressed in UTC:
        // 2023-03-12 01:59:30 EST = 2023-03-12 06:59:30 UTC
        Arguments.of(1678604370000L, 1678604400000L, "Spring‑forward DST (2023-03-12 01:59:30 EST → 06:59:30 UTC) → 07:00:00 UTC"), // Fall‑back DST transition (America/New_York) expressed in UTC:
        // 2023-11-05 01:59:30 EDT = 2023-11-05 05:59:30 UTC
        Arguments.of(1699077570000L, 1699077600000L, "Fall‑back DST (2023-11-05 01:59:30 EDT → 05:59:30 UTC) → 06:00:00 UTC"), // Epoch start
        Arguments.of(0L, 60_000L, "Epoch start (1970‑01‑01 00:00:00.000 UTC) → next minute start 00:01:00.000 UTC"), // One millisecond before epoch
        Arguments.of(-1L, 0L, "One millisecond before epoch (1969‑12‑31 23:59:59.999 UTC) → rounded up to epoch 0 ms"));
    }

    /**
     * Replicates the original {@code testMinute} from {@code TimeUtilTest}.
     * The timestamps were generated for the default JVM time‑zone used by the
     * Logback test suite (CET). If the test is executed in a different zone the
     * hard‑coded values will still be valid because {@link Calendar#getInstance()}
     * respects the default zone.
     */
    @Test
    void testComputeStartOfNextMinute_basic() {
        // Mon Nov 20 18:05:17,522 CET 2006  -> 1164042317522L (UTC equivalent)
        long now = 1164042317522L;
        // Mon Nov 20 18:06:00,000 CET 2006  -> 1164042360000L (UTC equivalent)
        long expected = 1164042360000L;
        long computed = TimeUtil.computeStartOfNextMinute(now);
        // Verify the delta first (mirrors the original test style)
        assertEquals(expected - now, 1000 * 42 + 478);
        // Then verify the absolute value
        assertEquals(expected, computed);
    }

    /**
     * Edge case: the supplied instant is already exactly at the start of a minute.
     * The method should return the start of the *next* minute (i.e. +60 000 ms).
     */
    @Test
    void testComputeStartOfNextMinute_atExactMinuteBoundary() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(0);
        cal.set(2021, Calendar.JANUARY, 1, 12, 34, 0);
        cal.set(Calendar.MILLISECOND, 0);
        // 2021‑01‑01 12:34:00.000 in the default TZ
        long now = cal.getTimeInMillis();
        // one minute later
        long expected = now + 60_000L;
        long computed = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected, computed);
    }

    /**
     * Parameterized test that covers a comprehensive set of scenarios supplied
     * via the JSON test case list. The cases include:
     * <ul>
     *   <li>Typical timestamps</li>
     *   <li>Exact minute boundaries</li>
     *   <li>End‑of‑hour and end‑of‑day roll‑overs</li>
     *   <li>Spring‑forward and fall‑back DST transitions (in America/New_York,
     *       expressed as UTC instants)</li>
     *   <li>Epoch edge cases (0 and -1 ms)</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideComputeStartOfNextMinuteCases")
    void testComputeStartOfNextMinute_parameterized(long now, long expected, String description) {
        long computed = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected, computed, () -> "Failed for case: " + description);
    }
}
