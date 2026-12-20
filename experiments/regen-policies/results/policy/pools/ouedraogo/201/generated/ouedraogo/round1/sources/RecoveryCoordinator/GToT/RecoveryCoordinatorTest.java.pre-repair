package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

public class RecoveryCoordinatorTest {

    // ----------------------------------------------------------------------
    // 1. List of public methods (including constructors)
    // ----------------------------------------------------------------------
    // public RecoveryCoordinator()
    // public RecoveryCoordinator(long currentTime)
    // public boolean isTooSoon()

    // ----------------------------------------------------------------------
    // 2. Basic test cases for each public method
    // ----------------------------------------------------------------------

    @Test
    public void testDefaultConstructorInitialisesNextCorrectly() {
        // Arrange: use a fixed current time by forcing it after construction
        RecoveryCoordinator rc = new RecoveryCoordinator();
        // The default constructor uses the system clock, we cannot control it directly.
        // However we can verify that calling isTooSoon() immediately returns true
        // because the internal 'next' is set to now + BACKOFF_COEFFICIENT_MIN
        assertTrue("Immediately after construction isTooSoon() should be true", rc.isTooSoon());
    }

    @Test
    public void testConstructorWithCurrentTimeInitialisesNextCorrectly() {
        long start = 1000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);
        // At time == start, we are still before the first allowed moment (next = start + 20)
        assertTrue(rc.isTooSoon());
    }

    @Test
    public void testIsTooSoonBasicFlow() {
        // Arrange: start at time 0
        RecoveryCoordinator rc = new RecoveryCoordinator(0L);

        // At time 0 we are before the first allowed moment (next = 20)
        assertTrue("First check should be too soon", rc.isTooSoon());

        // Move time just before the allowed moment (still too soon)
        rc.setCurrentTime(19L);
        assertTrue("Still too soon at time 19", rc.isTooSoon());

        // Move time just after the allowed moment (now > next)
        rc.setCurrentTime(21L);
        assertFalse("Should not be too soon at time 21", rc.isTooSoon());

        // After the false call, next = now + previous backoff (20)
        // Verify that we are again too soon at the same moment
        rc.setCurrentTime(21L);
        assertTrue("Immediately after reset we are too soon again", rc.isTooSoon());
    }

    // ----------------------------------------------------------------------
    // 3. Edge‑case and exception‑handling tests
    // ----------------------------------------------------------------------
    // No public methods throw checked exceptions, but we need to verify
    //   * correct back‑off growth up to the maximum
    //   * that the back‑off coefficient stops increasing after reaching the max
    //   * behaviour when currentTime is forced to values far in the future

    @Test
    public void testBackoffCoefficientGrowthUntilMaximum() {
        // Arrange: start at time 0
        RecoveryCoordinator rc = new RecoveryCoordinator(0L);

        long time = 0L;
        long[] expectedCoefficients = {
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN,                     // 20
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * 4,                 // 80
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * 4 * 4,             // 320
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * 4 * 4 * 4,         // 1280
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * 4 * 4 * 4 * 4,     // 5120
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * 4 * 4 * 4 * 4 * 4, // 20480
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * 4 * 4 * 4 * 4 * 4 * 4, // 81920
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX                     // 327680
        };

        for (int i = 0; i < expectedCoefficients.length; i++) {
            long coeff = expectedCoefficients[i];

            // Verify that we are still too soon before the allowed moment
            rc.setCurrentTime(time);
            assertTrue("Step " + i + ": should be too soon at time " + time, rc.isTooSoon());

            // Move just beyond the allowed moment (now > next)
            time = time + coeff + 1; // +1 ensures now > next
            rc.setCurrentTime(time);
            assertFalse("Step " + i + ": should NOT be too soon at time " + time, rc.isTooSoon());

            // After a false, the next allowed moment is now + previous coefficient
            // The next iteration will start from this 'time' value.
        }

        // After reaching the maximum, the coefficient must stay at the max.
        // Verify that another step does not increase the interval beyond the max.
        long before = time;
        rc.setCurrentTime(before);
        assertTrue(rc.isTooSoon()); // still too soon

        // Advance just beyond the next allowed moment using the max coefficient
        long after = before + RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX + 1;
        rc.setCurrentTime(after);
        assertFalse(rc.isTooSoon());

        // The interval after this call must still be MAX, not larger.
        long nextAttempt = after + RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX + 1;
        rc.setCurrentTime(nextAttempt);
        assertFalse(rc.isTooSoon()); // should be allowed again, confirming max is stable
    }

    @Test
    public void testIsTooSoonWhenCurrentTimeJumpsFarAhead() {
        // Arrange: start at time 0
        RecoveryCoordinator rc = new RecoveryCoordinator(0L);

        // Jump far ahead (much larger than any back‑off)
        rc.setCurrentTime(1_000_000L);
        // Since now > next, isTooSoon should return false and reset next based on the
        // current back‑off coefficient (which is still the minimum at this point)
        assertFalse(rc.isTooSoon());

        // After the reset, the next allowed moment is now + 20
        rc.setCurrentTime(1_000_001L);
        assertTrue("Immediately after reset we are too soon again", rc.isTooSoon());
    }
}
