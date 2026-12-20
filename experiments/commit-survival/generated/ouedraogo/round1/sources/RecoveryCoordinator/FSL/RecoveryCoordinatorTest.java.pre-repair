package ch.qos.logback.core.recovery;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive tests for {@link RecoveryCoordinator}.
 *
 * The tests focus on the back‑off logic, the handling of the forced
 * current time, and the correct capping of the back‑off coefficient.
 *
 * The class under test has package‑private static fields
 * {@code BACKOFF_COEFFICIENT_MIN}, {@code BACKOFF_MULTIPLIER} and
 * {@code BACKOFF_COEFFICIENT_MAX}; because the test resides in the same
 * package we can reference them directly.
 */
public class RecoveryCoordinatorTest {

    /**
     * Verify the initial state produced by the constructor that receives an
     * explicit current time.  The first call to {@code isTooSoon()} must
     * return {@code true} because the current time (0) is not greater than
     * {@code next = currentTime + BACKOFF_COEFFICIENT_MIN}.
     */
    @Test
    public void testInitialIsTooSoonBehavior() {
        // start at time 0
        RecoveryCoordinator rc = new RecoveryCoordinator(0L);

        // next = 0 + 20 (MIN). 0 <= 20, therefore it is "too soon".
        assertTrue("Immediately after construction should be too soon", rc.isTooSoon());

        // exactly at the boundary (time == next) is still "too soon"
        rc.setCurrentTime(RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN);
        assertTrue("At the exact boundary should still be too soon", rc.isTooSoon());

        // one millisecond after the boundary must be false and advance 'next'
        rc.setCurrentTime(RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
        assertFalse("Just after the boundary must not be too soon", rc.isTooSoon());

        // after the false call the back‑off coefficient has been multiplied
        // (20 * 4 = 80).  The new 'next' should be current time + 20 (the
        // coefficient *before* the multiplication).  Verify that a call
        // with the same time is now considered "too soon".
        assertTrue("Subsequent call with the same time must be too soon", rc.isTooSoon());
    }

    /**
     * Walk through the exponential back‑off sequence until the maximum
     * coefficient is reached.  For each step we:
     * <ul>
     *   <li>force the time just past the current {@code next} value, expecting {@code false}
     *   <li>verify that the next call (with the same time) returns {@code true}
     *   <li>track the coefficient that was used for the jump
     * </ul>
     * At the end we assert that the coefficient used for the final jump equals
     * {@code BACKOFF_COEFFICIENT_MAX}.
     */
    @Test
    public void testExponentialBackoffUntilMax() {
        RecoveryCoordinator rc = new RecoveryCoordinator(0L);

        long expectedCoeff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN; // 20
        long currentTime = 0L;

        // we will iterate until the coefficient used in a false call equals MAX
        while (true) {
            // force time just beyond the scheduled 'next'
            long forcedTime = currentTime + expectedCoeff + 1;
            rc.setCurrentTime(forcedTime);
            assertFalse("Expected not too soon when time > next (coeff=" + expectedCoeff + ")", rc.isTooSoon());

            // after a false call the next threshold is forcedTime + expectedCoeff
            // a call with the same forcedTime must now be "too soon"
            rc.setCurrentTime(forcedTime);
            assertTrue("Immediately after a false call we must be too soon", rc.isTooSoon());

            // prepare for next iteration
            currentTime = forcedTime;

            // compute the coefficient that will be used on the *next* false call
            // (the class multiplies after returning the current coefficient)
            if (expectedCoeff < RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX) {
                expectedCoeff = Math.min(expectedCoeff * RecoveryCoordinator.BACKOFF_MULTIPLIER,
                                         RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX);
            }

            // stop when we have just used the maximum coefficient
            if (expectedCoeff == RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX) {
                // verify that the next false call indeed uses the max coefficient
                long forcedTimeAtMax = currentTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX + 1;
                rc.setCurrentTime(forcedTimeAtMax);
                assertFalse("When at max coefficient, still should return false", rc.isTooSoon());

                // The next threshold should now be forcedTimeAtMax + MAX.
                // Validate by checking the boundary condition.
                rc.setCurrentTime(forcedTimeAtMax + RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX - 1);
                assertTrue("One millisecond before the max‑backoff threshold must be too soon", rc.isTooSoon());

                rc.setCurrentTime(forcedTimeAtMax + RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX);
                assertFalse("Exactly at the max‑backoff threshold must be not too soon", rc.isTooSoon());
                break;
            }
        }
    }

    /**
     * Ensure that once the maximum back‑off coefficient has been reached,
     * it never exceeds that value.  We simulate two consecutive false
     * evaluations after the coefficient has saturated at {@code MAX}.
     */
    @Test
    public void testCoefficientDoesNotExceedMaximum() {
        RecoveryCoordinator rc = new RecoveryCoordinator(0L);

        // Fast forward the coordinator to the point where the coefficient is MAX.
        // The number of doublings needed is 7 (20 * 4^7 = 327680).
        long coeff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        long time = 0L;
        while (coeff < RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX) {
            long forced = time + coeff + 1;
            rc.setCurrentTime(forced);
            assertFalse(rc.isTooSoon());
            rc.setCurrentTime(forced);
            assertTrue(rc.isTooSoon());
            time = forced;
            coeff = Math.min(coeff * RecoveryCoordinator.BACKOFF_MULTIPLIER,
                            RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX);
        }

        // At this point the internal coefficient used for the next false call
        // must be exactly BACKOFF_COEFFICIENT_MAX.
        long firstFalseTime = time + RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX + 1;
        rc.setCurrentTime(firstFalseTime);
        assertFalse("First false call after reaching max should return false", rc.isTooSoon());

        // Capture the next threshold (cannot read directly, but we can test the distance)
        long justBeforeNext = firstFalseTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX - 1;
        rc.setCurrentTime(justBeforeNext);
        assertTrue("One ms before the max‑backoff interval should be too soon", rc.isTooSoon());

        long exactlyAtNext = firstFalseTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX;
        rc.setCurrentTime(exactlyAtNext);
        assertFalse("Exactly at the max‑backoff interval should be not too soon", rc.isTooSoon());

        // Perform a second false evaluation; the interval must still be MAX.
        long secondFalseTime = exactlyAtNext + RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX + 1;
        rc.setCurrentTime(secondFalseTime);
        assertFalse("Second false call must still use the max coefficient", rc.isTooSoon());

        // Verify boundary again.
        rc.setCurrentTime(secondFalseTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX - 1);
        assertTrue(rc.isTooSoon());
        rc.setCurrentTime(secondFalseTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX);
        assertFalse(rc.isTooSoon());
    }

    /**
     * Verify that the default (no‑argument) constructor does not throw and
     * produces a coordinator whose {@code isTooSoon()} method can be
     * invoked without a {@code NullPointerException}.  The exact result
     * depends on the system clock, so we only assert that the method
     * returns a boolean value.
     */
    @Test
    public void testDefaultConstructorDoesNotFail() {
        RecoveryCoordinator rc = new RecoveryCoordinator();
        // The method must return either true or false; we simply ensure it runs.
        boolean result = rc.isTooSoon();
        // No further expectations – the system time is nondeterministic.
        assertThat(result, Matchers.isOneOf(true, false));
    }
}
