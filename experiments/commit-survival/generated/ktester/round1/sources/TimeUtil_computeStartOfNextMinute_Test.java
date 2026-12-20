package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.Calendar;

class TimeUtil_computeStartOfNextMinute_Test {

    /**
     * Reproduces the original {@code testMinute} from {@code TimeUtilTest}.
     * The timestamps are taken from the original test and therefore
     * depend on the default JVM time‑zone, just like the production code.
     */
    @Test
    void testComputeStartOfNextMinute_originalValues() {
        // Mon Nov 20 18:05:17,522 CET 2006
        long now = 1164042317522L;
        // Mon Nov 20 18:06:00,000 CET 2006
        long expected = 1164042360000L;
        long computed = TimeUtil.computeStartOfNextMinute(now);
        // Verify the delta first (helps spotting arithmetic errors)
        assertEquals(expected - now, 1000 * 42 + 478, "Delta between now and expected should be 42 seconds and 478 ms");
        // Verify the absolute value
        assertEquals(expected, computed, "Computed start of next minute should match the expected timestamp");
    }

    /**
     * Edge‑case test: the epoch (0 ms) is exactly on a minute boundary.
     * The next minute should start at 60 000 ms.
     */
    @Test
    void testComputeStartOfNextMinute_epochBoundary() {
        // 1970‑01‑01T00:00:00.000Z
        long now = 0L;
        // 1970‑01‑01T00:01:00.000Z
        long expected = 60_000L;
        long computed = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected - now, 60_000L, "Delta from epoch to next minute should be exactly 60 000 ms");
        assertEquals(expected, computed, "Next minute after epoch should be 60 000 ms");
    }

    /**
     * Verify behaviour when the supplied time is already exactly at the start
     * of a minute (e.g., 12:34:00.000). The method should return the start of the
     * *following* minute.
     */
    @Test
    void testComputeStartOfNextMinute_alreadyOnMinuteBoundary() {
        // 2022‑03‑15T12:34:00.000 in the default time‑zone
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 15, 12, 34, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();
        // exactly one minute later
        long expected = now + 60_000L;
        long computed = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected, computed, "When input is on a minute boundary, the result should be one minute later");
    }

    /**
     * Parameterized test that covers the boundary and edge cases described in the
     * JSON test specification.
     *
     * <p>Each row contains:
     * <ul>
     *   <li>{@code now} – the input timestamp (in milliseconds)</li>
     *   <li>{@code expected} – the expected result; the special value {@code >now}
     *       is handled by a dedicated test method.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] now={0} → expected={1}")
    @CsvSource({ // Input at the Unix epoch (00:00:00.000) → 60 000 ms
    "0, 60000", // One millisecond before a minute boundary → round up to 60 000 ms
    "59999, 60000", // Exactly on a minute boundary → next minute starts at 120 000 ms
    "60000, 120000", // One millisecond before the epoch (negative timestamp) → rolls over to 0
    "-1, 0" })
    void testComputeStartOfNextMinute_boundaryCases(long now, long expected) {
        long computed = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected, computed, () -> String.format("For input %d the expected start of next minute is %d", now, expected));
    }

    /**
     * Special case for {@code Long.MAX_VALUE}. The method must either:
     * <ul>
     *   <li>return a value greater than the input (monotonic increase), or</li>
     *   <li>throw an {@link ArithmeticException} / {@link IllegalArgumentException}
     *       because the internal {@link Calendar} overflowed.</li>
     * </ul>
     *
     * <p>The test asserts that no unexpected exception escapes and that, when a
     * result is produced, it is strictly greater than the supplied {@code now}.</p>
     */
    @Test
    void testComputeStartOfNextMinute_maxLong() {
        long now = Long.MAX_VALUE;
        // The method may throw due to overflow; we capture both possibilities.
        try {
            long result = TimeUtil.computeStartOfNextMinute(now);
            // If we get a result, it must be greater than the input.
            assertTrue(result > now, "Result should be greater than Long.MAX_VALUE (i.e., overflow handling).");
        } catch (Exception e) {
            // Acceptable overflow‑related exceptions.
            assertTrue(e instanceof ArithmeticException || e instanceof IllegalArgumentException || e instanceof ArrayIndexOutOfBoundsException, "Expected an overflow‑related exception, but got: " + e);
        }
    }
}
