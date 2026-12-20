package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentTime_Test {

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // The policy does not need a fully‑configured RollingPolicy for the
        // getCurrentTime() behaviour, but a Context is required for the base
        // class constructor (it extends ContextAwareBase).  Providing a simple
        // ContextBase is sufficient.
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped to avoid side‑effects in other tests.
        policy.stop();
    }

    /**
     * When a forced time is set via {@code setCurrentTime} the method must
     * return exactly that value, irrespective of the actual system clock.
     */
    @Test
    void getCurrentTime_returnsForcedTimeWhenArtificialCurrentTimeIsSet() {
        // GIVEN
        // an arbitrary epoch millis value
        long forcedTime = 1_632_000_123_456L;
        policy.setCurrentTime(forcedTime);
        // WHEN
        long actual = policy.getCurrentTime();
        // THEN
        assertEquals(forcedTime, actual, "getCurrentTime() should return the forced time when artificialCurrentTime is set");
    }

    /**
     * When no forced time is set the method should delegate to
     * {@code System.currentTimeMillis()}.  Because we cannot mock the static
     * method easily without a heavy tool, we verify that the returned value
     * lies between two snapshots taken immediately before and after the call.
     */
    @Test
    void getCurrentTime_returnsSystemTimeWhenNoArtificialCurrentTime() {
        // GIVEN – a fresh policy where artificialCurrentTime is still -1
        // (the default value). No call to setCurrentTime().
        // Capture the system time before and after the call.
        long before = System.currentTimeMillis();
        long actual = policy.getCurrentTime();
        long after = System.currentTimeMillis();
        // THEN – the returned value must be within the captured interval.
        assertTrue(actual >= before && actual <= after, "getCurrentTime() should return a value between the two system time snapshots");
    }

    /**
     * Verify that after resetting the forced time to a negative value the
     * policy falls back to the system clock again.
     */
    @Test
    void getCurrentTime_fallbackToSystemTimeAfterResettingArtificialCurrentTime() {
        // GIVEN
        long forced = 1_600_000_000_000L;
        policy.setCurrentTime(forced);
        assertEquals(forced, policy.getCurrentTime(), "Pre‑condition: forced time should be returned");
        // Reset by setting a negative value (the public API allows any long;
        // a negative value disables the forced mode).
        policy.setCurrentTime(-1L);
        // WHEN
        long before = System.currentTimeMillis();
        long actual = policy.getCurrentTime();
        long after = System.currentTimeMillis();
        // THEN
        assertTrue(actual >= before && actual <= after, "After resetting artificialCurrentTime, getCurrentTime() should delegate to System.currentTimeMillis()");
    }

    /**
     * Edge case: forcing the artificial time to {@code 0L}. Zero is a
     * non‑negative value, therefore it must be returned verbatim.
     */
    @Test
    void getCurrentTime_returnsZeroWhenArtificialCurrentTimeIsZero() {
        // GIVEN
        policy.setCurrentTime(0L);
        // WHEN
        long actual = policy.getCurrentTime();
        // THEN
        assertEquals(0L, actual, "Zero is a valid forced time and must be returned unchanged");
    }

    /**
     * Negative artificial time must be ignored and the system clock used.
     * This test uses a concrete negative value to demonstrate the fallback.
     */
    @Test
    void getCurrentTime_ignoresNegativeArtificialTime() {
        // GIVEN
        // negative forces fallback
        policy.setCurrentTime(-5L);
        // WHEN
        long before = System.currentTimeMillis();
        long actual = policy.getCurrentTime();
        long after = System.currentTimeMillis();
        // THEN
        assertTrue(actual >= before && actual <= after, "Negative artificialCurrentTime should be ignored and system time returned");
    }

    /**
     * The system clock is monotonic (or at least non‑decreasing) for successive
     * calls when no artificial time is set. This test asserts that the second
     * timestamp is greater than or equal to the first.
     */
    @Test
    void getCurrentTime_monotonicSystemTimeWithoutArtificialTime() throws InterruptedException {
        // GIVEN – no artificial time set
        long first = policy.getCurrentTime();
        // short pause to increase the chance of a different value
        Thread.sleep(10);
        long second = policy.getCurrentTime();
        // THEN
        assertTrue(second >= first, "Subsequent calls to getCurrentTime() should not return a smaller value when using the system clock");
    }

    /**
     * Sequential artificial times: the forced value can be changed at runtime
     * and must be reflected immediately.
     */
    @Test
    void getCurrentTime_sequentialArtificialTimes() {
        // FIRST forced value
        policy.setCurrentTime(1_000L);
        assertEquals(1_000L, policy.getCurrentTime(), "First forced time should be returned");
        // SECOND forced value
        policy.setCurrentTime(2_000L);
        assertEquals(2_000L, policy.getCurrentTime(), "Second forced time should be returned after update");
    }

    /**
     * Parameterized version that checks several forced values, including the
     * zero and a typical positive timestamp. Demonstrates that the method
     * consistently returns the exact value supplied via {@code setCurrentTime}.
     */
    @ParameterizedTest(name = "forced={0}")
    @CsvSource({ "0", "1234567890", "9876543210" })
    void getCurrentTime_parameterizedForcedValues(long forced) {
        // GIVEN
        policy.setCurrentTime(forced);
        // WHEN
        long actual = policy.getCurrentTime();
        // THEN
        assertEquals(forced, actual, "getCurrentTime() must return the exact forced value " + forced);
    }
}