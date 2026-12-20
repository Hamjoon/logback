package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Calendar;
import java.util.Date;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeUtil_computeStartOfNextMinute_Test {

    /**
     * Supplies the test data extracted from the JSON description.
     */
    private static Stream<Arguments> provideComputeStartOfNextMinuteCases() {
        return Stream.of(// Epoch start – next minute is at 60 000 ms
        Arguments.of(0L, 60_000L, "Epoch start (1970‑01‑01 00:00:00.000). The next minute starts exactly at 60 000 ms."), // One millisecond before the first minute boundary
        Arguments.of(59_999L, 60_000L, "One millisecond before the first minute boundary. Method should round up to the start of the next minute (60 000 ms)."), // Exactly on a minute boundary – should advance to the following minute
        Arguments.of(60_000L, 120_000L, "Exactly on a minute boundary (00:01:00.000). The next minute starts at 120 000 ms."), // Just before the end of an hour – rolls over to next hour as well
        Arguments.of(3_599_999L, 3_600_000L, "Just before the end of an hour (00:59:59.999). The next minute is also the start of the next hour (3 600 000 ms)."), // Just before midnight – rolls over to next day
        Arguments.of(86_399_999L, 86_400_000L, "Just before midnight (23:59:59.999). The next minute rolls over to the next day (86 400 000 ms)."), // One millisecond before the epoch – after truncation and adding a minute we land on epoch
        Arguments.of(-1L, 0L, "One millisecond before the epoch (1969‑12‑31 23:59:59.999). After truncating seconds/millis and adding a minute, the result is the epoch start (0 ms)."), // Arbitrary timestamp – round up to the start of the 21st minute
        Arguments.of(1_234_567L, 1_260_000L, "Arbitrary timestamp (20 min 34 sec 567 ms). The method should round up to the start of the 21st minute (1 260 000 ms)."));
    }

    /**
     * Verifies that the method correctly rounds up to the start of the next
     * minute, discarding seconds and milliseconds.
     *
     * The reference timestamps are taken from the original Logback test suite
     * (CET/GMT‑dependent values are not required for the minute calculation).
     */
    @Test
    void testComputeStartOfNextMinute() {
        // Given: a moment inside a minute (Mon Nov 20 18:05:17,522 CET 2006)
        long now = 1164042317522L;
        // When: we compute the start of the next minute
        long computed = TimeUtil.computeStartOfNextMinute(now);
        // Then: the result should be Mon Nov 20 18:06:00,000 CET 2006
        long expected = 1164042360000L;
        // The difference between the expected and the original instant is
        // 42 seconds + 478 milliseconds = 42,478 ms.
        assertEquals(expected - now, 1000L * 42 + 478, "The delta between now and the expected start of next minute is wrong.");
        // The method must return the exact expected epoch millisecond value.
        assertEquals(expected, computed, "computeStartOfNextMinute did not return the expected timestamp.");
    }

    /**
     * Edge case: when the supplied instant is already exactly at a minute
     * boundary, the method should move forward to the *next* minute.
     */
    @Test
    void testExactlyOnMinuteBoundary() {
        // Given: an instant that is precisely at the start of a minute
        Calendar cal = Calendar.getInstance();
        // epoch 1970‑01‑01 00:00:00.000
        cal.setTimeInMillis(0L);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        // 0
        long now = cal.getTimeInMillis();
        // When
        long computed = TimeUtil.computeStartOfNextMinute(now);
        // Then: should be 60 000 ms later (the start of the next minute)
        long expected = 60_000L;
        assertEquals(expected, computed, "When called with an exact minute boundary the method should advance one minute.");
    }

    /**
     * Edge case: a large timestamp (far in the future) to ensure no overflow
     * or calendar‑related issues.
     */
    @Test
    void testFutureTimestamp() {
        // Given: a timestamp far in the future (e.g., year 3000)
        Calendar cal = Calendar.getInstance();
        cal.set(3000, Calendar.JANUARY, 1, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long now = cal.getTimeInMillis();
        // When
        long computed = TimeUtil.computeStartOfNextMinute(now);
        // Then: compute the expected value manually
        cal.setTimeInMillis(now);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MINUTE, 1);
        long expected = cal.getTimeInMillis();
        assertEquals(expected, computed, "The method should correctly handle timestamps far in the future.");
    }

    /**
     * Parameterised test that covers every scenario described in the JSON
     * test case list.  Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the input {@code now} value (epoch millis)</li>
     *   <li>the expected result (epoch millis of the start of the next minute)</li>
     *   <li>a short description (used only for documentation)</li>
     * </ul>
     *
     * The assertions verify that the method returns exactly the expected
     * timestamp and that the delta between {@code now} and the result matches
     * the intuitive “seconds‑to‑next‑minute” calculation.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideComputeStartOfNextMinuteCases")
    void testComputeStartOfNextMinuteParameterized(long now, long expected, String description) {
        // When: compute the start of the next minute
        long actual = TimeUtil.computeStartOfNextMinute(now);
        // Then: the result must match the expected epoch millisecond value
        assertEquals(expected, actual, () -> "Failed for case: " + description + ". Expected start of next minute = " + expected + " but got " + actual);
        // Additionally, verify that the difference equals the number of milliseconds
        // needed to roll over to the next minute.
        long delta = actual - now;
        // The delta must be > 0 and <= 60_000 ms (exactly one minute)
        assertTrue(delta > 0 && delta <= 60_000, () -> "Delta out of expected range for case: " + description + ". Delta = " + delta);
    }

    /**
     * Verifies that the method correctly rounds up to the start of the next
     * minute, discarding seconds and milliseconds.
     *
     * The reference timestamps are taken from the original Logback test suite
     * (CET/GMT‑dependent values are not required for the minute calculation).
     */
    @Test
    void testComputeStartOfNextMinute_OriginalExample() {
        // Given: a moment inside a minute (Mon Nov 20 18:05:17,522 CET 2006)
        long now = 1_164_042_317_522L;
        // When: we compute the start of the next minute
        long computed = TimeUtil.computeStartOfNextMinute(now);
        // Then: the result should be Mon Nov 20 18:06:00,000 CET 2006
        long expected = 1_164_042_360_000L;
        // The difference between the expected and the original instant is
        // 42 seconds + 478 milliseconds = 42,478 ms.
        assertEquals(expected - now, 1_000L * 42 + 478, "The delta between now and the expected start of next minute is wrong.");
        // The method must return the exact expected epoch millisecond value.
        assertEquals(expected, computed, "computeStartOfNextMinute did not return the expected timestamp.");
    }

    /**
     * Edge case: when the supplied instant is already exactly at a minute
     * boundary, the method should move forward to the *next* minute.
     */
    @Test
    void testExactlyOnMinuteBoundary_OriginalExample() {
        // Given: an instant that is precisely at the start of a minute
        Calendar cal = Calendar.getInstance();
        // epoch 1970‑01‑01 00:00:00.000
        cal.setTimeInMillis(0L);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        // 0
        long now = cal.getTimeInMillis();
        // When
        long computed = TimeUtil.computeStartOfNextMinute(now);
        // Then: should be 60 000 ms later (the start of the next minute)
        long expected = 60_000L;
        assertEquals(expected, computed, "When called with an exact minute boundary the method should advance one minute.");
    }

    /**
     * Edge case: a large timestamp (far in the future) to ensure no overflow
     * or calendar‑related issues.
     */
    @Test
    void testFutureTimestamp_OriginalExample() {
        // Given: a timestamp far in the future (e.g., year 3000)
        Calendar cal = Calendar.getInstance();
        cal.set(3000, Calendar.JANUARY, 1, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long now = cal.getTimeInMillis();
        // When
        long computed = TimeUtil.computeStartOfNextMinute(now);
        // Then: compute the expected value manually
        cal.setTimeInMillis(now);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MINUTE, 1);
        long expected = cal.getTimeInMillis();
        assertEquals(expected, computed, "The method should correctly handle timestamps far in the future.");
    }
}
