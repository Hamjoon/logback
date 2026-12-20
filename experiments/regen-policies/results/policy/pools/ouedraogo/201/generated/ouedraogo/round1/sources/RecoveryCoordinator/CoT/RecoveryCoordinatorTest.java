package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit 4 test suite for {@link RecoveryCoordinator}.
 */
public class RecoveryCoordinatorTest {

    /**
     * List of all public methods (including constructors) of RecoveryCoordinator:
     * <ul>
     *   <li>public RecoveryCoordinator()</li>
     *   <li>public RecoveryCoordinator(long currentTime)</li>
     *   <li>public boolean isTooSoon()</li>
     * </ul>
     */

    /**
     * Basic test that the default constructor initializes the coordinator such that
     * the first call to {@code isTooSoon()} returns {@code true} (i.e. we are still
     * within the initial back‑off window).
     */
    @Test
    public void testDefaultConstructorInitialState() {
        RecoveryCoordinator rc = new RecoveryCoordinator();
        // The first call must be "too soon" because next = now + 20 (minimum back‑off)
        assertTrue("Immediately after construction isTooSoon() should be true", rc.isTooSoon());
    }

    /**
     * Basic test that the constructor which receives a forced current time behaves
     * like the default constructor but uses the supplied time.
     */
    @Test
    public void testConstructorWithForcedCurrentTime() {
        long base = 1_000L;                     // arbitrary fixed start time
        RecoveryCoordinator rc = new RecoveryCoordinator(base);

        // At construction next = base + 20, so we are still too soon.
        assertTrue("After construction with forced time, isTooSoon() should be true", rc.isTooSoon());

        // Advance just beyond the initial back‑off (20 ms) → should become false.
        rc.setCurrentTime(base + 30L);          // 30 > 20
        assertFalse("When current time exceeds next, isTooSoon() must be false", rc.isTooSoon());

        // After a false result the back‑off coefficient becomes 80.
        // A small advance (10 ms) must still be too soon.
        rc.setCurrentTime(base + 40L);
        assertTrue("After a false, a small advance must still be too soon", rc.isTooSoon());
    }

    /**
     * Verify the behaviour when the current time equals the internal {@code next}
     * threshold. According to the implementation {@code now > next} is required
     * for a false result, therefore {@code now == next} must return {@code true}.
     */
    @Test
    public void testIsTooSoonWhenNowEqualsNext() {
        long start = 5_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start); // next = start + 20

        // Move exactly to the threshold (start + 20)
        rc.setCurrentTime(start + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN);
        assertTrue("When now == next, isTooSoon() should still be true", rc.isTooSoon());

        // One millisecond later we are past the threshold → false
        rc.setCurrentTime(start + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
        assertFalse("When now > next, isTooSoon() must be false", rc.isTooSoon());
    }

    /**
     * Helper that advances time from {@code start} millisecond by millisecond
     * until {@code isTooSoon()} turns false. The method returns the number of
     * milliseconds that had to be added – which is exactly the back‑off interval
     * used for that step.
     */
    private long advanceToNextAllowed(RecoveryCoordinator rc, long start) {
        rc.setCurrentTime(start);
        // At the start we must be “too soon”
        assertTrue(rc.isTooSoon());

        long t = start;
        while (true) {
            t++;
            rc.setCurrentTime(t);
            if (!rc.isTooSoon()) {
                // The interval is the distance we moved from the original start.
                return t - start;
            }
        }
    }

    /**
     * Test that the back‑off coefficient grows by the defined multiplier (×4)
     * until the configured maximum is reached and never exceeds it.
     */
    @Test
    public void testBackoffCoefficientGrowthAndMaximum() {
        RecoveryCoordinator rc = new RecoveryCoordinator(0L);
        long start = 0L;
        List<Long> intervals = new ArrayList<>();

        // Collect intervals until we have passed the maximum value.
        // The maximum is reached after 7 multiplications (20·4⁷ = 327 680).
        int stepsToMax = 8; // includes the step that reaches the max
        for (int i = 0; i < stepsToMax; i++) {
            long interval = advanceToNextAllowed(rc, start);
            intervals.add(interval);
            // The time at which isTooSoon() returned false is the new “now”.
            start = start + interval;
        }

        // Verify the geometric progression 20, 80, 320, …, up to the max.
        long expected = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        for (int i = 0; i < intervals.size(); i++) {
            long actual = intervals.get(i);
            long max = RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX;
            long expectedThisStep = Math.min(expected, max);
            assertEquals("Back‑off interval at step " + i + " is incorrect", expectedThisStep, actual);
            // Prepare expected for next iteration (multiply only if we are still below max)
            if (expected < max) {
                expected *= RecoveryCoordinator.BACKOFF_MULTIPLIER;
                if (expected > max) {
                    expected = max;
                }
            }
        }

        // After we have hit the maximum, further intervals must stay at the max value.
        // Run a few more cycles to confirm.
        for (int i = 0; i < 3; i++) {
            long interval = advanceToNextAllowed(rc, start);
            assertEquals("After reaching max, interval must stay at max",
                    RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, interval);
            start = start + interval;
        }
    }

    /**
     * Edge‑case test where the internal time is left as {@code UNSET}
     * (i.e. the default constructor) and we rely on the system clock.
     * The test simply ensures that calling {@code isTooSoon()} does not
     * throw any exception and returns a deterministic boolean.
     */
    @Test
    public void testDefaultConstructorUsesSystemClockWithoutException() {
        RecoveryCoordinator rc = new RecoveryCoordinator();
        // No exception should be thrown; the result can be either true or false
        // depending on the exact moment the call is made.
        rc.isTooSoon();
    }
}
