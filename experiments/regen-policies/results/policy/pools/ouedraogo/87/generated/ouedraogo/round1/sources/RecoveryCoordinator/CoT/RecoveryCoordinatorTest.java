package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RecoveryCoordinatorTest {

    /** 
     * List of public methods (including constructors) in RecoveryCoordinator:
     * 
     * 1. public RecoveryCoordinator()
     * 2. public RecoveryCoordinator(long currentTime)
     * 3. public boolean isTooSoon()
     */

    /**
     * Basic test that the constructor with an explicit current time initializes the
     * internal “next” value to currentTime + BACKOFF_COEFFICIENT_MIN and that
     * isTooSoon() returns true when called before that moment.
     */
    @Test
    public void testConstructorWithCurrentTime_InitialState() {
        long t0 = 1000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(t0);

        // At construction time now == t0, next == t0 + 20, therefore isTooSoon() should be true
        assertTrue("Immediately after construction isTooSoon() must be true", rc.isTooSoon());

        // Move time to exactly next (t0 + 20) – should still be true because now is not > next
        rc.setCurrentTime(t0 + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN);
        assertTrue("When now == next, isTooSoon() must still be true", rc.isTooSoon());

        // Move time one millisecond past next – should become false and advance 'next'
        rc.setCurrentTime(t0 + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
        assertFalse("When now > next, isTooSoon() must be false", rc.isTooSoon());
    }

    /**
     * Verify that the default (no‑arg) constructor behaves like the explicit‑time
     * constructor when we force the current time afterwards.
     */
    @Test
    public void testDefaultConstructor_BehavesLikeExplicit() {
        // Use a deterministic "now" value after construction
        RecoveryCoordinator rc = new RecoveryCoordinator();

        // Force the time to a known point (e.g., 5000)
        long forcedNow = 5000L;
        rc.setCurrentTime(forcedNow);

        // The first call must be true because next = forcedNow + 20 (set at construction)
        assertTrue(rc.isTooSoon());

        // Advance just beyond the calculated next
        rc.setCurrentTime(forcedNow + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
        assertFalse(rc.isTooSoon());
    }

    /**
     * Test the growth of the back‑off coefficient. The sequence should be:
     * 20, 80, 320, 1 280, 5 120, 20 480, 81 920, 327 680 (max) and then stay at max.
     */
    @Test
    public void testBackoffCoefficientGrowthAndCap() {
        long start = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // The expected coefficients according to the class constants
        long[] expectedCoefficients = new long[] {
                20L,                // initial coefficient used for the first “false” transition
                80L, 320L, 1280L, 5120L, 20480L, 81920L, 327680L, // growth steps
                327680L, 327680L   // after reaching max it must stay constant
        };

        // Helper to move time just past the current “next” value
        for (int i = 0; i < expectedCoefficients.length; i++) {
            long coeffUsed = expectedCoefficients[i];

            // At this point rc.isTooSoon() should be true (we are before next)
            assertTrue("Step " + i + ": should be too soon before we advance time", rc.isTooSoon());

            // Advance time to just beyond the current ‘next’
            long currentNext = rc.getCurrentTime() + rc.getBackoffCoefficient(); // internal view for test only
            // Since getBackoffCoefficient() also mutates the internal state we cannot call it directly.
            // Instead we compute the expected next ourselves based on the last known coefficient.
            // For the first iteration the next value is start + 20.
            long nextValue = (i == 0) ? start + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN
                                      : start + sumArray(expectedCoefficients, 0, i);
            // Move a little beyond that point
            rc.setCurrentTime(nextValue + 1);

            // Now isTooSoon() must return false and also update the internal ‘next’
            assertFalse("Step " + i + ": after passing next, isTooSoon() must be false", rc.isTooSoon());

            // Verify that the distance between the new ‘next’ and the current time
            // equals the coefficient that was just used.
            long newNow = rc.getCurrentTime();
            long newNext = newNow + coeffUsed; // because after a false call, next = now + usedCoeff
            // We cannot read the private field directly, but we can infer it:
            // The next call to isTooSoon() will be true, and the internal next will be
            // newNow + coeffUsed (the coefficient that was used for the transition).
            // To confirm, we call isTooSoon() (which should be true) and then immediately
            // call it again after advancing time by 1 ms; the second call must be false.
            assertTrue(rc.isTooSoon()); // still before newNext
            rc.setCurrentTime(newNow + coeffUsed + 1);
            assertFalse(rc.isTooSoon()); // now after newNext
        }
    }

    /**
     * Helper method that sums the first {@code count} elements of an array.
     */
    private long sumArray(long[] arr, int start, int count) {
        long sum = 0L;
        for (int i = start; i < start + count; i++) {
            sum += arr[i];
        }
        return sum;
    }

    /**
     * Edge‑case test where the current time is set to a negative value.
     * The coordinator should still honour the back‑off logic.
     */
    @Test
    public void testNegativeCurrentTime() {
        long negativeNow = -500L;
        RecoveryCoordinator rc = new RecoveryCoordinator(negativeNow);

        // Immediately after construction we are before the next deadline
        assertTrue(rc.isTooSoon());

        // Move to exactly the next deadline (negativeNow + 20)
        rc.setCurrentTime(negativeNow + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN);
        assertTrue(rc.isTooSoon());

        // One millisecond after the deadline must yield false
        rc.setCurrentTime(negativeNow + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
        assertFalse(rc.isTooSoon());
    }

    /**
     * Verify that after the coefficient has reached its maximum, further calls
     * never increase it beyond {@code BACKOFF_COEFFICIENT_MAX}.
     */
    @Test
    public void testCoefficientDoesNotExceedMaximum() {
        long start = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // Fast‑forward through enough cycles to hit the maximum coefficient
        for (int i = 0; i < 10; i++) { // more than enough iterations
            // Move time just beyond the current ‘next’
            long now = rc.getCurrentTime();
            long coeff = rc.getBackoffCoefficient(); // this also prepares the next coefficient
            rc.setCurrentTime(now + coeff + 1);
            rc.isTooSoon(); // triggers the transition
        }

        // At this point the internal backOffCoefficient should be at the maximum.
        // Because the field is private we cannot read it directly, but we can infer it
        // by checking that the distance between successive ‘next’ values never exceeds
        // BACKOFF_COEFFICIENT_MAX.
        long now = rc.getCurrentTime();
        long coeff = rc.getBackoffCoefficient(); // returns the current coefficient without mutating it
        assertEquals("Coefficient must have reached the defined maximum",
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, coeff);

        // Verify that the next interval is exactly the maximum
        rc.setCurrentTime(now + coeff + 1);
        rc.isTooSoon(); // transition
        long after = rc.getCurrentTime();
        long nextCoeff = rc.getBackoffCoefficient();
        assertEquals("After reaching max, coefficient must stay at max",
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, nextCoeff);
        assertTrue("The interval used after reaching max must be <= max",
                (after - now - 1) <= RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX);
    }
}
