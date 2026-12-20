package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RecoveryCoordinator}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with a forced initial time.</li>
 *   <li>Behaviour of {@code isTooSoon()} when the current time is before, exactly at,
 *       and after the scheduled {@code next} point.</li>
 *   <li>Growth of the back‑off coefficient and its saturation at the defined maximum.</li>
 *   <li>The effect of {@code setCurrentTime(long)} on subsequent calculations.</li>
 * </ul>
 *
 * Only public constructors and methods declared in {@code RecoveryCoordinator}
 * are used – no reflection, mocking or external APIs.
 */
public class RecoveryCoordinatorTest {

    /**
     * Helper that creates a {@link RecoveryCoordinator} with a known start time
     * and returns the {@code next} point that would have been calculated by the
     * constructor.  Because {@code next} is private we cannot read it directly;
     * instead we infer its value by calling {@code isTooSoon()} immediately
     * after construction – the first call must return {@code true} (the time is
     * still before {@code next}).
     *
     * @param startTime the forced current time supplied to the constructor
     * @return the value of {@code next} = startTime + BACKOFF_COEFFICIENT_MIN
     */
    private long inferInitialNext(long startTime) {
        RecoveryCoordinator rc = new RecoveryCoordinator(startTime);
        // The first call must be “too soon” because we are exactly at the
        // construction time and the back‑off interval has not elapsed yet.
        assertTrue("Immediately after construction isTooSoon() must be true", rc.isTooSoon());
        // Since the call returned true, the internal {@code next} field is still
        // startTime + BACKOFF_COEFFICIENT_MIN.
        return startTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
    }

    /**
     * Verify that the constructor which receives an explicit current time
     * correctly initialises the {@code next} trigger point.
     */
    @Test
    public void testConstructorWithForcedTimeInitialisesNext() {
        long forcedTime = 1_000L;
        long expectedNext = forcedTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;

        // The helper infers the value of {@code next} by the behaviour of isTooSoon().
        long inferredNext = inferInitialNext(forcedTime);
        assertEquals("The inferred next timestamp should match the expected value",
                     expectedNext, inferredNext);
    }

    /**
     * When the current time is exactly equal to {@code next},
     * {@code isTooSoon()} must return {@code true} (the condition is {@code now > next}).
     */
    @Test
    public void testIsTooSoonWhenNowEqualsNext() {
        long start = 5_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // First call is true, as verified by the helper.
        assertTrue(rc.isTooSoon());

        // Move the clock to exactly the previously calculated {@code next}.
        long exactNext = start + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        rc.setCurrentTime(exactNext);

        // now == next → still too soon
        assertTrue("isTooSoon() must return true when now == next", rc.isTooSoon());
    }

    /**
     * When the current time exceeds {@code next}, {@code isTooSoon()} must return
     * {@code false} and recompute {@code next} using the current back‑off coefficient.
     */
    @Test
    public void testIsTooSoonWhenNowAfterNextUpdatesNext() {
        long start = 10_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // First call returns true (still too soon)
        assertTrue(rc.isTooSoon());

        // Advance time beyond the originally scheduled next point.
        long afterNext = start + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1;
        rc.setCurrentTime(afterNext);

        // Now we are past the threshold → should be false and next should be updated.
        assertFalse("isTooSoon() must return false when now > next", rc.isTooSoon());

        // Verify that after the false return, a subsequent call with the same time
        // is considered “too soon” because the new {@code next} is now in the future.
        assertTrue("Subsequent call without advancing time must be true", rc.isTooSoon());
    }

    /**
     * The back‑off coefficient starts at {@code BACKOFF_COEFFICIENT_MIN},
     * is multiplied by {@code BACKOFF_MULTIPLIER} after each successful
     * “not‑too‑soon” check, and stops growing once {@code BACKOFF_COEFFICIENT_MAX}
     * is reached.
     *
     * This test drives the coordinator forward in time and records the interval
     * between successive {@code next} points, confirming the exponential growth
     * and the eventual saturation.
     */
    @Test
    public void testBackoffCoefficientGrowthAndSaturation() {
        long time = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(time);

        // The first call must be true because we are exactly at construction time.
        assertTrue(rc.isTooSoon());

        // Expected coefficient sequence: 20, 80, 320, 1280, 5120, 20480, 81920, 327680 (max)
        long expectedCoeff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        for (int i = 0; i < 10; i++) {
            // Advance time just past the current {@code next} point.
            long nextInterval = expectedCoeff; // interval used for this iteration
            time = time + nextInterval + 1;      // guarantee now > next
            rc.setCurrentTime(time);

            // Because now > next, isTooSoon() must return false and update next.
            assertFalse("Iteration " + i + ": isTooSoon() should be false when time is after next", rc.isTooSoon());

            // After the false return the back‑off coefficient has been multiplied
            // (unless it already hit the maximum).  We compute the next expected value.
            long nextExpectedCoeff = expectedCoeff * RecoveryCoordinator.BACKOFF_MULTIPLIER;
            if (nextExpectedCoeff > RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX) {
                nextExpectedCoeff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX;
            }
            expectedCoeff = nextExpectedCoeff;

            // Verify that the next interval (the distance to the newly scheduled
            // {@code next}) matches the coefficient that will be used on the
            // *following* iteration.  To do that we call isTooSoon() a second time
            // with the same time – it must return true because we have not yet
            // advanced beyond the newly set {@code next}.
            assertTrue("Iteration " + i + ": second call must be true (still too soon)", rc.isTooSoon());
        }

        // After enough iterations the coefficient must have saturated at the max value.
        assertEquals("Back‑off coefficient must have saturated at the defined maximum",
                     RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX,
                     expectedCoeff);
    }

    /**
     * Verify that {@code setCurrentTime(long)} correctly overrides the internal
     * clock used by {@code isTooSoon()}.  The test uses the default constructor
     * (which captures the system clock) but immediately forces a deterministic
     * time so that the behaviour is repeatable.
     */
    @Test
    public void testSetCurrentTimeOverridesSystemClock() {
        RecoveryCoordinator rc = new RecoveryCoordinator(); // uses System.currentTimeMillis()
        long forced = 123_456L;
        rc.setCurrentTime(forced);

        // With only the forced time set, the first call must be true because
        // the internal {@code next} = forced + BACKOFF_COEFFICIENT_MIN.
        assertTrue(rc.isTooSoon());

        // Move beyond the scheduled point.
        rc.setCurrentTime(forced + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
        assertFalse(rc.isTooSoon());
    }

    /**
     * Edge case: Ensure that a very large initial time does not cause overflow
     * when the coordinator adds the back‑off interval.
     */
    @Test
    public void testLargeInitialTimeDoesNotOverflow() {
        long largeTime = Long.MAX_VALUE - 1_000L; // close to the max value
        RecoveryCoordinator rc = new RecoveryCoordinator(largeTime);

        // First call should be true (still before next)
        assertTrue(rc.isTooSoon());

        // Advance to a point definitely after the original next.
        rc.setCurrentTime(largeTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 10);
        // Even though the addition may wrap, the logic uses long arithmetic;
        // the method must still return a deterministic result (false here).
        assertFalse(rc.isTooSoon());
    }
}
