package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

public class RecoveryCoordinatorTest {

    /**
     * Verify that the no‑arg constructor creates a coordinator whose initial
     * {@code next} value is strictly greater than the current system time,
     * therefore {@code isTooSoon()} must return {@code true} on the first call.
     */
    @Test
    public void testDefaultConstructorIsInitiallyTooSoon() {
        RecoveryCoordinator rc = new RecoveryCoordinator();
        // The call must not throw and must return true because the internal
        // “next” moment is set to now + BACKOFF_COEFFICIENT_MIN (20 ms).
        assertTrue("First call after default construction should be too soon", rc.isTooSoon());
    }

    /**
     * Verify the behaviour of the constructor that receives an explicit current
     * time. The first call to {@code isTooSoon()} must be {@code true} because
     * the internal “next” moment is currentTime + 20.
     */
    @Test
    public void testConstructorWithForcedTimeInitialTooSoon() {
        long forcedNow = 1_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(forcedNow);
        assertTrue("With forced current time the first call must be too soon", rc.isTooSoon());
    }

    /**
     * Test the state transition from “too soon” to “not too soon” and the
     * back‑off coefficient growth. The test drives the coordinator with a
     * deterministic timeline, checking:
     * <ul>
     *   <li>that {@code isTooSoon()} returns {@code true} when the current time
     *       is less than or equal to {@code next}</li>
     *   <li>that it returns {@code false} once the current time exceeds {@code next}</li>
     *   <li>that the back‑off interval follows the expected sequence
     *       20, 80, 320, 1 280, 5 120, 20 480, 81 920, 327 680 and then stays at
     *       {@code BACKOFF_COEFFICIENT_MAX}</li>
     * </ul>
     */
    @Test
    public void testBackoffGrowthAndMaximum() {
        // Expected back‑off intervals for each “failure” (i.e. when now > next)
        final long[] expectedCoefficients = new long[] {
                20L,        // 1st failure – uses the initial coefficient
                80L,        // 2nd failure – 20 * 4
                320L,       // 3rd failure – 80 * 4
                1_280L,     // …
                5_120L,
                20_480L,
                81_920L,
                327_680L,   // reaches BACKOFF_COEFFICIENT_MAX
                327_680L,   // stays at the maximum afterwards
                327_680L
        };

        // Start the coordinator at time 0
        RecoveryCoordinator rc = new RecoveryCoordinator(0L);
        long now = 0L;

        // First call – we are still before the first “next” moment
        assertTrue("Initial call should be too soon (now == 0)", rc.isTooSoon());

        // Iterate over the expected back‑off intervals
        for (int i = 0; i < expectedCoefficients.length; i++) {
            long backoff = expectedCoefficients[i];

            // The internal “next” moment after the previous iteration is
            // now + backoff (the value returned by getBackoffCoefficient()).
            // Move the clock just past that moment to trigger a “false”.
            long triggerTime = now + backoff + 1L;
            rc.setCurrentTime(triggerTime);
            assertFalse("Iteration " + i + ": should NOT be too soon (triggerTime = " + triggerTime + ")", rc.isTooSoon());

            // After a false, the coordinator sets next = triggerTime + backoff.
            // Verify that exactly at that moment we are “too soon” again.
            long exactNext = triggerTime + backoff;
            rc.setCurrentTime(exactNext);
            assertTrue("Iteration " + i + ": exactly at next (" + exactNext + ") must be too soon", rc.isTooSoon());

            // Prepare for the next loop: the next “failure” will be evaluated
            // with the same trigger logic, so advance now to the time we just
            // used for the false case.
            now = triggerTime;
        }

        // Finally, ensure that the back‑off coefficient never exceeds the defined maximum.
        // After the loop the last used coefficient is BACKOFF_COEFFICIENT_MAX.
        // Trigger one more “failure” and verify that the interval added is still the maximum.
        long maxBackoff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX;
        long finalTrigger = now + maxBackoff + 1L;
        rc.setCurrentTime(finalTrigger);
        assertFalse("Final check: should NOT be too soon after exceeding max back‑off", rc.isTooSoon());

        long finalExactNext = finalTrigger + maxBackoff;
        rc.setCurrentTime(finalExactNext);
        assertTrue("Final check: exactly at max next must be too soon", rc.isTooSoon());
    }

    /**
     * Verify that {@code setCurrentTime} can be used to force the coordinator
     * into the “not too soon” branch even after the object has been constructed.
     */
    @Test
    public void testSetCurrentTimeForcesTransition() {
        long start = 5_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);
        // First call – still too soon
        assertTrue(rc.isTooSoon());

        // Force a time well beyond the initially calculated “next” moment.
        long farFuture = start + 10_000L; // > start + 20
        rc.setCurrentTime(farFuture);
        assertFalse("Forced time beyond next should make isTooSoon() return false", rc.isTooSoon());

        // After the false, the coordinator should have scheduled the next
        // checkpoint using the back‑off coefficient (20). Verify that we are
        // “too soon” exactly at that point.
        rc.setCurrentTime(farFuture + 20L);
        assertTrue("At the newly scheduled next moment we must be too soon again", rc.isTooSoon());
    }

    /**
     * Ensure that calling {@code isTooSoon()} repeatedly without advancing the
     * time never flips to {@code false}. This exercises the “now <= next”
     * branch repeatedly.
     */
    @Test
    public void testRepeatedCallsWithoutTimeAdvanceStayTooSoon() {
        RecoveryCoordinator rc = new RecoveryCoordinator(0L);
        // The first call is true
        assertTrue(rc.isTooSoon());

        // Subsequent calls with the same forced time must stay true
        for (int i = 0; i < 5; i++) {
            rc.setCurrentTime(0L);
            assertTrue("Repeated call #" + i + " without advancing time must stay too soon", rc.isTooSoon());
        }
    }
}
